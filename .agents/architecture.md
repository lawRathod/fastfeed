# fastfeed — Architecture

## High-level diagram

```
┌──────────────────────────────────────────┐
│  Compose UI (MainActivity + screens)     │
│  Home | Config | Stats | Permissions     │
└──────────────┬───────────────────────────┘
               │
       ViewModels (Hilt)
               │
┌──────────────┴───────────────────────────┐
│  Repositories                            │
│  AppConfigRepository (DataStore)         │
│  SessionRepository (Room)                │
│  SessionStateDataSource (DataStore)      │
└──────────────┬───────────────────────────┘
               │
      Data Sources / Providers
               │
┌──────────────┴───────────────────────────┐
│  FeedSessionService (foreground)         │
│  ├── AppUsageTracker                     │
│  ├── AppLauncher                         │
│  └── NotificationHelper                  │
└──────────────────────────────────────────┘
```

## Layers

### UI layer
- Single Activity, Compose screens, Navigation Component.
- ViewModels expose `StateFlow<UiState>`.
- Screens collect state and trigger one-shot events via ViewModel functions.
- `HomeScreen` also shows a "Resume session" button when an unfinished session is detected on startup.

### Domain layer
- Plain Kotlin data classes: `FeedConfig`, `FeedApp`, `TimeRange`, `SessionState`, `CompletedSession`.
- Business rules live in ViewModels, the service, and pure utility classes (`ConfigEditHelper`, `TimeOfDayResolver`).

### Data layer
- `AppConfigRepository` persists configs as JSON in DataStore.
- `SessionRepository` persists completed sessions in Room.
- `SessionStateDataSource` persists the active session state to DataStore every 10 seconds for OS-kill resilience.
- `InstalledAppsProvider` queries the device package manager.
- All JSON decode paths are wrapped in `try/catch` with safe fallbacks.

### Service layer
- `FeedSessionService` is the only Android component that stays alive during a session.
- It polls `UsageStatsManager` once per second.
- It uses `AtomicReference<SessionState>` for thread-safe state between the polling coroutine and UI-thread action handlers.
- It persists session state every 10 seconds and clears it on normal session end.
- On app cold start, `HomeViewModel` checks for an unfinished session and offers resume.

## Data flow

1. User starts session → `HomeViewModel` → `FeedSessionService`.
2. Service launches no app; it waits for user to open one.
3. User opens a feed app → `AppUsageTracker` detects it → service increments that app's timer.
4. User leaves app → timer pauses (but foreground detection continues).
5. User taps notification **Switch** → service marks current app done, prepares next.
6. User taps **End** → service saves session to Room, clears persisted state, and stops.
7. **OS kills service** → next launch detects unfinished session in DataStore, offers resume.
8. **Duplicate START** → ignored if a session is already active.

## Key files

- `app/src/main/java/com/lawrathod/fastfeed/service/FeedSessionService.kt`
- `app/src/main/java/com/lawrathod/fastfeed/data/local/SessionStateDataSource.kt`
- `app/src/main/java/com/lawrathod/fastfeed/data/repository/AppConfigRepository.kt`
- `app/src/main/java/com/lawrathod/fastfeed/data/repository/SessionRepository.kt`
- `app/src/main/java/com/lawrathod/fastfeed/ui/home/HomeViewModel.kt`
- `app/src/main/java/com/lawrathod/fastfeed/ui/config/ConfigScreen.kt`
- `app/src/main/java/com/lawrathod/fastfeed/util/ConfigEditHelper.kt`
- `app/src/main/java/com/lawrathod/fastfeed/di/AppModule.kt`
