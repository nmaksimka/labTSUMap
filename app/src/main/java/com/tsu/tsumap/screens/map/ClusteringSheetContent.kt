package com.tsu.tsumap.screens.map

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.tsu.tsumap.algorithms.DistanceMetric
import com.tsu.tsumap.screens.map.models.ClusteredFoodPlace

@Composable
fun ClusteringSheetContent(
    clusterCount: Int,
    clusteredPlaces: List<ClusteredFoodPlace>,
    onClusterCountChange: (Int) -> Unit,
    onRun: (DistanceMetric) -> Unit,
    onClear: () -> Unit
) {
    var selectedMetric by remember { mutableStateOf(DistanceMetric.EUCLIDEAN) }

    Column(
        modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text("Кластеризация заведений", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)

        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
            Text("Кластеров: ", style = MaterialTheme.typography.bodyMedium, modifier = Modifier.weight(1f))
            OutlinedButton(
                onClick = { if (clusterCount > 2) onClusterCountChange(clusterCount - 1) },
                modifier = Modifier.size(36.dp),
                contentPadding = PaddingValues(0.dp),
                shape = RoundedCornerShape(8.dp)
            ) { Text("-") }
            Text("$clusterCount", style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Bold, modifier = Modifier.width(36.dp), textAlign = TextAlign.Center)
            OutlinedButton(
                onClick = { if (clusterCount < 6) onClusterCountChange(clusterCount + 1) },
                modifier = Modifier.size(36.dp),
                contentPadding = PaddingValues(0.dp),
                shape = RoundedCornerShape(8.dp)
            ) { Text("+") }
        }

        Text("Метрика расстояния:", style = MaterialTheme.typography.bodySmall)
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            FilterChip(
                selected = selectedMetric == DistanceMetric.EUCLIDEAN,
                onClick = { selectedMetric = DistanceMetric.EUCLIDEAN },
                label = { Text("Евклидова") }
            )
            FilterChip(
                selected = selectedMetric == DistanceMetric.MANHATTAN,
                onClick = { selectedMetric = DistanceMetric.MANHATTAN },
                label = { Text("Манхэттен") }
            )
        }

        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            OutlinedButton(onClick = onClear, modifier = Modifier.weight(1f), enabled = clusteredPlaces.isNotEmpty()) {
                Text("Сбросить")
            }
            Button(onClick = { onRun(selectedMetric) }, modifier = Modifier.weight(1f)) {
                Text("Запустить")
            }
        }
    }
}