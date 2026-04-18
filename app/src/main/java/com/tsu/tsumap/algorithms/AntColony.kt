package com.tsu.tsumap.algorithms

class AntColony(n: Int) {
    private val pheromones = Array(n) { DoubleArray(n) { 0.1 } }
    fun updatePheromones(bestPath: List<Int>, length: Double) {
        if (length == 0.0) return
        val contribution = 1.0 / length
        for (i in 0 until bestPath.size - 1) pheromones[bestPath[i]][bestPath[i+1]] += contribution
    }
}