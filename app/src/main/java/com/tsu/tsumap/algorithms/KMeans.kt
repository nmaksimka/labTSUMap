package com.tsu.tsumap.algorithms

import com.tsu.tsumap.screens.map.models.ClusteredFoodPlace
import com.tsu.tsumap.screens.map.models.FoodPlace
import kotlin.math.abs
import kotlin.math.pow
import kotlin.math.sqrt
import kotlin.random.Random

enum class DistanceMetric { EUCLIDEAN, MANHATTAN }

data class ClusterCenter(val lat: Double, val lon: Double)

fun runKMeans(
    places: List<FoodPlace>,
    k: Int,
    maxIterations: Int = 15,
    metric: DistanceMetric = DistanceMetric.EUCLIDEAN
): List<ClusteredFoodPlace> {
    if (places.isEmpty()) return emptyList()
    val actualK = k.coerceIn(1, places.size)

    val initialCenters = mutableListOf<FoodPlace>()
    initialCenters.add(places.random())
    while (initialCenters.size < actualK) {
        val distances = places.map { p ->
            initialCenters.minOf { c -> distance(p.lat, p.lon, c.lat, c.lon, metric) }
        }
        val sum = distances.sum()
        val threshold = Random.nextDouble(sum)
        var cumulative = 0.0
        var selected = places.last()
        for ((i, d) in distances.withIndex()) {
            cumulative += d
            if (cumulative >= threshold) {
                selected = places[i]
                break
            }
        }
        initialCenters.add(selected)
    }

    var centroids = initialCenters.map { ClusterCenter(it.lat, it.lon) }
    var assignments = List(places.size) { 0 }

    repeat(maxIterations) {
        assignments = places.map { place ->
            centroids.indices.minByOrNull { idx ->
                distance(place.lat, place.lon, centroids[idx].lat, centroids[idx].lon, metric)
            } ?: 0
        }
        // Шаг обновления центров
        centroids = centroids.indices.map { clusterIndex ->
            val clusterPoints = places.filterIndexed { idx, _ -> assignments[idx] == clusterIndex }
            if (clusterPoints.isEmpty()) {
                centroids[clusterIndex]
            } else {
                ClusterCenter(
                    lat = clusterPoints.map { it.lat }.average(),
                    lon = clusterPoints.map { it.lon }.average()
                )
            }
        }
    }
    return places.mapIndexed { idx, place -> ClusteredFoodPlace(place, assignments[idx]) }
}

private fun distance(lat1: Double, lon1: Double, lat2: Double, lon2: Double, metric: DistanceMetric): Double {
    return when (metric) {
        DistanceMetric.EUCLIDEAN -> sqrt((lat1 - lat2).pow(2) + (lon1 - lon2).pow(2))
        DistanceMetric.MANHATTAN -> abs(lat1 - lat2) + abs(lon1 - lon2)
    }
}