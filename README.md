# fastfeed

A native Android app that helps you consume social feeds intentionally instead of endlessly.

## What it does

fastfeed is a time-boxed feed launcher. You configure the apps you want to check (X, Reddit, Instagram, Deepstash, etc.), how much time you want to spend on each, and the order you want to go through them. When you start a session, fastfeed tracks your foreground app usage and shows a persistent notification with a countdown.

Key behaviors:

- **Intentional switching** — fastfeed never auto-launches another app. A notification lets you switch to the next feed when you're ready.
- **Pause on leave** — if you leave a feed app, the timer pauses automatically.
- **Smart handoff** — if you open another app in your feed list, that app's timer resumes.
- **Overtime tracking** — when a budget runs out, the timer keeps running in overtime so you can see exactly where you exceeded.
- **Time-of-day configs** — different configs for morning, work, evening, etc., with a default fallback.
- **Session persistence** — if the OS kills the service, session state is saved to DataStore and offered for resume on next launch.

## Status

MVP implementation complete on `feat/fastfeed-mvp` (15 commits, 40 Kotlin files). All unit tests pass, debug APK builds successfully.

- Design spec: [`docs/superpowers/specs/2026-06-29-fastfeed-design.md`](docs/superpowers/specs/2026-06-29-fastfeed-design.md)
- Implementation plan: [`docs/superpowers/plans/2026-06-29-fastfeed.md`](docs/superpowers/plans/2026-06-29-fastfeed.md)

## Tech stack

- Kotlin 2.0
- Jetpack Compose + Material3
- Hilt (DI)
- Room (session history)
- DataStore Preferences (config + session state)
- Coroutines / Flow
- UsageStatsManager (foreground app detection)

## Project structure

```
app/src/main/java/com/lawrathod/fastfeed/
├── MainActivity.kt
├── FastFeedApplication.kt
├── data/
│   ├── local/
│   │   ├── AppConfigDataSource.kt      # DataStore-backed config persistence
│   │   ├── DefaultConfig.kt            # Built-in default feed config
│   │   ├── FastFeedDatabase.kt         # Room database
│   │   ├── SessionDao.kt               # Room DAO for completed sessions
│   │   ├── SessionStateDataSource.kt   # Active session persistence (kill-resume)
│   │   └── model/                      # Room entities
│   ├── model/                          # Domain models (FeedConfig, SessionState, etc.)
│   ├── repository/                     # Repository interfaces + impls
│   └── provider/                       # InstalledAppsProvider
├── di/                                 # Hilt AppModule
├── service/                            # FeedSessionService, AppUsageTracker, NotificationHelper
├── ui/
│   ├── FastFeedApp.kt                  # Navigation host
│   ├── theme/                          # Material3 theme
│   ├── home/                           # HomeScreen + HomeViewModel
│   ├── config/                         # ConfigScreen + ConfigViewModel
│   ├── stats/                          # StatsScreen + StatsViewModel
│   └── permissions/                    # PermissionsScreen + PermissionsViewModel
└── util/
    ├── ConfigEditHelper.kt             # Immutable config editing logic
    ├── PermissionChecker.kt            # Usage-stats & notification permission checks
    └── TimeOfDayResolver.kt            # Select active config by current time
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
