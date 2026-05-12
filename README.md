# WeatherKMP

WeatherKMP is a modern, Android-first weather application built with a focus on clean architecture and beautiful UI. It is designed to be Kotlin Multiplatform (KMP) ready, with logic cleanly separated to facilitate a future iOS expansion.

## 🚀 Features

- **Global City Search**: Search for any city worldwide using Open-Meteo geocoding.
- **Detailed Forecasts**: Access current weather conditions, 24-hour hourly projections, and a 7-day extended forecast.
- **Immersive UI**:
    - **Dynamic Backgrounds**: Real-time canvas animations (Rain, Snow, Clouds, Clear/Stars, Thunder) that react to the current weather code.
    - **Glassmorphism Design**: A sleek, modern aesthetic using semi-transparent surfaces and blurred backgrounds.
- **Unit Support**: Toggle between Celsius and Fahrenheit.
- **Persistence**: Automatically saves your last selected city and unit preference.
- **Robust State Handling**: Gracefully handles loading, empty search results, network errors, and displays cached weather when offline.

## 🛠 Tech Stack

- **UI**: [Jetpack Compose](https://developer.android.com/compose) with custom Canvas animations.
- **Concurrency**: [Kotlin Coroutines](https://kotlinlang.org/docs/coroutines-overview.html) & [Flow](https://kotlinlang.org/docs/flow.html).
- **Networking**: Standard `HttpURLConnection` (to keep dependencies light for KMP transition).
- **Serialization**: [Kotlinx Serialization](https://github.com/Kotlin/kotlinx.serialization).
- **Data Source**: [Open-Meteo API](https://open-meteo.com/) (Free, no API key required).

## 🏗 Architecture

The project follows **Clean Architecture** principles, split into three distinct layers within the `:app` module:

1.  **UI Layer**: Jetpack Compose screens, ViewModels (using `StateFlow`), and custom animations.
2.  **Domain Layer**: Pure Kotlin models and interfaces representing the core business logic.
3.  **Data Layer**: Repository implementation, API services, and SharedPreferences-based persistence.

> [!NOTE]
> This structure allows the **Domain** and **Data** layers to be easily extracted into a KMP `shared` module for iOS support in the next phase.

## 🏃 Run

1. Open the project in **Android Studio (Ladybug or newer)**.
2. Let Gradle synchronize dependencies.
3. Run the `app` configuration on an emulator or physical device (Min SDK 23).

### Useful Commands

```bash
# Run unit tests
./gradlew :app:testDebugUnitTest

# Assemble debug APK
./gradlew :app:assembleDebug
```

## 📝 Notes

- **Current Scope**: Android is the primary target. GPS, Maps, and Weather Alerts are intentionally excluded to keep the core KMP-ready logic focused.
- **KMP Migration**: Ready for `shared` module extraction.
