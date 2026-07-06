# MovieApp

MovieApp is a Kotlin Android movie application built with Jetpack Compose and Material 3. It uses TMDB for movie data and Room for local favorite movie persistence.

## Features

- Home screen with Popular Movie, Top Rated, and Now Playing sections.
- Movie detail screen with overview, artwork, rating, vote count, and reviews.
- Favorite and unfavorite support backed by a local Room database.
- Favorite Movies screen with saved movies sorted by newest saved first.
- Share action from the movie detail screen.
- Loading, empty, partial failure, full failure, retry, and configuration error states.

## Tech Stack

- Kotlin
- Jetpack Compose and Material 3
- Clean Architecture with MVVM
- Hilt dependency injection
- Retrofit, OkHttp, and Kotlin Serialization
- Type-safe Compose Navigation
- Coil image loading
- Coroutines and Flow
- Room
- JUnit and Compose UI tests

## Project Structure

```text
app/src/main/java/com/dimasarya/movie/
├── core/                 # Shared config, networking, DI, and common result types
├── data/                 # Remote API, DTOs, Room entities/DAO, repository implementation
├── domain/               # Domain models, repository contract, and use cases
├── presentation/         # Compose screens, ViewModels, UI state, and navigation
└── ui/theme/             # Compose theme setup
```

## Requirements

- Android Studio or Android SDK command-line tools.
- JDK 11 or newer.
- TMDB API credentials.
- Android SDK with compile SDK 36 installed.

The app targets SDK 35 and supports min SDK 24.

## TMDB Configuration

TMDB credentials are read from `local.properties` and exposed through generated `BuildConfig` fields. Do not commit real credentials.

Add these values to `local.properties`:

```properties
TMDB_BASE_URL=https://api.themoviedb.org/3/
TMDB_API_KEY=your_api_key
TMDB_BEARER_TOKEN=your_bearer_token
```

Either `TMDB_API_KEY` or `TMDB_BEARER_TOKEN` must be present. If configuration is missing, the app shows a readable configuration error instead of crashing.

## Build

```bash
./gradlew :app:compileDebugKotlin
```

## Test

Run JVM unit tests:

```bash
./gradlew :app:testDebugUnitTest
```

Run Android instrumented tests on a connected device or emulator:

```bash
./gradlew :app:connectedDebugAndroidTest
```
