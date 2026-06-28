# Agent Context for fastfeed

This file helps AI coding agents navigate and contribute to the fastfeed project effectively.

## Project identity

fastfeed is a **native Kotlin Android app** for intentional social feed consumption. It is not a web app, not a wrapper, and not a blocker. It launches real apps and tracks time spent using `UsageStatsManager`.

## Essential documents

- **Design spec:** `docs/superpowers/specs/2026-06-29-fastfeed-design.md`
- **Implementation plan:** `docs/superpowers/plans/2026-06-29-fastfeed.md`
- **This file:** `AGENTS.md`
- **Project context:** `.agents/`

## Architecture at a glance

- Single `MainActivity` with Jetpack Compose navigation.
- MVVM: screens have ViewModels, ViewModels use repositories.
- Repositories abstract DataStore (configs) and Room (session history).
- A foreground `FeedSessionService` owns the session timer and notification.
- `AppUsageTracker` polls `UsageStatsManager` to detect the foreground app.
- `AppLauncher` opens feed apps via explicit Intents.

## Key conventions

- Kotlin only. No Java.
- Kotlin DSL for Gradle (`*.gradle.kts`).
- Hilt for dependency injection.
- Material3 for Compose UI.
- Immutable data classes (`val` properties).
- Package namespace: `com.lawrathod.fastfeed`.
- Minimum SDK 26, target/compile SDK 35.

## Permissions the app needs

- `PACKAGE_USAGE_STATS` — detect foreground app.
- `FOREGROUND_SERVICE` — run `FeedSessionService`.
- `POST_NOTIFICATIONS` — session notification on Android 13+.
- Ignore battery optimizations — keep service alive.

## How to verify work

```bash
# Build the debug APK
./gradlew :app:assembleDebug

# Run unit tests
./gradlew :app:testDebugUnitTest
```

## Decision log

- **No AccessibilityService.** We intentionally use `UsageStatsManager` polling to avoid sensitive-permission friction. An AccessibilityService mode may be added later as an advanced option.
- **No auto-launch.** The user controls every app launch via the notification. The service only tracks and notifies.
- **Pause on leave.** Timers are active only when a configured feed app is in the foreground.

## Common pitfalls

- Foreground service must call `startForeground()` within 5 seconds of `onStartCommand()`.
- `UsageStatsManager` requires the user to grant usage access in system settings; handle denial gracefully.
- `getLaunchIntentForPackage()` can return null for apps without a launcher entry.
- Background restrictions vary by OEM; guide users to disable battery optimization.

## Contact / owner

- Repository: `git@github.com:lawRathod/fastfeed.git`
