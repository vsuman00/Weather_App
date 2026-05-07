package com.vaibhavsuman.weatherkmp.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.vaibhavsuman.weatherkmp.data.AndroidSettingsStore
import com.vaibhavsuman.weatherkmp.data.OpenMeteoWeatherService
import com.vaibhavsuman.weatherkmp.data.WeatherRepository
import com.vaibhavsuman.weatherkmp.domain.WeatherLocation
import com.vaibhavsuman.weatherkmp.domain.WeatherUiState
import com.vaibhavsuman.weatherkmp.domain.WeatherUnit
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

class WeatherViewModel(application: Application) : AndroidViewModel(application) {
    private val repository = WeatherRepository(
        service = OpenMeteoWeatherService(),
        settingsStore = AndroidSettingsStore(application),
    )

    private val _weatherState = MutableStateFlow<WeatherUiState>(WeatherUiState.SearchPrompt)
    val weatherState: StateFlow<WeatherUiState> = _weatherState

    private val _searchState = MutableStateFlow<SearchState>(SearchState.Idle)
    val searchState: StateFlow<SearchState> = _searchState

    private val _selectedUnit = MutableStateFlow(repository.currentUnit())
    val selectedUnit: StateFlow<WeatherUnit> = _selectedUnit

    private var selectedLocation: WeatherLocation? = null

    fun start() {
        val saved = repository.savedLocation()
        if (saved == null) {
            _weatherState.value = WeatherUiState.SearchPrompt
            return
        }
        selectedLocation = saved
        refresh()
    }

    fun search(query: String) {
        if (query.trim().length < 2) {
            _searchState.value = SearchState.Idle
            return
        }

        _searchState.value = SearchState.Loading
        viewModelScope.launch {
            repository.searchLocations(query)
                .onSuccess { locations ->
                    _searchState.value = if (locations.isEmpty()) {
                        SearchState.Empty
                    } else {
                        SearchState.Results(locations)
                    }
                }
                .onFailure { error ->
                    _searchState.value = SearchState.Error(error.message ?: "Search failed.")
                }
        }
    }

    fun selectLocation(location: WeatherLocation) {
        selectedLocation = location
        _searchState.value = SearchState.Idle
        refresh()
    }

    fun selectUnit(unit: WeatherUnit) {
        if (unit == _selectedUnit.value) return

        repository.saveUnit(unit)
        _selectedUnit.value = unit
        refresh()
    }

    fun refresh() {
        val location = selectedLocation ?: repository.savedLocation()
        if (location == null) {
            _weatherState.value = WeatherUiState.SearchPrompt
            return
        }

        _weatherState.value = WeatherUiState.Loading(repository.cachedReport())
        viewModelScope.launch {
            _weatherState.value = repository.refresh(location)
        }
    }
}

sealed interface SearchState {
    data object Idle : SearchState
    data object Loading : SearchState
    data object Empty : SearchState
    data class Results(val locations: List<WeatherLocation>) : SearchState
    data class Error(val message: String) : SearchState
}
