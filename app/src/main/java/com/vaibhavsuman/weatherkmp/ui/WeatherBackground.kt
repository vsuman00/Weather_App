package com.vaibhavsuman.weatherkmp.ui

import androidx.compose.animation.core.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.compositeOver
import androidx.compose.ui.graphics.drawscope.DrawScope
import kotlin.random.Random
import java.util.Calendar

private enum class WeatherEffect { Clear, Clouds, Rain, Snow, Thunder }

@Composable
fun WeatherBackground(weatherCode: Int) {
    val infiniteTransition = rememberInfiniteTransition(label = "weather")
    val time by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(10000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "time"
    )

    val currentHour = remember { Calendar.getInstance().get(Calendar.HOUR_OF_DAY) }

    val (colors, effect) = remember(weatherCode, currentHour) {
        getWeatherStyle(weatherCode, currentHour)
    }

    Canvas(modifier = Modifier.fillMaxSize()) {
        drawRect(
            brush = Brush.verticalGradient(colors)
        )
        
        when (effect) {
            WeatherEffect.Rain -> drawRain(time)
            WeatherEffect.Snow -> drawSnow(time)
            WeatherEffect.Clouds -> drawClouds(time)
            WeatherEffect.Clear -> if (isNight(currentHour)) drawStars(time)
            WeatherEffect.Thunder -> drawRain(time, isThunder = true)
        }
    }
}

private fun isNight(hour: Int) = hour !in 6..18

private fun getWeatherStyle(code: Int, hour: Int): Pair<List<Color>, WeatherEffect> {
    val baseColors = when (hour) {
        in 6..8 -> listOf(Color(0xFFFF9E80), Color(0xFFFF5252)) // Sunrise/Morning
        in 9..16 -> listOf(Color(0xFF4FC3F7), Color(0xFF0288D1)) // Day/Afternoon
        in 17..19 -> listOf(Color(0xFFF4511E), Color(0xFF3949AB)) // Sunset/Evening
        else -> listOf(Color(0xFF0F2027), Color(0xFF203A43), Color(0xFF2C5364)) // Night
    }

    val effect = when (code) {
        0 -> WeatherEffect.Clear
        1, 2, 3, 45, 48 -> WeatherEffect.Clouds
        51, 53, 55, 61, 63, 65, 80, 81, 82 -> WeatherEffect.Rain
        71, 73, 75, 85, 86 -> WeatherEffect.Snow
        95, 96, 99 -> WeatherEffect.Thunder
        else -> WeatherEffect.Clear
    }

    // Adjust colors for overcast/rainy conditions
    val finalColors = if (effect != WeatherEffect.Clear) {
        baseColors.map { it.copy(alpha = 0.8f).compositeOver(Color.DarkGray) }
    } else {
        baseColors
    }

    return finalColors to effect
}

private fun DrawScope.drawRain(time: Float, isThunder: Boolean = false) {
    val random = Random(42)
    val dropCount = 100
    for (i in 0 until dropCount) {
        val x = random.nextFloat() * size.width
        val speed = 1500f + random.nextFloat() * 1000f
        val y = ((time * speed + i * 50f) % size.height)
        
        drawLine(
            color = Color.White.copy(alpha = 0.3f),
            start = Offset(x, y),
            end = Offset(x, y + 20f),
            strokeWidth = 2f
        )
    }
}

private fun DrawScope.drawSnow(time: Float) {
    val random = Random(42)
    val flakeCount = 50
    for (i in 0 until flakeCount) {
        val xBase = random.nextFloat() * size.width
        val drift = kotlin.math.sin(time * 2 * Math.PI.toFloat() + i) * 20f
        val speed = 500f + random.nextFloat() * 500f
        val y = ((time * speed + i * 100f) % size.height)
        
        drawCircle(
            color = Color.White.copy(alpha = 0.6f),
            radius = 4f + random.nextFloat() * 4f,
            center = Offset(xBase + drift, y)
        )
    }
}

private fun DrawScope.drawStars(time: Float) {
    val random = Random(42)
    val starCount = 80
    for (i in 0 until starCount) {
        val x = random.nextFloat() * size.width
        val y = random.nextFloat() * size.height
        val alpha = 0.2f + (kotlin.math.sin(time * 2 * Math.PI.toFloat() * 2 + i) + 1f) / 2f * 0.6f
        
        drawCircle(
            color = Color.White.copy(alpha = alpha),
            radius = 1.5f,
            center = Offset(x, y)
        )
    }
}

private fun DrawScope.drawClouds(time: Float) {
    val random = Random(42)
    for (i in 0 until 5) {
        val x = (random.nextFloat() * size.width + time * 100f) % (size.width + 400f) - 200f
        val y = random.nextFloat() * 200f
        
        drawCircle(
            color = Color.White.copy(alpha = 0.05f),
            radius = 150f + random.nextFloat() * 100f,
            center = Offset(x, y)
        )
    }
}
