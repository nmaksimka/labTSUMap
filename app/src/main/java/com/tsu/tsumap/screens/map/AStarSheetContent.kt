package com.tsu.tsumap.screens.map

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.tsu.tsumap.GridCell
import com.tsu.tsumap.GridMap
import com.tsu.tsumap.ui.theme.NavyPrimary
import kotlin.math.roundToInt
import com.tsu.tsumap.algorithms.TravelMode

enum class TravelMode { WALK, BIKE }

@Composable
fun AStarSheetContent(
    gridMap: GridMap,
    startCell: GridCell?,
    finishCell: GridCell?,
    path: List<GridCell>,
    routeNotFound: Boolean,
    obstacleCount: Int,
    isAnimating: Boolean,
    isDrawingObstacles: Boolean,
    onToggleDrawMode: () -> Unit,
    onClearObstacles: () -> Unit,
    onBuildRoute: (TravelMode) -> Unit,
    onClear: () -> Unit
) {
    val orange = Color(0xFFFF6F00)
    val darkBlue = NavyPrimary
    val lightGray = Color(0xFFF0F0F0)
    var travelMode by remember { mutableStateOf(TravelMode.WALK) }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp, vertical = 16.dp)
    ) {
        Text(
            text = "Построение маршрута",
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.Bold,
            color = darkBlue
        )
        Spacer(Modifier.height(16.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            RouteStepCard(
                label = "Старт",
                isDone = startCell != null,
                isActive = startCell == null,
                color = Color(0xFF4CAF50),
                modifier = Modifier.weight(1f)
            )
            RouteStepCard(
                label = "Финиш",
                isDone = finishCell != null,
                isActive = startCell != null && finishCell == null,
                color = Color(0xFFF44336),
                modifier = Modifier.weight(1f)
            )
        }

        Spacer(Modifier.height(20.dp))

        Text("Способ передвижения", style = MaterialTheme.typography.bodyMedium, color = Color.Gray)
        Spacer(Modifier.height(8.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            TravelChip(
                selected = travelMode == TravelMode.WALK,
                onClick = { travelMode = TravelMode.WALK },
                icon = Icons.Default.DirectionsWalk,
                label = "Пешком",
                modifier = Modifier.weight(1f)
            )
            TravelChip(
                selected = travelMode == TravelMode.BIKE,
                onClick = { travelMode = TravelMode.BIKE },
                icon = Icons.Default.DirectionsBike,
                label = "Велосипед",
                modifier = Modifier.weight(1f)
            )
        }

        Spacer(Modifier.height(16.dp))

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(12.dp))
                .background(lightGray)
                .padding(4.dp),
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            ModeToggleChip(
                selected = !isDrawingObstacles,
                onClick = { if (isDrawingObstacles) onToggleDrawMode() },
                icon = Icons.Default.LocationOn,
                label = "Точки",
                modifier = Modifier.weight(1f)
            )
            ModeToggleChip(
                selected = isDrawingObstacles,
                onClick = { if (!isDrawingObstacles) onToggleDrawMode() },
                icon = Icons.Default.Block,
                label = "Препятствия",
                modifier = Modifier.weight(1f)
            )
        }

        Spacer(Modifier.height(16.dp))

        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            Button(
                onClick = { onBuildRoute(travelMode) },
                modifier = Modifier
                    .weight(1f)
                    .height(56.dp),
                enabled = startCell != null && finishCell != null && !isAnimating,
                shape = RoundedCornerShape(16.dp),
                colors = ButtonDefaults.buttonColors(containerColor = orange)
            ) {
                if (isAnimating) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(20.dp),
                        color = Color.White,
                        strokeWidth = 2.dp
                    )
                } else {
                    Icon(Icons.Default.Navigation, null, Modifier.size(20.dp))
                }
                Spacer(Modifier.width(8.dp))
                Text(if (isAnimating) "Расчёт..." else "Построить", fontWeight = FontWeight.Medium)
            }

            IconButton(
                onClick = onClear,
                enabled = (startCell != null || finishCell != null) && !isAnimating,
                modifier = Modifier
                    .size(56.dp)
                    .background(Color.LightGray.copy(alpha = 0.2f), RoundedCornerShape(16.dp))
            ) {
                Icon(Icons.Default.Refresh, null, tint = darkBlue)
            }
        }

        if (path.isNotEmpty()) {
            Spacer(Modifier.height(16.dp))
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = Color(0xFFE8F5E9))
            ) {
                Row(
                    modifier = Modifier.padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Icon(Icons.Default.CheckCircle, null, tint = Color(0xFF2E7D32))
                    Column {
                        Text("Маршрут построен", fontWeight = FontWeight.SemiBold, color = darkBlue)
                        val dist = (path.size * gridMap.cellSize).roundToInt()
                        val speed = if (travelMode == TravelMode.WALK) 83.0 else 250.0 // м/мин
                        val mins = (dist / speed).roundToInt()
                        Text("$dist м · ~$mins мин", style = MaterialTheme.typography.bodySmall, color = Color.Gray)
                    }
                }
            }
        } else if (routeNotFound) {
            Spacer(Modifier.height(16.dp))
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = Color(0xFFFFEBEE))
            ) {
                Row(
                    modifier = Modifier.padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Icon(Icons.Default.ErrorOutline, null, tint = Color(0xFFB71C1C))
                    Text("Маршрут не найден", color = darkBlue)
                }
            }
        }

        if (obstacleCount > 0) {
            Spacer(Modifier.height(8.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("Препятствий: $obstacleCount", style = MaterialTheme.typography.bodySmall, color = Color.Gray)
                TextButton(onClick = onClearObstacles, enabled = !isAnimating) {
                    Text("Убрать", color = orange)
                }
            }
        }
    }
}

