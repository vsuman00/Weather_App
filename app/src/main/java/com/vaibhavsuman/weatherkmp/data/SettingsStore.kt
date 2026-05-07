package com.vaibhavsuman.weatherkmp.data

import android.content.Context
import com.vaibhavsuman.weatherkmp.domain.WeatherLocation
import com.vaibhavsuman.weatherkmp.domain.WeatherUnit

interface SettingsStore {
    fun saveLocation(location: WeatherLocation)
    fun getSavedLocation(): WeatherLocation?
    fun saveUnit(unit: WeatherUnit)
    fun getUnit(): WeatherUnit
}

class AndroidSettingsStore(context: Context) : SettingsStore {
    private val preferences = context.getSharedPreferences("weather_settings", Context.MODE_PRIVATE)

    override fun saveLocation(location: WeatherLocation) {
        preferences.edit()
            .putLong(KEY_LOCATION_ID, location.id)
            .putString(KEY_LOCATION_NAME, location.name)
            .putString(KEY_LOCATION_COUNTRY, location.country)
            .putLong(KEY_LOCATION_LATITUDE, location.latitude.toRawBits())
            .putLong(KEY_LOCATION_LONGITUDE, location.longitude.toRawBits())
            .putString(KEY_LOCATION_TIMEZONE, location.timezone)
            .apply()
    }

    override fun getSavedLocation(): WeatherLocation? {
        if (!preferences.contains(KEY_LOCATION_ID)) return null

        return WeatherLocation(
            id = preferences.getLong(KEY_LOCATION_ID, 0L),
            name = preferences.getString(KEY_LOCATION_NAME, "").orEmpty(),
            country = preferences.getString(KEY_LOCATION_COUNTRY, "").orEmpty(),
            latitude = Double.fromBits(preferences.getLong(KEY_LOCATION_LATITUDE, 0.0.toRawBits())),
            longitude = Double.fromBits(preferences.getLong(KEY_LOCATION_LONGITUDE, 0.0.toRawBits())),
            timezone = preferences.getString(KEY_LOCATION_TIMEZONE, "UTC").orEmpty(),
        )
    }

    override fun saveUnit(unit: WeatherUnit) {
        preferences.edit().putString(KEY_UNIT, unit.name).apply()
    }

    override fun getUnit(): WeatherUnit =
        runCatching {
            WeatherUnit.valueOf(preferences.getString(KEY_UNIT, WeatherUnit.Celsius.name).orEmpty())
        }.getOrDefault(WeatherUnit.Celsius)

    private companion object {
        private const val KEY_LOCATION_ID = "location.id"
        private const val KEY_LOCATION_NAME = "location.name"
        private const val KEY_LOCATION_COUNTRY = "location.country"
        private const val KEY_LOCATION_LATITUDE = "location.latitude"
        private const val KEY_LOCATION_LONGITUDE = "location.longitude"
        private const val KEY_LOCATION_TIMEZONE = "location.timezone"
        private const val KEY_UNIT = "weather.unit"
    }
}
