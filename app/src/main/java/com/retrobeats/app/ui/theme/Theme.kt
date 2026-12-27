package com.retrobeats.app.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val RetroColors = darkColorScheme(
    primary = Color(0xFFFF7A45),
    secondary = Color(0xFF2EC4B6),
    background = Color(0xFF141414),
    surface = Color(0xFF1E1E1E),
    onPrimary = Color.Black,
    onBackground = Color(0xFFF0E6D2),
    onSurface = Color(0xFFF0E6D2)
)

@Composable
fun RetroBeatsTheme(content: @Composable () -> Unit) {
    MaterialTheme(colorScheme = RetroColors, content = content)
}
