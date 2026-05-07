# WeatherKMP

WeatherKMP is an Android-first Kotlin weather app. It is structured with separate domain, data, and UI layers so the weather logic can move into a Kotlin Multiplatform shared module when the iOS phase starts.

## V1 Features

- Search cities with Open-Meteo geocoding.
- Load current weather, next 24 hours, and a 7-day forecast.
- Save the last selected city with SharedPreferences.
- Show search-first, loading, empty search, retry, error, and cached-weather states.
- Use Celsius by default, with model support for Fahrenheit.

## Run

Open the project in Android Studio, let Gradle sync, and run the `app` configuration.

Useful commands:

```bash
./gradlew :app:testDebugUnitTest
./gradlew :app:assembleDebug
```

## Notes

- Android is the only implemented target in this phase.
- GPS permission, maps, widgets, weather alerts, login, analytics, and crash reporting are intentionally out of scope.
- iOS/Kotlin Multiplatform can be added next by extracting `domain` and most of `data` into a shared module.
