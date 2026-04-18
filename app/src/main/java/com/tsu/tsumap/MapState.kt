package com.tsu.tsumap

import androidx.compose.runtime.mutableStateListOf
import com.tsu.tsumap.screens.map.models.ClusteredFoodPlace
import org.maplibre.android.geometry.LatLng

class MapState {
    val cafes = mutableStateListOf<LatLng>()
    val clusters = mutableStateListOf<ClusteredFoodPlace>()

    init {
        cafes.addAll(listOf(
            LatLng(56.4695, 84.9475),
            LatLng(56.4710, 84.9480),
            LatLng(56.4685, 84.9465),
            LatLng(56.4700, 84.9490),
            LatLng(56.4720, 84.9500)
        ))
    }
}