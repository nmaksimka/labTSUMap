package com.tsu.tsumap.screens.map

import android.graphics.Bitmap
import android.os.Bundle
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.viewinterop.AndroidView
import com.tsu.tsumap.GridCell
import com.tsu.tsumap.GridMap
import com.tsu.tsumap.screens.map.models.ClusteredFoodPlace
import com.tsu.tsumap.screens.map.models.MapMode
import org.maplibre.android.MapLibre
import org.maplibre.android.camera.CameraPosition
import org.maplibre.android.geometry.LatLng
import org.maplibre.android.geometry.LatLngBounds
import org.maplibre.android.geometry.LatLngQuad
import org.maplibre.android.maps.MapLibreMap
import org.maplibre.android.maps.MapView
import org.maplibre.android.style.layers.RasterLayer
import org.maplibre.android.style.sources.ImageSource

@Composable
fun MapViewContainer(
    gridMap: GridMap,
    baseBitmap: Bitmap,
    overlayBitmap: Bitmap,
    latLngQuad: LatLngQuad,
    currentMode: MapMode,
    onCellSelected: (GridCell) -> Unit,
    startCell: GridCell?,
    finishCell: GridCell?,
    path: List<GridCell>,
    isDrawingObstacles: Boolean,
    isAnimating: Boolean,
    onObstacleTapped: (GridCell) -> Unit,
    clusteredPlaces: List<ClusteredFoodPlace>,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    remember { MapLibre.getInstance(context) }

    val currentModeState by rememberUpdatedState(currentMode)
    val onCellSelectedState by rememberUpdatedState(onCellSelected)
    val isDrawingObstaclesState by rememberUpdatedState(isDrawingObstacles)
    val onObstacleTappedState by rememberUpdatedState(onObstacleTapped)
    val isAnimatingState by rememberUpdatedState(isAnimating)

    var mapRef by remember { mutableStateOf<MapLibreMap?>(null) }

    LaunchedEffect(baseBitmap) {
        mapRef?.style?.getSourceAs<ImageSource>("grid-base-source")?.setImage(baseBitmap)
    }

    LaunchedEffect(overlayBitmap) {
        mapRef?.style?.getSourceAs<ImageSource>("grid-overlay-source")?.setImage(overlayBitmap)
    }

    LaunchedEffect(mapRef, currentMode, startCell, finishCell, path, clusteredPlaces) {
        val map = mapRef ?: return@LaunchedEffect
        map.clear()
        when (currentMode) {
            MapMode.ASTAR -> renderAStar(map, context, gridMap, startCell, finishCell, path)
            MapMode.CLUSTERING -> renderClustering(map, context, clusteredPlaces)
            else -> {}
        }
    }

    AndroidView(
        modifier = modifier,
        factory = { ctx ->
            MapView(ctx).apply {
                onCreate(Bundle())
                getMapAsync { map ->
                    map.setStyle("https://tiles.openfreemap.org/styles/liberty") { style ->
                        val baseSource = ImageSource("grid-base-source", latLngQuad, baseBitmap)
                        style.addSource(baseSource)
                        val overlaySource = ImageSource("grid-overlay-source", latLngQuad, overlayBitmap)
                        style.addSource(overlaySource)
                        style.addLayer(RasterLayer("grid-base-layer", "grid-base-source"))
                        style.addLayer(RasterLayer("grid-overlay-layer", "grid-overlay-source"))
                        mapRef = map
                    }

                    map.addOnMapClickListener { point ->
                        if (isAnimatingState) return@addOnMapClickListener true
                        val (x, y) = GridMap.latLngToEpsg3857(point.latitude, point.longitude)
                        val col = ((x - gridMap.minX) / gridMap.cellSize).toInt()
                        val row = ((gridMap.maxY - y) / gridMap.cellSize).toInt()
                        val tappedCell = GridCell(row, col)

                        if (currentModeState == MapMode.ASTAR) {
                            val selectedCell = if (GridMap.isInsideGrid(tappedCell, gridMap) && gridMap.isWalkable(row, col)) tappedCell else null
                            if (isDrawingObstaclesState) {
                                if (selectedCell != null) onObstacleTappedState(tappedCell)
                            } else {
                                if (selectedCell != null) onCellSelectedState(selectedCell)
                            }
                        }
                        true
                    }

                    map.uiSettings.isLogoEnabled = false
                    map.uiSettings.isAttributionEnabled = false
                    map.uiSettings.apply {
                        isZoomGesturesEnabled = true
                        isScrollGesturesEnabled = true
                        isRotateGesturesEnabled = true
                        isTiltGesturesEnabled = true
                    }

                    val bitmapBounds = LatLngBounds.Builder()
                        .include(latLngQuad.topLeft)
                        .include(latLngQuad.topRight)
                        .include(latLngQuad.bottomLeft)
                        .include(latLngQuad.bottomRight)
                        .build()
                    val latPad = (bitmapBounds.latitudeNorth - bitmapBounds.latitudeSouth) * 0.25
                    val lonPad = (bitmapBounds.longitudeEast - bitmapBounds.longitudeWest) * 0.18
                    val tightBounds = LatLngBounds.from(
                        bitmapBounds.latitudeNorth - latPad,
                        bitmapBounds.longitudeEast - lonPad,
                        bitmapBounds.latitudeSouth + latPad,
                        bitmapBounds.longitudeWest + lonPad
                    )
                    map.setLatLngBoundsForCameraTarget(tightBounds)
                    map.setMinZoomPreference(14.5)
                    map.setMaxZoomPreference(20.0)
                    map.cameraPosition = CameraPosition.Builder().target(LatLng(56.469449, 84.947971)).zoom(14.5).build()
                }
            }
        }
    )
}