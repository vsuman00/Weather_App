package com.vaibhavsuman.weatherkmp

import com.vaibhavsuman.weatherkmp.data.CurrentDto
import com.vaibhavsuman.weatherkmp.data.DailyDto
import com.vaibhavsuman.weatherkmp.data.ForecastResponseDto
import com.vaibhavsuman.weatherkmp.data.HourlyDto
import com.vaibhavsuman.weatherkmp.data.describeWeatherCode
import com.vaibhavsuman.weatherkmp.data.toDomain
import com.vaibhavsuman.weatherkmp.domain.WeatherLocation
import com.vaibhavsuman.weatherkmp.domain.WeatherUnit
import kotlin.test.Test
import kotlin.test.assertEquals

class WeatherMapperTest {
    @Test
    fun mapsForecastIntoWeatherReport() {
        val report = forecastDto().toDomain(location(), WeatherUnit.Celsius)

        assertEquals("Paris, France", report.location.displayName)
        assertEquals(18.4, report.current.temperature)
        assertEquals("Rain", report.current.condition)
        assertEquals(2, report.hourly.size)
        assertEquals("Mostly clear", report.hourly.first().condition)
        assertEquals(2, report.daily.size)
        assertEquals("Cloudy", report.daily.first().condition)
    }

    @Test
    fun mapsUnknownWeatherCodeToUnknown() {
        assertEquals("Unknown", describeWeatherCode(999))
    }

    private fun forecastDto() =
        ForecastResponseDto(
            current = CurrentDto(
                time = "2026-05-07T12:00",
                temperature = 18.4,
                weatherCode = 61,
                windSpeed = 12.0,
            ),
            hourly = HourlyDto(
                time = listOf("2026-05-07T12:00", "2026-05-07T13:00"),
                temperature = listOf(18.4, 19.1),
                weatherCode = listOf(1, 0),
            ),
            daily = DailyDto(
                time = listOf("2026-05-07", "2026-05-08"),
                high = listOf(21.0, 23.0),
                low = listOf(12.0, 13.0),
                weatherCode = listOf(3, 80),
            ),
        )

    private fun location() =
        WeatherLocation(
            id = 1,
            name = "Paris",
            country = "France",
            latitude = 48.85,
            longitude = 2.35,
            timezone = "Europe/Paris",
        )
}
