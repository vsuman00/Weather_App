package com.vaibhavsuman.weatherkmp.ui

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

// Apple Weather style dark palette
private val WeatherDarkColorScheme = darkColorScheme(
    primary = Color(0xFF0A84FF), // iOS Blue
    secondary = Color(0xFF32ADE6),
    background = Color(0xFF000000), // Deep black for better contrast with animations
    surface = Color(0xFF1C1C1E), // iOS Elevated surface
    onPrimary = Color.White,
    onBackground = Color.White,
    onSurface = Color.White,
    error = Color(0xFFFF453A), // iOS Red
)

// Glassmorphism helper colors
object GlassColors {
    val Surface = Color.White.copy(alpha = 0.1f)
    val Border = Color.White.copy(alpha = 0.2f)
    val TextSecondary = Color.White.copy(alpha = 0.6f)
}

@Composable
fun WeatherTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = WeatherDarkColorScheme,
        content = content,
    )
}
