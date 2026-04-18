package com.tsu.tsumap.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Restaurant
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.tsu.tsumap.ui.theme.TsuBlue
import com.tsu.tsumap.ui.theme.TsuTextDark

data class HomeSectionItem(val route: String, val title: String, val subtitle: String, val icon: ImageVector)

val homeSections = listOf(
    HomeSectionItem("mainMap", "Карта кампуса", "Навигация и режимы карты", Icons.Default.LocationOn),
    HomeSectionItem("decisionTree", "Выбор места для обеда", "Подбор заведения по параметрам", Icons.Default.Restaurant),
    HomeSectionItem("neural", "Оценка", "Распознавание цифр от 0 до 9", Icons.Default.Star)
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(navController: NavController) {
    Scaffold(
        topBar = {
            CenterAlignedTopAppBar(
                title = { Text("Навигатор ТГУ", color = Color.White) },
                colors = TopAppBarDefaults.centerAlignedTopAppBarColors(containerColor = TsuBlue)
            )
        }
    ) { padding ->
        LazyColumn(modifier = Modifier.fillMaxSize().padding(padding)) {
            item {
                Box(modifier = Modifier.fillMaxWidth().background(TsuBlue).padding(horizontal = 16.dp, vertical = 24.dp)) {
                    Column {
                        Text("Томский государственный университет", color = Color.White.copy(alpha = 0.75f))
                        Spacer(Modifier.height(4.dp))
                        Text("Добро пожаловать", style = MaterialTheme.typography.headlineSmall, color = Color.White)
                    }
                }
            }
            item {
                Text("Выберите раздел", modifier = Modifier.padding(start = 20.dp, top = 16.dp, bottom = 4.dp), color = TsuTextDark)
            }
            items(homeSections) { item ->
                HomeCard(item) { navController.navigate(item.route) }
            }
        }
    }
}

@Composable
fun HomeCard(item: HomeSectionItem, onClick: () -> Unit) {
    Card(
        onClick = onClick,
        modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 6.dp),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(2.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 22.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Box(modifier = Modifier.size(52.dp).background(TsuBlue, RoundedCornerShape(12.dp)), contentAlignment = Alignment.Center) {
                Icon(item.icon, null, tint = Color.White, modifier = Modifier.size(22.dp))
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(item.title, style = MaterialTheme.typography.titleSmall, color = TsuBlue)
                Spacer(Modifier.height(4.dp))
                Text(item.subtitle, style = MaterialTheme.typography.bodySmall, color = TsuTextDark)
            }
            Icon(Icons.AutoMirrored.Filled.ArrowForward, null, tint = TsuTextDark, modifier = Modifier.size(18.dp))
        }
    }
}