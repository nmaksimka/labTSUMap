package com.tsu.tsumap.algorithms

import com.tsu.tsumap.GridCell
import com.tsu.tsumap.GridMap
import java.util.*
import kotlin.math.abs

enum class TravelMode { WALK, BIKE }

fun heuristic(a: GridCell, b: GridCell): Int = abs(a.row - b.row) + abs(a.col - b.col)

fun getWalkableNeighbors(cell: GridCell, grid: Array<IntArray>, allowDiagonal: Boolean): List<GridCell> {
    val neighbors = mutableListOf<GridCell>()
    val dirs = if (allowDiagonal) {
        listOf(-1 to 0, 1 to 0, 0 to -1, 0 to 1, -1 to -1, -1 to 1, 1 to -1, 1 to 1)
    } else {
        listOf(-1 to 0, 1 to 0, 0 to -1, 0 to 1)
    }
    for ((dr, dc) in dirs) {
        val nr = cell.row + dr
        val nc = cell.col + dc
        if (nr in grid.indices && nc in grid[0].indices && grid[nr][nc] == 1) {
            // Проверка на срезание углов при диагонали
            if (dr != 0 && dc != 0) {
                if (grid[cell.row + dr][cell.col] == 1 && grid[cell.row][cell.col + dc] == 1) {
                    neighbors.add(GridCell(nr, nc))
                }
            } else {
                neighbors.add(GridCell(nr, nc))
            }
        }
    }
    return neighbors
}

suspend fun findPathWithStepsStreaming(
    startCell: GridCell, finishCell: GridCell, gridMap: GridMap,
    extraObstacles: Set<GridCell> = emptySet(),
    travelMode: TravelMode = TravelMode.WALK,
    onStep: suspend (visited: Set<GridCell>, current: GridCell) -> Unit
): List<GridCell>? {
    if (!gridMap.isWalkable(startCell.row, startCell.col) || !gridMap.isWalkable(finishCell.row, finishCell.col)) return null
    if (startCell in extraObstacles || finishCell in extraObstacles) return null

    val allowDiagonal = (travelMode == TravelMode.BIKE)

    val gScore = mutableMapOf<GridCell, Double>()
    val openQueue = PriorityQueue<GridCell>(compareBy { (gScore[it] ?: Double.MAX_VALUE) + heuristic(it, finishCell) })
    val closedSet = mutableSetOf<GridCell>()
    val cameFrom = mutableMapOf<GridCell, GridCell>()

    openQueue.add(startCell)
    gScore[startCell] = 0.0
    var iter = 0

    while (openQueue.isNotEmpty()) {
        val current = openQueue.poll()!!
        if (current in closedSet) continue
        closedSet.add(current)
        if (iter++ % 10 == 0) onStep(closedSet, current)
        if (current == finishCell) return reconstructPath(finishCell, cameFrom)

        val neighbors = getWalkableNeighbors(current, gridMap.grid, allowDiagonal)
            .filter { it !in extraObstacles }

        for (neighbor in neighbors) {
            if (neighbor in closedSet) continue
            val moveCost = if (neighbor.row != current.row && neighbor.col != current.col) 1.414 else 1.0
            val tentative = (gScore[current] ?: Double.MAX_VALUE) + moveCost
            if (tentative < (gScore[neighbor] ?: Double.MAX_VALUE)) {
                cameFrom[neighbor] = current
                gScore[neighbor] = tentative
                openQueue.add(neighbor)
            }
        }
    }
    return null
}

private fun reconstructPath(finishCell: GridCell, cameFrom: Map<GridCell, GridCell>): List<GridCell> {
    val path = mutableListOf<GridCell>()
    var current: GridCell? = finishCell
    while (current != null) {
        path.add(current)
        current = cameFrom[current]
    }
    return path.reversed()
}