# fastfeed Design Spec

## Overview

fastfeed is a native Android app built in Kotlin that helps users consume social feeds intentionally. Instead of opening Instagram, Reddit, X, or Deepstash directly and losing track of time, the user opens fastfeed, defines a session of apps and time budgets, and lets fastfeed track usage and orchestrate transitions.

The app never auto-launches another app. It intentionally keeps the user in control: a persistent notification shows the current app, remaining budget, and lets the user switch or end the session. If the user leaves a feed app, the timer pauses. If they open another configured feed app, that app’s timer takes over. Overtime is tracked so the user can see where they exceeded their budget.

## Goals

- Let users configure a list of feed apps, their order, and per-app time budgets.
- Provide sensible default configs plus time-of-day overrides.
- Track foreground app usage accurately enough for personal accountability.
- Keep the user in control of every app launch.
- Pause timers automatically when the user leaves a feed app.
- Resume the correct timer when the user opens another configured feed app.
- Record completed sessions and overtime for reflection.
- Work reliably across common Android devices without requiring AccessibilityService.

## Non-goals

- Blocking or forcing the user out of apps.
- Displaying feed content inside fastfeed.
- Cross-platform support in this iteration.
- Social features, accounts, or cloud sync.

## Architecture

### Single Activity + Jetpack Compose

`MainActivity` hosts all screens via Compose Navigation:

- `HomeScreen` — start a session, view active session state.
- `ConfigScreen` — choose feed apps, order, budgets, and time-of-day configs.
- `StatsScreen` — review completed sessions and overtime.
- `PermissionsScreen` — one-time setup for required permissions.

### Foreground service

`FeedSessionService` runs while a session is active. It owns the countdown logic, posts the persistent notification, queries `UsageStatsManager` to detect the foreground app, and coordinates timer state.

### Data layer

- `AppConfigRepository` (DataStore): persists feed configs, default config, and time-of-day overrides.
- `SessionRepository` (Room): persists completed sessions, per-app durations, and overtime.
- `InstalledAppsProvider`: reads installed packages so users can pick feed apps.

### Orchestration

`SessionManager` (ViewModel layer) validates configs, starts/stops `FeedSessionService`, and exposes session state to the UI.

## Components

| Component | Responsibility |
|-----------|----------------|
| `MainActivity` | Hosts Compose navigation. |
| `HomeViewModel` | Starts/stops sessions, observes active session state. |
| `ConfigViewModel` | Reads/writes feed configs and installed app list. |
| `StatsViewModel` | Reads completed sessions from Room. |
| `FeedSessionService` | Runs timer, posts notification, detects foreground app, coordinates switches. |
| `AppUsageTracker` | Wraps `UsageStatsManager` and returns the current foreground package. |
| `AppLauncher` | Builds explicit Intents to open feed apps. |
| `NotificationHelper` | Builds and updates the persistent session notification. |
| `AppConfigRepository` | DataStore-backed config persistence. |
| `SessionRepository` | Room-backed session history. |
| `InstalledAppsProvider` | Device package query and filtering. |

## Data flow & session lifecycle

1. User starts a session from `HomeScreen`.
2. `SessionManager` loads the active config based on current time and checks permissions.
3. `FeedSessionService` starts as a foreground service.
4. Service posts a notification:  
   *“Reddit — 5:00 left  [Switch] [Pause] [End]”*
5. User opens Reddit. `AppUsageTracker` detects Reddit is foreground and starts Reddit’s timer.
6. If the user leaves Reddit, the timer pauses automatically.
7. If the user opens another app in the feed list, that app’s timer resumes from its own budget.
8. If the user opens an app not in the feed list, the session remains paused; the notification reminds them the session is waiting.
9. When an app’s budget reaches zero, the timer records overtime and continues:  
   *“Reddit — 0:48 overtime”*
10. User taps **Switch** in the notification to mark the current app done and prepare the next app’s budget.
11. User taps **End** to finish the session. The service saves the session to Room and returns to fastfeed.

## Config model

```kotlin
data class FeedConfig(
    val id: String,
    val name: String,
    val timeRanges: List<TimeRange>,
    val apps: List<FeedApp>
)

data class TimeRange(
    val startHour: Int,
    val startMinute: Int,
    val endHour: Int,
    val endMinute: Int
)

data class FeedApp(
    val packageName: String,
    val label: String,
    val budgetSeconds: Int,
    val order: Int
)
```

### Defaults

- A built-in “Default” config with a balanced mix (e.g., 10 minutes each for X, Reddit, Instagram, Deepstash).
- Optional time-of-day configs: “Morning” (6:00–10:00), “Work” (10:00–18:00), “Evening” (18:00–23:00).
- At session start, the config whose `TimeRange` contains the current time is selected. If none match, the Default config is used.

### User overrides

- Reorder apps.
- Change per-app budgets.
- Add or remove apps from the device’s installed apps.
- Create, edit, or delete custom configs.

## Permissions

| Permission | Purpose |
|------------|---------|
| `PACKAGE_USAGE_STATS` | Detect which app is currently in the foreground. |
| `FOREGROUND_SERVICE` | Run `FeedSessionService` while a session is active. |
| `POST_NOTIFICATIONS` | Show the persistent session notification on Android 13+. |
| Ignore battery optimizations | Reduce the chance of the service being killed by the OS. |

## Edge cases & error handling

| Case | Behavior |
|------|----------|
| Permission denied | Show `PermissionsScreen` with rationale and a link to system settings. |
| Configured app is uninstalled | Skip the app during session setup and show a one-time warning. |
| No apps in config | Disable the Start button and prompt the user to add apps. |
| Service killed by OS | Save current session state in Room/DataStore and offer to resume on relaunch. |
| Overtime on every app | Show a reflective summary after the session ends. |
| Device reboot during session | Session ends; next launch shows an incomplete-session notice. |

## Testing strategy

- **Unit tests**: config selection by time of day, timer pause/resume logic, budget overflow to overtime.
- **UI tests**: config screen interactions, starting and ending a session.
- **Integration tests**: simulate foreground package changes and verify the correct timer is active.
- **Manual tests**: real-device behavior across different OEMs for UsageStats polling accuracy and background restrictions.

## File structure

```
app/src/main/java/com/example/fastfeed/
├── MainActivity.kt
├── data/
│   ├── local/
│   │   ├── AppConfigRepository.kt
│   │   ├── SessionRepository.kt
│   │   ├── FastFeedDatabase.kt
│   │   └── DataStoreModule.kt
│   └── model/
│       ├── FeedConfig.kt
│       ├── FeedApp.kt
│       ├── TimeRange.kt
│       └── CompletedSession.kt
├── di/
│   └── AppModule.kt
├── service/
│   ├── FeedSessionService.kt
│   ├── AppUsageTracker.kt
│   ├── NotificationHelper.kt
│   └── AppLauncher.kt
├── ui/
│   ├── home/
│   ├── config/
│   ├── stats/
│   └── permissions/
└── viewmodel/
    ├── HomeViewModel.kt
    ├── ConfigViewModel.kt
    └── StatsViewModel.kt
```

## Success criteria

- A user can install fastfeed, grant permissions, and start a session in under two minutes.
- The timer pauses and resumes correctly as the user moves between feed apps and non-feed apps.
- Overtime is clearly visible in the notification and in the post-session summary.
- The app feels calm and intentional, not punitive.
