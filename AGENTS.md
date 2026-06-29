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

- Single `MainActivity` with Jetpack Compose navigation (Home, Config, Stats, Permissions screens).
- MVVM: screens have ViewModels, ViewModels use repositories.
- Repositories abstract DataStore (configs + session state) and Room (session history).
- A foreground `FeedSessionService` owns the session timer and notification.
- `AppUsageTracker` polls `UsageStatsManager` to detect the foreground app.
- `AppLauncher` opens feed apps via explicit Intents (catches `ActivityNotFoundException`).
- `SessionStateDataSource` persists active session state every 10 seconds for OS-kill resilience.

## Key conventions

- Kotlin only. No Java.
- Kotlin DSL for Gradle (`*.gradle.kts`).
- Hilt for dependency injection.
- Material3 for Compose UI.
- Immutable data classes (`val` properties).
- Package namespace: `com.lawrathod.fastfeed`.
- Minimum SDK 26, target/compile SDK 35.
- Thread safety: `FeedSessionService` uses `AtomicReference<SessionState>` for state shared between coroutine and main thread.
- JSON deserialization is always wrapped in `try/catch` with safe fallbacks.

## Permissions the app needs

- `PACKAGE_USAGE_STATS` — detect foreground app.
- `FOREGROUND_SERVICE` + `FOREGROUND_SERVICE_SPECIAL_USE` — run `FeedSessionService`.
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

- **No AccessibilityService.** We use `UsageStatsManager` polling to avoid sensitive-permission friction. An AccessibilityService mode may be added later as an advanced option.
- **No auto-launch.** The user controls every app launch via the notification. The service only tracks and notifies.
- **Pause on leave.** Timers are active only when a configured feed app is in the foreground. Leaving the app pauses the timer; opening another feed app resumes the correct timer.
- **Session persistence via DataStore.** `SessionState` is serialized to DataStore every 10 seconds during an active session. On cold start, `HomeViewModel` detects unfinished sessions and offers resume. This avoids Room migration complexity for transient session state.
- **Destructive Room migration is off for MVP.** Database is at version 1 with no `fallbackToDestructiveMigration()`. Future schema changes must provide real migrations before any production release.
- **Uninstalled feed apps are filtered at session start.** `HomeViewModel` checks which configured apps are installed and shows a warning for missing ones.
- **Duplicate `ACTION_START` is ignored** if a session is already active — prevents data loss from accidentally overwriting in-progress session state.

## Common pitfalls

- Foreground service must call `startForeground()` within 5 seconds of `onStartCommand()`.
- `UsageStatsManager` requires the user to grant usage access in system settings; handle denial gracefully.
- `getLaunchIntentForPackage()` can throw `ActivityNotFoundException` — we catch it and return `false`.
- Background restrictions vary by OEM; guide users to disable battery optimization.
- `SessionState` uses `AtomicReference` for thread safety between the polling coroutine (`Dispatchers.Default`) and main-thread action handlers.
- JSON deserialization in `AppConfigDataSource` and `SessionRepository` is wrapped in `try/catch` to prevent crashes from corrupt data.
- Saving session state in `endSession()` uses `NonCancellable` to guarantee persistence even if the scope is cancelled.

## Contact / owner

- Repository: `git@github.com:lawRathod/fastfeed.git`
