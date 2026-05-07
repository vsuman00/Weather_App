package com.vaibhavsuman.weatherkmp.ui

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val WeatherColorScheme = lightColorScheme(
    primary = Color(0xFF136F63),
    secondary = Color(0xFF7A5901),
    background = Color(0xFFF7FAFC),
    surface = Color.White,
    error = Color(0xFFB42318),
)

@Composable
fun WeatherTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = WeatherColorScheme,
        content = content,
    )
}
