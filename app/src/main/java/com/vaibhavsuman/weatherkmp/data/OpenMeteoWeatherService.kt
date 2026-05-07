package com.vaibhavsuman.weatherkmp.data

import com.vaibhavsuman.weatherkmp.domain.WeatherLocation
import com.vaibhavsuman.weatherkmp.domain.WeatherReport
import com.vaibhavsuman.weatherkmp.domain.WeatherUnit
import java.net.HttpURLConnection
import java.net.URLEncoder
import java.net.URL
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.serialization.json.Json

class OpenMeteoWeatherService(
    private val json: Json = Json { ignoreUnknownKeys = true },
) : WeatherService {
    override suspend fun searchLocations(query: String): List<WeatherLocation> {
        val normalized = query.trim()
        if (normalized.length < 2) return emptyList()

        val encoded = URLEncoder.encode(normalized, Charsets.UTF_8.name())
        val response = getJson(
            "https://geocoding-api.open-meteo.com/v1/search" +
                "?name=$encoded&count=10&language=en&format=json",
        )
        return json.decodeFromString<GeocodingResponseDto>(response).results.map { it.toDomain() }
    }

    override suspend fun getForecast(location: WeatherLocation, unit: WeatherUnit): WeatherReport {
        val url = "https://api.open-meteo.com/v1/forecast" +
            "?latitude=${location.latitude}" +
            "&longitude=${location.longitude}" +
            "&timezone=${URLEncoder.encode(location.timezone, Charsets.UTF_8.name())}" +
            "&temperature_unit=${unit.apiValue}" +
            "&forecast_days=7" +
            "&current=temperature_2m,weather_code,wind_speed_10m" +
            "&hourly=temperature_2m,weather_code" +
            "&daily=weather_code,temperature_2m_max,temperature_2m_min"

        return json.decodeFromString<ForecastResponseDto>(getJson(url)).toDomain(location, unit)
    }

    private suspend fun getJson(url: String): String =
        withContext(Dispatchers.IO) {
            val connection = URL(url).openConnection() as HttpURLConnection
            connection.connectTimeout = 10_000
            connection.readTimeout = 10_000
            connection.requestMethod = "GET"

            try {
                val code = connection.responseCode
                if (code !in 200..299) {
                    error("Weather service returned HTTP $code.")
                }
                connection.inputStream.bufferedReader().use { it.readText() }
            } finally {
                connection.disconnect()
            }
        }
}
