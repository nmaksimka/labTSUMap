package com.tsu.tsumap.algorithms

import org.maplibre.android.geometry.LatLng
import kotlin.math.hypot
import kotlin.random.Random

class GeneticTSP(private val nodes: List<LatLng>) {
    fun solve(generations: Int): List<LatLng> {
        if (nodes.size < 2) return nodes
        var best = nodes.shuffled()
        var bestDist = routeLength(best)
        repeat(generations) {
            val candidate = best.toMutableList().apply {
                val i = Random.nextInt(size)
                val j = Random.nextInt(size)
                this[i] = this[j].also { this[j] = this[i] }
            }
            val dist = routeLength(candidate)
            if (dist < bestDist) { best = candidate; bestDist = dist }
        }
        return best
    }
    private fun routeLength(route: List<LatLng>): Double {
        var d = 0.0
        for (i in 0 until route.size - 1) d += hypot(route[i].latitude - route[i+1].latitude, route[i].longitude - route[i+1].longitude)
        return d
    }
}