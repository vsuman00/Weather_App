package com.vaibhavsuman.weatherkmp.data

import com.vaibhavsuman.weatherkmp.domain.WeatherLocation
import com.vaibhavsuman.weatherkmp.domain.WeatherReport
import com.vaibhavsuman.weatherkmp.domain.WeatherUiState
import com.vaibhavsuman.weatherkmp.domain.WeatherUnit

class WeatherRepository(
    private val service: WeatherService,
    private val settingsStore: SettingsStore,
) {
    private var cachedReport: WeatherReport? = null

    fun savedLocation(): WeatherLocation? = settingsStore.getSavedLocation()

    fun cachedReport(): WeatherReport? = cachedReport

    fun currentUnit(): WeatherUnit = settingsStore.getUnit()

    fun saveUnit(unit: WeatherUnit) {
        settingsStore.saveUnit(unit)
    }

    suspend fun searchLocations(query: String): Result<List<WeatherLocation>> =
        runCatching { service.searchLocations(query) }

    suspend fun refresh(location: WeatherLocation): WeatherUiState {
        settingsStore.saveLocation(location)
        return runCatching {
            service.getForecast(location, settingsStore.getUnit())
        }.fold(
            onSuccess = { report ->
                cachedReport = report
                WeatherUiState.Content(report)
            },
            onFailure = { error ->
                WeatherUiState.Error(
                    message = error.message ?: "Could not load weather right now.",
                    cachedReport = cachedReport,
                )
            },
        )
    }
}