@Composable
fun TravelChip(
    selected: Boolean,
    onClick: () -> Unit,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    label: String,
    modifier: Modifier = Modifier
) {
    val scale by animateFloatAsState(if (selected) 1f else 0.95f, label = "scale")
    Box(
        modifier = modifier
            .scale(scale)
            .clip(RoundedCornerShape(12.dp))
            .background(if (selected) NavyPrimary else Color.LightGray.copy(alpha = 0.2f))
            .clickable { onClick() }
            .padding(horizontal = 12.dp, vertical = 10.dp),
        contentAlignment = Alignment.Center
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Icon(icon, null, tint = if (selected) Color.White else Color.Gray, modifier = Modifier.size(18.dp))
            Text(label, color = if (selected) Color.White else Color.DarkGray, fontWeight = if (selected) FontWeight.Medium else FontWeight.Normal)
        }
    }
}

@Composable
fun RouteStepCard(
    label: String,
    isDone: Boolean,
    isActive: Boolean,
    color: Color,
    modifier: Modifier = Modifier
) {
    val scale by animateFloatAsState(if (isActive) 1.05f else 1f)
    Card(
        modifier = modifier.scale(scale).clickable(enabled = false) { },
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = when {
                isDone -> color.copy(alpha = 0.15f)
                isActive -> color.copy(alpha = 0.1f)
                else -> Color.LightGray.copy(alpha = 0.1f)
            }
        ),
        elevation = CardDefaults.cardElevation(if (isActive) 4.dp else 0.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Box(
                modifier = Modifier.size(32.dp).background(
                    color = when { isDone -> color; isActive -> color; else -> Color.Gray },
                    shape = CircleShape
                ),
                contentAlignment = Alignment.Center
            ) {
                if (isDone) Icon(Icons.Default.Check, null, tint = Color.White, modifier = Modifier.size(18.dp))
                else Text(label.take(1), color = Color.White, fontWeight = FontWeight.Bold)
            }
            Text(label, color = if (isDone || isActive) Color.DarkGray else Color.Gray, fontWeight = if (isActive) FontWeight.Medium else FontWeight.Normal)
        }
    }
}

@Composable
fun ModeToggleChip(
    selected: Boolean,
    onClick: () -> Unit,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    label: String,
    modifier: Modifier = Modifier
) {
    val scale by animateFloatAsState(if (selected) 1f else 0.95f)
    Box(
        modifier = modifier
            .scale(scale)
            .clip(RoundedCornerShape(8.dp))
            .background(if (selected) Color.White else Color.Transparent)
            .clickable { onClick() }
            .padding(horizontal = 8.dp, vertical = 10.dp),
        contentAlignment = Alignment.Center
    ) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            Icon(icon, null, tint = if (selected) NavyPrimary else Color.Gray, modifier = Modifier.size(18.dp))
            Text(label, color = if (selected) NavyPrimary else Color.Gray, fontWeight = if (selected) FontWeight.Medium else FontWeight.Normal, style = MaterialTheme.typography.bodySmall)
        }
    }
}