package com.hur.translator.ui

import androidx.compose.animation.core.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.TileMode
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.hur.translator.core.History

private val Cyan = Color(0xFF35D6F4)
private val Blue = Color(0xFF4C8DFF)
private val Navy = Color(0xFF0A1430)

@Composable
fun HomeScreen(open: (String) -> Unit) {
    val motion = rememberInfiniteTransition(label = "home")
    val shine by motion.animateFloat(0f, 1200f, infiniteRepeatable(tween(3500, easing = LinearEasing)), label = "shine")
    val wave by motion.animateFloat(0.4f, 1f, infiniteRepeatable(tween(700), RepeatMode.Reverse), label = "wave")

    Column(
        Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Column(
            Modifier.fillMaxWidth().clip(RoundedCornerShape(28.dp))
                .background(Brush.linearGradient(listOf(Color(0xFF17397A), Navy))).padding(20.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                IconButton({ open("Settings") }) { Icon(Icons.Filled.Settings, "Settings", tint = Color.White) }
            }
            Text(
                "HUR",
                style = MaterialTheme.typography.displayLarge.copy(
                    brush = Brush.linearGradient(
                        listOf(Color.White, Cyan, Blue, Color.White),
                        start = Offset(shine, 0f), end = Offset(shine + 600f, 0f), tileMode = TileMode.Repeated
                    ),
                    fontWeight = FontWeight.Black
                )
            )
            Text("Voice Translator", color = Color.White, style = MaterialTheme.typography.titleMedium)
            Spacer(Modifier.height(18.dp))
            Box(
                Modifier.size(132.dp).clip(CircleShape).background(Brush.linearGradient(listOf(Blue, Cyan)))
                    .clickable(onClickLabel = "Start voice translation") { open("Translate") },
                contentAlignment = Alignment.Center
            ) {
                Canvas(Modifier.size(80.dp)) {
                    listOf(0.35f, 0.65f, 1f, 0.65f, 0.35f).forEachIndexed { i, height ->
                        val x = size.width * (0.1f + i * 0.2f)
                        val half = size.height * height * (if (i % 2 == 0) wave else 1.4f - wave) / 2
                        drawLine(Navy, Offset(x, center.y - half), Offset(x, center.y + half), 8.dp.toPx(), StrokeCap.Round)
                    }
                }
            }
            Spacer(Modifier.height(10.dp))
            Text("Tap to translate", color = Color.White)
        }
        Row(horizontalArrangement = Arrangement.spacedBy(14.dp)) {
            Tile("⌨️", "Text", Modifier.weight(1f)) { open("Translate") }
            Tile("💬", "Conversation", Modifier.weight(1f)) { open("Conversation") }
        }
        Row(horizontalArrangement = Arrangement.spacedBy(14.dp)) {
            Tile("🕘", "History", Modifier.weight(1f)) { open("History") }
            Tile("⭐", "${History.items.count { it.favourite }} favourites", Modifier.weight(1f)) { open("History") }
        }
        History.items.firstOrNull()?.let {
            Text("Last translation", style = MaterialTheme.typography.titleMedium)
            Card(onClick = { open("History") }, modifier = Modifier.fillMaxWidth()) {
                Column(Modifier.padding(16.dp)) {
                    Text(it.source)
                    Text(it.result, style = MaterialTheme.typography.titleLarge)
                }
            }
        }
    }
}

@Composable
private fun Tile(symbol: String, title: String, modifier: Modifier, onClick: () -> Unit) {
    Card(onClick = onClick, modifier = modifier, shape = RoundedCornerShape(22.dp)) {
        Column(Modifier.fillMaxWidth().padding(18.dp)) {
            Text(symbol, style = MaterialTheme.typography.headlineMedium)
            Spacer(Modifier.height(8.dp))
            Text(title, style = MaterialTheme.typography.titleMedium, maxLines = 1)
        }
    }
}
