package com.hur.translator.ui

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val Dark = darkColorScheme(
    primary = Color(0xFF35D6F4), onPrimary = Color(0xFF00252E),
    secondary = Color(0xFF4C8DFF), background = Color(0xFF0A1430),
    surface = Color(0xFF0A1430), surfaceContainer = Color(0xFF14224A),
    onBackground = Color(0xFFEAF1FF), onSurface = Color(0xFFEAF1FF)
)
private val Light = lightColorScheme(
    primary = Color(0xFF0B5FD0), secondary = Color(0xFF00758A),
    background = Color(0xFFF5F8FF), surface = Color(0xFFF5F8FF)
)

@Composable
fun HurTheme(content: @Composable () -> Unit) =
    MaterialTheme(colorScheme = if (isSystemInDarkTheme()) Dark else Light, content = content)
