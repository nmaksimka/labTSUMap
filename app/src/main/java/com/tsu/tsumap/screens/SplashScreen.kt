package com.tsu.tsumap.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.tsu.tsumap.R
import com.tsu.tsumap.ui.theme.TsuBlue

@Composable
fun SplashScreen() {
    Box(modifier = Modifier.fillMaxSize().background(TsuBlue), contentAlignment = Alignment.Center) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Image(painter = painterResource(id = R.drawable.tsu_logo), contentDescription = null, modifier = Modifier.size(160.dp).padding(bottom = 8.dp), contentScale = ContentScale.Fit)
            Spacer(Modifier.height(32.dp))
            Text("Навигатор ТГУ", color = Color.White, textAlign = TextAlign.Center)
            Spacer(Modifier.height(6.dp))
            Text("Томский государственный университет", color = Color.White.copy(alpha = 0.65f), textAlign = TextAlign.Center)
        }
    }
}