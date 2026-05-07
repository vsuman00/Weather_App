package com.vaibhavsuman.weatherkmp.data

import com.vaibhavsuman.weatherkmp.domain.WeatherLocation
import com.vaibhavsuman.weatherkmp.domain.WeatherReport
import com.vaibhavsuman.weatherkmp.domain.WeatherUnit

interface WeatherService {
    suspend fun searchLocations(query: String): List<WeatherLocation>
    suspend fun getForecast(location: WeatherLocation, unit: WeatherUnit): WeatherReport
}
