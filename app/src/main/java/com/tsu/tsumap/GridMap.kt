package com.tsu.tsumap

import android.content.Context
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.util.Log
import androidx.core.graphics.createBitmap
import org.maplibre.android.geometry.LatLng
import org.maplibre.android.geometry.LatLngQuad
import kotlin.math.*

data class PassabilityPoint(val x: Double, val y: Double, val passability: Int)

class GridMap(
    val grid: Array<IntArray>,
    val height: Int,
    val width: Int,
    val minX: Double,
    val maxY: Double,
    val cellSize: Double
) {
    fun isWalkable(row: Int, col: Int): Boolean = row in 0 until height && col in 0 until width && grid[row][col] == 1

    fun createBaseBitmap(): Bitmap {
        val scale = 4
        val bitmap = createBitmap(width * scale, height * scale)
        val canvas = Canvas(bitmap)
        drawGrid(canvas, scale)
        return bitmap
    }

    private fun drawGrid(canvas: Canvas, scale: Int) {
        val line = Paint().apply {
            color = Color.argb(130, 0, 0, 0)
            style = Paint.Style.STROKE
            strokeWidth = 1f
        }
        for (i in 0..width) canvas.drawLine(i * scale.toFloat(), 0f, i * scale.toFloat(), height * scale.toFloat(), line)
        for (i in 0..height) canvas.drawLine(0f, i * scale.toFloat(), width * scale.toFloat(), i * scale.toFloat(), line)
    }

    fun createEmptyOverlayBitmap(): Bitmap = createBitmap(width * 4, height * 4)

    fun createAStarOverlayBitmap(visited: Set<GridCell> = emptySet(), current: GridCell? = null, obstacles: Set<GridCell> = emptySet()): Bitmap {
        val scale = 4
        val bitmap = createBitmap(width * scale, height * scale)
        val canvas = Canvas(bitmap)
        val visitedPaint = Paint().apply { color = Color.argb(100, 122, 127, 142) }
        visited.forEach { drawCell(canvas, it, scale, visitedPaint) }
        current?.let { drawCell(canvas, it, scale, Paint().apply { color = Color.rgb(26, 44, 82) }) }
        val obsPaint = Paint().apply { color = Color.RED }
        obstacles.forEach { drawCell(canvas, it, scale, obsPaint) }
        return bitmap
    }

    private fun drawCell(canvas: Canvas, cell: GridCell, scale: Int, paint: Paint) {
        canvas.drawRect(cell.col * scale.toFloat(), cell.row * scale.toFloat(), (cell.col + 1) * scale.toFloat(), (cell.row + 1) * scale.toFloat(), paint)
    }

    fun getLatLngQuad(): LatLngQuad {
        val left = minX
        val right = minX + width * cellSize
        val top = maxY
        val bottom = maxY - height * cellSize
        return LatLngQuad(epsg3857ToLatLng(left, top), epsg3857ToLatLng(right, top), epsg3857ToLatLng(right, bottom), epsg3857ToLatLng(left, bottom))
    }

    companion object {
        private const val DEFAULT_CELL_SIZE = 7.0
        private const val TAG = "GridMap"

        fun makeGridFromCsv(fileName: String, context: Context): GridMap {
            val points = readPointsFromCsv(fileName, context)
            Log.d(TAG, "Loaded ${points.size} points")
            return buildGrid(points, DEFAULT_CELL_SIZE)
        }

        private fun readPointsFromCsv(fileName: String, context: Context): List<PassabilityPoint> {
            val points = mutableListOf<PassabilityPoint>()
            try {
                context.assets.open(fileName).bufferedReader().use { reader ->
                    var line: String?
                    var firstLine = true
                    while (reader.readLine().also { line = it } != null) {
                        if (firstLine) { firstLine = false; continue }
                        line?.takeIf { it.isNotBlank() }?.split(',')?.takeIf { it.size >= 3 }?.let { parts ->
                            try { points.add(PassabilityPoint(parts[0].toDouble(), parts[1].toDouble(), parts[2].toInt())) } catch (_: Exception) {}
                        }
                    }
                }
            } catch (e: Exception) { Log.e(TAG, "Failed to read CSV", e) }
            return points
        }

        private fun buildGrid(points: List<PassabilityPoint>, cellSize: Double): GridMap {
            val minX = points.minOf { it.x }
            val maxY = points.maxOf { it.y }
            val colRowMap = mutableMapOf<Int, MutableMap<Int, Int>>()
            points.forEach { point ->
                val col = ((point.x - minX) / cellSize).roundToInt()
                val row = ((maxY - point.y) / cellSize).roundToInt()
                colRowMap.getOrPut(col) { mutableMapOf() }[row] = point.passability
            }
            val maxCol = colRowMap.keys.maxOrNull() ?: 0
            val maxRow = colRowMap.values.flatMap { it.keys }.maxOrNull() ?: 0
            val width = maxCol + 1
            val height = maxRow + 1
            val grid = Array(height) { IntArray(width) { 0 } }
            colRowMap.forEach { (col, rowMap) -> rowMap.forEach { (row, pass) -> grid[row][col] = if (pass == -1) 0 else pass } }
            Log.d(TAG, "Grid created: ${width}x${height}")
            return GridMap(grid, height, width, minX, maxY, cellSize)
        }

        fun epsg3857ToLatLng(x: Double, y: Double): LatLng {
            val lon = x / 20037508.34 * 180.0
            var lat = y / 20037508.34 * 180.0
            lat = 180.0 / PI * (2.0 * atan(exp(lat * PI / 180.0)) - PI / 2.0)
            return LatLng(lat, lon)
        }

        fun latLngToEpsg3857(lat: Double, lon: Double): Pair<Double, Double> {
            val x = lon * 20037508.34 / 180.0
            var y = ln(tan((90.0 + lat) * PI / 360.0)) / (PI / 180.0)
            y *= 20037508.34 / 180.0
            return x to y
        }

        fun gridCellToLatLng(row: Int, col: Int, gridMap: GridMap): LatLng {
            val x = gridMap.minX + (col + 0.5) * gridMap.cellSize
            val y = gridMap.maxY - (row + 0.5) * gridMap.cellSize
            return epsg3857ToLatLng(x, y)
        }

        fun isInsideGrid(cell: GridCell, gridMap: GridMap): Boolean = cell.row in 0 until gridMap.height && cell.col in 0 until gridMap.width
    }
}