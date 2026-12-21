package com.hur.translator.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp

@Composable
fun HomeScreen(open: (String) -> Unit) {
    Column(
        Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Text("HUR Voice Translator", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
                Text("Welcome. Speak or type to translate.")
            }
            IconButton(onClick = { open("Settings") }) { Icon(Icons.Filled.Settings, "Settings") }
        }
        Text("Works offline after languages are downloaded", color = MaterialTheme.colorScheme.primary)

        Card(onClick = { open("Translate") }, modifier = Modifier.fillMaxWidth()) {
            Column(Modifier.fillMaxWidth().padding(24.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                Box(
                    Modifier.size(96.dp).clip(CircleShape)
                        .background(Brush.linearGradient(listOf(Color(0xFF4C8DFF), Color(0xFF35D6F4)))),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(Icons.Filled.PlayArrow, null, Modifier.size(48.dp), tint = Color(0xFF0A1430))
                }
                Spacer(Modifier.height(12.dp))
                Text("Voice translator", style = MaterialTheme.typography.titleLarge)
            }
        }
        Feature("Text translator", "Type or paste words") { open("Translate") }
        Feature("Live conversation", "Two people, two languages") { open("Conversation") }
        Feature("History", "Your past translations") { open("History") }
    }
}

@Composable
private fun Feature(title: String, detail: String, onClick: () -> Unit) {
    Card(onClick = onClick, modifier = Modifier.fillMaxWidth()) {
        Column(Modifier.padding(20.dp)) {
            Text(title, style = MaterialTheme.typography.titleMedium)
            Text(detail, style = MaterialTheme.typography.bodyMedium)
        }
    }
}
