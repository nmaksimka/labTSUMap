package com.tsu.tsumap.screens

import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.tsu.tsumap.algorithms.DecisionTree
import com.tsu.tsumap.ui.theme.NavyPrimary

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DecisionScreen(navController: NavController) {
    var result by remember { mutableStateOf("") }
    val tree = remember { DecisionTree() }
    val trainingData = listOf(
        mapOf("location" to "main_building", "budget" to "low", "recommended_place" to "Main_Cafeteria"),
        mapOf("location" to "second_building", "budget" to "medium", "recommended_place" to "Second_Building_Cafe")
    )
    val root = remember { tree.buildTree(trainingData, "recommended_place") }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Выбор места", color = Color.White) },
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
            Spacer(Modifier.height(16.dp))
            Button(
                onClick = {
                    val input = mapOf("location" to "main_building", "budget" to "low")
                    result = tree.predict(root, input)
                },
                modifier = Modifier.fillMaxWidth()
            ) { Text("Где поесть?") }
            Text("Рекомендация: $result")
        }
    }
}