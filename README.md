# fastfeed

A native Android app that helps you consume social feeds intentionally instead of endlessly.

## What it does

fastfeed is a time-boxed feed launcher. You configure the apps you want to check (X, Reddit, Instagram, Deepstash, etc.), how much time you want to spend on each, and the order you want to go through them. When you start a session, fastfeed tracks your foreground app usage and shows a persistent notification with a countdown.

Key behaviors:

- **Intentional switching** — fastfeed never auto-launches another app. A notification lets you switch to the next feed when you’re ready.
- **Pause on leave** — if you leave a feed app, the timer pauses automatically.
- **Smart handoff** — if you open another app in your feed list, that app’s timer resumes.
- **Overtime tracking** — when a budget runs out, the timer keeps running in overtime so you can see exactly where you exceeded.
- **Time-of-day configs** — different configs for morning, work, evening, etc., with a default fallback.

## Status

This project is being revived from a clean slate. The Next.js scaffold has been removed and a native Kotlin Android implementation is in progress.

- Design spec: [`docs/superpowers/specs/2026-06-29-fastfeed-design.md`](docs/superpowers/specs/2026-06-29-fastfeed-design.md)
- Implementation plan: [`docs/superpowers/plans/2026-06-29-fastfeed.md`](docs/superpowers/plans/2026-06-29-fastfeed.md)

## Tech stack

- Kotlin
- Jetpack Compose
- Hilt
- Room
- DataStore
- Coroutines / Flow
- UsageStatsManager

## Project structure

```
app/src/main/java/com/lawrathod/fastfeed/
├── MainActivity.kt
├── FastFeedApplication.kt
├── data/
│   ├── local/         # DataStore, Room DAOs, database
│   ├── model/         # Domain models
│   ├── repository/    # Repository interfaces and implementations
│   └── provider/      # Installed apps provider
├── di/                # Hilt modules
├── service/           # Foreground session service, usage tracker, notification helper
├── ui/                # Compose screens and ViewModels
└── util/              # Time-of-day resolver, permission checker
```

## Setup

1. Install Java 17 (the Android Gradle Plugin requires it).
2. Install the Android SDK (API 35, build-tools 35.0.0).
3. Create `local.properties` in the project root with your SDK path:
   ```properties
   sdk.dir=/path/to/your/android-sdk
   ```
4. Sync Gradle and build.

## Build

```bash
./gradlew :app:assembleDebug
```

## Run tests

```bash
./gradlew :app:testDebugUnitTest
```

## License

MIT
