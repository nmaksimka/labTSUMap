package com.tsu.tsumap

data class GridCell(val row: Int, val col: Int) {
    var parent: GridCell? = null
    var gCost: Double = Double.MAX_VALUE
    var hCost: Double = 0.0
    val fCost: Double get() = gCost + hCost
}