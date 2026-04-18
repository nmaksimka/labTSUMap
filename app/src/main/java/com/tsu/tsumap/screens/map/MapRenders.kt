package com.tsu.tsumap.screens.map

import android.content.Context
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import androidx.core.graphics.createBitmap
import com.tsu.tsumap.GridCell
import com.tsu.tsumap.GridMap
import com.tsu.tsumap.screens.map.models.ClusteredFoodPlace
import org.maplibre.android.annotations.IconFactory
import org.maplibre.android.annotations.MarkerOptions
import org.maplibre.android.annotations.PolylineOptions
import org.maplibre.android.geometry.LatLng
import org.maplibre.android.maps.MapLibreMap

fun renderAStar(
    map: MapLibreMap,
    context: Context,
    gridMap: GridMap,
    startCell: GridCell?,
    finishCell: GridCell?,
    path: List<GridCell>
) {
    val iconFactory = IconFactory.getInstance(context)
    startCell?.let {
        val pos = GridMap.gridCellToLatLng(it.row, it.col, gridMap)
        map.addMarker(MarkerOptions().position(pos).title("Старт").icon(iconFactory.fromBitmap(createLabeledMarkerBitmap("A", Color.GREEN))))
    }
    finishCell?.let {
        val pos = GridMap.gridCellToLatLng(it.row, it.col, gridMap)
        map.addMarker(MarkerOptions().position(pos).title("Финиш").icon(iconFactory.fromBitmap(createLabeledMarkerBitmap("B", Color.RED))))
    }
    if (path.isNotEmpty()) {
        val points = path.map { GridMap.gridCellToLatLng(it.row, it.col, gridMap) }
        map.addPolyline(PolylineOptions().addAll(points).color(Color.GREEN).width(5f))
    }
}

fun renderClustering(
    map: MapLibreMap,
    context: Context,
    clusteredPlaces: List<ClusteredFoodPlace>
) {
    val iconFactory = IconFactory.getInstance(context)
    val colors = listOf(Color.RED, Color.BLUE, Color.GREEN, Color.YELLOW, Color.MAGENTA, Color.CYAN)
    clusteredPlaces.forEach { item ->
        val color = colors[item.clusterIndex % colors.size]
        val marker = MarkerOptions()
            .position(LatLng(item.place.lat, item.place.lon))
            .title("${item.place.name} (кластер ${item.clusterIndex + 1})")
            .icon(iconFactory.fromBitmap(createMarkerBitmap(color)))
        map.addMarker(marker)
    }
}

private fun createLabeledMarkerBitmap(label: String, color: Int): Bitmap {
    val size = 80
    val bitmap = createBitmap(size, size)
    val canvas = Canvas(bitmap)
    Paint().apply {
        this.color = Color.WHITE
        isAntiAlias = true
    }.let { canvas.drawCircle(size / 2f, size / 2f, size / 2f - 2f, it) }
    Paint().apply {
        this.color = color
        isAntiAlias = true
    }.let { canvas.drawCircle(size / 2f, size / 2f, size / 2f - 5f, it) }
    Paint().apply {
        this.color = Color.WHITE
        textSize = 34f
        textAlign = Paint.Align.CENTER
        isFakeBoldText = true
        isAntiAlias = true
    }.let { canvas.drawText(label, size / 2f, size / 2f + 6f, it) }
    return bitmap
}

private fun createMarkerBitmap(color: Int): Bitmap {
    val size = 80
    val bitmap = createBitmap(size, size)
    val canvas = Canvas(bitmap)
    Paint().apply {
        this.color = color
        isAntiAlias = true
    }.let { canvas.drawCircle(size / 2f, size / 2f + 3f, size / 2.6f, it) }
    Paint().apply {
        this.color = color
        isAntiAlias = true
    }.let { canvas.drawCircle(size / 2f, size / 2f, size / 2.8f, it) }
    Paint().apply {
        this.color = Color.WHITE
        style = Paint.Style.STROKE
        strokeWidth = 5f
        isAntiAlias = true
    }.let { canvas.drawCircle(size / 2f, size / 2f, size / 2.8f, it) }
    return bitmap
}