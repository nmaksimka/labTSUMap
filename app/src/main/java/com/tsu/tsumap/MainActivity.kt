package com.tsu.tsumap

import android.graphics.Bitmap
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.mutableStateOf
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsControllerCompat
import androidx.lifecycle.lifecycleScope
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.tsu.tsumap.algorithms.AI.NeuralAlgorithm
import com.tsu.tsumap.screens.*
import com.tsu.tsumap.ui.theme.TSUMapTheme
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import org.maplibre.android.MapLibre
import org.maplibre.android.geometry.LatLngQuad

class MainActivity : ComponentActivity() {
    private val gridMapState = mutableStateOf<GridMap?>(null)
    private val baseBitmapState = mutableStateOf<Bitmap?>(null)
    private val gridQuadState = mutableStateOf<LatLngQuad?>(null)
    private val isReady = mutableStateOf(false)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        WindowCompat.setDecorFitsSystemWindows(window, false)
        val controller = WindowInsetsControllerCompat(window, window.decorView)
        controller.hide(androidx.core.view.WindowInsetsCompat.Type.navigationBars())
        controller.systemBarsBehavior = WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE

        MapLibre.getInstance(this)
        enableEdgeToEdge()

        lifecycleScope.launch(Dispatchers.IO) {
            try {
                NeuralAlgorithm.init(this@MainActivity)
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }

        lifecycleScope.launch(Dispatchers.IO) {
            try {
                val myGrid = GridMap.makeGridFromCsv("grid_passability.csv", this@MainActivity)
                val bitmap = myGrid.createBaseBitmap()
                val quad = myGrid.getLatLngQuad()
                withContext(Dispatchers.Main) {
                    gridMapState.value = myGrid
                    baseBitmapState.value = bitmap
                    gridQuadState.value = quad
                    isReady.value = true
                }
            } catch (e: Exception) {
                e.printStackTrace()
                val myGrid = GridMap(Array(100) { IntArray(100) { 1 } }, 100, 100, 0.0, 0.0, 7.0)
                val bitmap = myGrid.createBaseBitmap()
                val quad = myGrid.getLatLngQuad()
                withContext(Dispatchers.Main) {
                    gridMapState.value = myGrid
                    baseBitmapState.value = bitmap
                    gridQuadState.value = quad
                    isReady.value = true
                }
            }
        }

        setContent {
            TSUMapTheme {
                if (!isReady.value) {
                    SplashScreen()
                } else {
                    val navController = rememberNavController()
                    NavHost(navController = navController, startDestination = "mainMap") {
                        composable("mainMap") {
                            MapScreen(
                                gridMap = gridMapState.value!!,
                                baseBitmap = baseBitmapState.value!!,
                                latLngQuad = gridQuadState.value!!,
                                navController = navController
                            )
                        }
                        composable("decisionTree") { DecisionScreen(navController) }
                        composable("neural") { NeuralScreen(navController) }
                    }
                }
            }
        }
    }
}