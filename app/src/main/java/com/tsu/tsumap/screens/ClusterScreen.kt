package com.tsu.tsumap.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.tsu.tsumap.MapState
import com.tsu.tsumap.algorithms.runKMeans
import com.tsu.tsumap.screens.map.models.ClusteredFoodPlace
import com.tsu.tsumap.screens.map.sampleFoodPlaces
import com.tsu.tsumap.ui.theme.*

@Composable
fun ClusterScreen(state: MapState) {
    var clusterCount by remember { mutableIntStateOf(3) }
    var clusteredPlaces by remember { mutableStateOf<List<ClusteredFoodPlace>>(emptyList()) }
    var isCalculating by remember { mutableStateOf(false) }

    fun runClustering() {
        isCalculating = true
        clusteredPlaces = runKMeans(sampleFoodPlaces, clusterCount)
        isCalculating = false
    }

    Column(modifier = Modifier.fillMaxSize().padding(16.dp)) {
        Text("Кластеризация заведений", style = MaterialTheme.typography.headlineSmall, color = TsuBlue, fontWeight = FontWeight.Bold)
        Spacer(Modifier.height(16.dp))

        Row(verticalAlignment = Alignment.CenterVertically) {
            Text("Кластеров: $clusterCount")
            Slider(
                value = clusterCount.toFloat(),
                onValueChange = { clusterCount = it.toInt() },
                valueRange = 2f..6f,
                modifier = Modifier.weight(1f)
            )
        }

        Button(
            onClick = { runClustering() },
            modifier = Modifier.fillMaxWidth(),
            enabled = !isCalculating,
            colors = ButtonDefaults.buttonColors(TsuLightBlue)
        ) {
            Text(if (isCalculating) "Расчёт..." else "Запустить")
        }

        Spacer(Modifier.height(16.dp))

        LazyColumn {
            items(clusteredPlaces.groupBy { it.clusterIndex }.toList()) { (index, places) ->
                Card(
                    modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
                    colors = CardDefaults.cardColors(containerColor = TsuWhite)
                ) {
                    Column(Modifier.padding(12.dp)) {
                        Text("Кластер ${index + 1}", fontWeight = FontWeight.Bold, color = TsuBlue)
                        Text("Заведений: ${places.size}")
                        Text(places.joinToString { it.place.name })
                    }
                }
            }
        }
    }
}