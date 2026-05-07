package com.vaibhavsuman.weatherkmp.data

import com.vaibhavsuman.weatherkmp.domain.CurrentWeather
import com.vaibhavsuman.weatherkmp.domain.DailyForecast
import com.vaibhavsuman.weatherkmp.domain.HourlyForecast
import com.vaibhavsuman.weatherkmp.domain.WeatherLocation
import com.vaibhavsuman.weatherkmp.domain.WeatherReport
import com.vaibhavsuman.weatherkmp.domain.WeatherUnit

fun LocationDto.toDomain(): WeatherLocation =
    WeatherLocation(
        id = id,
        name = name,
        country = country,
        latitude = latitude,
        longitude = longitude,
        timezone = timezone,
    )

fun ForecastResponseDto.toDomain(location: WeatherLocation, unit: WeatherUnit): WeatherReport {
    val hourlyItems = hourly.time.indices.take(24).mapNotNull { index ->
        val temperature = hourly.temperature.getOrNull(index) ?: return@mapNotNull null
        val code = hourly.weatherCode.getOrNull(index) ?: return@mapNotNull null
        HourlyForecast(
            time = hourly.time[index],
            temperature = temperature,
            weatherCode = code,
            condition = describeWeatherCode(code),
        )
    }

    val dailyItems = daily.time.indices.take(7).mapNotNull { index ->
        val high = daily.high.getOrNull(index) ?: return@mapNotNull null
        val low = daily.low.getOrNull(index) ?: return@mapNotNull null
        val code = daily.weatherCode.getOrNull(index) ?: return@mapNotNull null
        DailyForecast(
            date = daily.time[index],
            high = high,
            low = low,
            weatherCode = code,
            condition = describeWeatherCode(code),
        )
    }

    return WeatherReport(
        location = location,
        current = CurrentWeather(
            temperature = current.temperature,
            weatherCode = current.weatherCode,
            condition = describeWeatherCode(current.weatherCode),
            windSpeed = current.windSpeed,
            observedAt = current.time,
        ),
        hourly = hourlyItems,
        daily = dailyItems,
        unit = unit,
    )
}

fun describeWeatherCode(code: Int): String =
    when (code) {
        0 -> "Clear"
        1, 2 -> "Mostly clear"
        3 -> "Cloudy"
        45, 48 -> "Fog"
        51, 53, 55 -> "Drizzle"
        56, 57 -> "Freezing drizzle"
        61, 63, 65 -> "Rain"
        66, 67 -> "Freezing rain"
        71, 73, 75 -> "Snow"
        77 -> "Snow grains"
        80, 81, 82 -> "Showers"
        85, 86 -> "Snow showers"
        95 -> "Thunderstorm"
        96, 99 -> "Thunderstorm with hail"
        else -> "Unknown"
    }
