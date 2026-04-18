package com.tsu.tsumap.screens

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.tsu.tsumap.algorithms.AI.Matrix
import com.tsu.tsumap.algorithms.AI.NeuralAlgorithm
import com.tsu.tsumap.ui.theme.NavyPrimary

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NeuralScreen(navController: NavController) {
    val gridSize = 50
    val grid = remember { mutableStateListOf<Boolean>().apply { repeat(gridSize * gridSize) { add(false) } } }
    var prediction by remember { mutableStateOf("") }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Оценка заведения", color = Color.White) },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, "Назад", tint = Color.White)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = NavyPrimary)
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier.fillMaxSize().padding(padding).padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text("Нарисуйте цифру (0-9)", style = MaterialTheme.typography.headlineSmall)
            Box(
                modifier = Modifier.size(300.dp).background(Color.Black)
                    .pointerInput(Unit) {
                        detectDragGestures { change, _ ->
                            val cellSize = size.width / gridSize
                            val col = (change.position.x / cellSize).toInt().coerceIn(0, gridSize - 1)
                            val row = (change.position.y / cellSize).toInt().coerceIn(0, gridSize - 1)
                            grid[row * gridSize + col] = true
                        }
                    }
            ) {
                Canvas(Modifier.fillMaxSize()) {
                    val cellSize = size.width / gridSize
                    for (i in grid.indices) {
                        if (grid[i]) {
                            val r = i / gridSize
                            val c = i % gridSize
                            drawRect(Color.White, Offset(c * cellSize, r * cellSize), Size(cellSize, cellSize))
                        }
                    }
                }
            }
            Row {
                Button(onClick = { grid.replaceAll { false }; prediction = "" }) { Text("Очистить") }
                Button(onClick = {
                    val matrix = Matrix(2500, 1)
                    for (i in grid.indices) matrix[i, 0] = if (grid[i]) 1.0 else 0.0
                    prediction = "Распознано: ${NeuralAlgorithm.recognizeDigit(matrix)}"
                }) { Text("Распознать") }
            }
            if (prediction.isNotEmpty()) Text(prediction, style = MaterialTheme.typography.headlineMedium)
        }
    }
}