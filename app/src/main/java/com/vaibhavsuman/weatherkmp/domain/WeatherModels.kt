package com.vaibhavsuman.weatherkmp.domain

data class WeatherLocation(
    val id: Long,
    val name: String,
    val country: String,
    val latitude: Double,
    val longitude: Double,
    val timezone: String,
) {
    val displayName: String
        get() = listOf(name, country).filter { it.isNotBlank() }.joinToString(", ")
}

data class CurrentWeather(
    val temperature: Double,
    val weatherCode: Int,
    val condition: String,
    val windSpeed: Double,
    val observedAt: String,
)

data class HourlyForecast(
    val time: String,
    val temperature: Double,
    val weatherCode: Int,
    val condition: String,
)

data class DailyForecast(
    val date: String,
    val high: Double,
    val low: Double,
    val weatherCode: Int,
    val condition: String,
)

data class WeatherReport(
    val location: WeatherLocation,
    val current: CurrentWeather,
    val hourly: List<HourlyForecast>,
    val daily: List<DailyForecast>,
    val unit: WeatherUnit,
)

enum class WeatherUnit(val apiValue: String, val symbol: String) {
    Celsius("celsius", "C"),
    Fahrenheit("fahrenheit", "F"),
}

sealed interface WeatherUiState {
    data object SearchPrompt : WeatherUiState
    data class Loading(val cachedReport: WeatherReport? = null) : WeatherUiState
    data class Content(val report: WeatherReport) : WeatherUiState
    data class Error(val message: String, val cachedReport: WeatherReport? = null) : WeatherUiState
}
