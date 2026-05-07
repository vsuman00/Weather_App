package com.vaibhavsuman.weatherkmp

import com.vaibhavsuman.weatherkmp.data.SettingsStore
import com.vaibhavsuman.weatherkmp.data.WeatherRepository
import com.vaibhavsuman.weatherkmp.data.WeatherService
import com.vaibhavsuman.weatherkmp.domain.CurrentWeather
import com.vaibhavsuman.weatherkmp.domain.WeatherLocation
import com.vaibhavsuman.weatherkmp.domain.WeatherReport
import com.vaibhavsuman.weatherkmp.domain.WeatherUiState
import com.vaibhavsuman.weatherkmp.domain.WeatherUnit
import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertIs
import kotlin.test.assertNull

class WeatherRepositoryTest {
    @Test
    fun returnsSavedLocationFromSettings() {
        val settings = FakeSettingsStore(persistedLocation = location())
        val repository = WeatherRepository(FakeWeatherService(), settings)

        assertEquals(location(), repository.savedLocation())
    }

    @Test
    fun savesLocationAndReturnsContentOnRefresh() = runTest {
        val settings = FakeSettingsStore()
        val repository = WeatherRepository(FakeWeatherService(report = report()), settings)

        val state = repository.refresh(location())

        assertIs<WeatherUiState.Content>(state)
        assertEquals(location(), settings.persistedLocation)
        assertEquals(report(), repository.cachedReport())
    }

    @Test
    fun refreshUsesSelectedUnitFromSettings() = runTest {
        val settings = FakeSettingsStore(unit = WeatherUnit.Fahrenheit)
        val service = FakeWeatherService(report = report(unit = WeatherUnit.Fahrenheit))
        val repository = WeatherRepository(service, settings)

        val state = repository.refresh(location())

        assertIs<WeatherUiState.Content>(state)
        assertEquals(WeatherUnit.Fahrenheit, service.requestedUnit)
        assertEquals(WeatherUnit.Fahrenheit, state.report.unit)
    }

    @Test
    fun savesSelectedUnitToSettings() {
        val settings = FakeSettingsStore()
        val repository = WeatherRepository(FakeWeatherService(), settings)

        repository.saveUnit(WeatherUnit.Fahrenheit)

        assertEquals(WeatherUnit.Fahrenheit, repository.currentUnit())
    }

    @Test
    fun returnsErrorWithCachedReportWhenRefreshFails() = runTest {
        val repository = WeatherRepository(FakeWeatherService(report = report()), FakeSettingsStore())
        repository.refresh(location())

        val failedRepository = WeatherRepository(
            service = FakeWeatherService(error = IllegalStateException("network down")),
            settingsStore = FakeSettingsStore(),
        )
        failedRepository.refresh(location())

        val failedState = failedRepository.refresh(location())

        assertIs<WeatherUiState.Error>(failedState)
        assertEquals("network down", failedState.message)
        assertNull(failedState.cachedReport)
    }

    @Test
    fun searchesLocationsThroughService() = runTest {
        val repository = WeatherRepository(
            FakeWeatherService(searchResults = listOf(location())),
            FakeSettingsStore(),
        )

        val result = repository.searchLocations("Paris")

        assertEquals(listOf(location()), result.getOrThrow())
    }

    private class FakeWeatherService(
        private val searchResults: List<WeatherLocation> = emptyList(),
        private val report: WeatherReport = report(),
        private val error: Throwable? = null,
    ) : WeatherService {
        var requestedUnit: WeatherUnit? = null
            private set

        override suspend fun searchLocations(query: String): List<WeatherLocation> {
            error?.let { throw it }
            return searchResults
        }

        override suspend fun getForecast(location: WeatherLocation, unit: WeatherUnit): WeatherReport {
            requestedUnit = unit
            error?.let { throw it }
            return report
        }
    }

    private class FakeSettingsStore(
        var persistedLocation: WeatherLocation? = null,
        private var unit: WeatherUnit = WeatherUnit.Celsius,
    ) : SettingsStore {
        override fun saveLocation(location: WeatherLocation) {
            persistedLocation = location
        }

        override fun getSavedLocation(): WeatherLocation? = persistedLocation

        override fun saveUnit(unit: WeatherUnit) {
            this.unit = unit
        }

        override fun getUnit(): WeatherUnit = unit
    }

    private companion object {
        fun location() =
            WeatherLocation(
                id = 1,
                name = "Paris",
                country = "France",
                latitude = 48.85,
                longitude = 2.35,
                timezone = "Europe/Paris",
            )

        fun report(unit: WeatherUnit = WeatherUnit.Celsius) =
            WeatherReport(
                location = location(),
                current = CurrentWeather(
                    temperature = 18.4,
                    weatherCode = 61,
                    condition = "Rain",
                    windSpeed = 12.0,
                    observedAt = "2026-05-07T12:00",
                ),
                hourly = emptyList(),
                daily = emptyList(),
                unit = unit,
            )
    }
}
