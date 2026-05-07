package com.vaibhavsuman.weatherkmp.data

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class GeocodingResponseDto(
    val results: List<LocationDto> = emptyList(),
)

@Serializable
data class LocationDto(
    val id: Long,
    val name: String,
    val latitude: Double,
    val longitude: Double,
    val country: String = "",
    val timezone: String = "UTC",
)

@Serializable
data class ForecastResponseDto(
    val current: CurrentDto,
    val hourly: HourlyDto,
    val daily: DailyDto,
)

@Serializable
data class CurrentDto(
    val time: String,
    @SerialName("temperature_2m")
    val temperature: Double,
    @SerialName("weather_code")
    val weatherCode: Int,
    @SerialName("wind_speed_10m")
    val windSpeed: Double = 0.0,
)

@Serializable
data class HourlyDto(
    val time: List<String> = emptyList(),
    @SerialName("temperature_2m")
    val temperature: List<Double> = emptyList(),
    @SerialName("weather_code")
    val weatherCode: List<Int> = emptyList(),
)

@Serializable
data class DailyDto(
    val time: List<String> = emptyList(),
    @SerialName("temperature_2m_max")
    val high: List<Double> = emptyList(),
    @SerialName("temperature_2m_min")
    val low: List<Double> = emptyList(),
    @SerialName("weather_code")
    val weatherCode: List<Int> = emptyList(),
)
