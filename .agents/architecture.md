# fastfeed — Architecture

## High-level diagram

```
┌─────────────────────────────────────────┐
│  Compose UI (MainActivity + screens)    │
│  Home | Config | Stats | Permissions    │
└──────────────┬──────────────────────────┘
               │
       ViewModels (Hilt)
               │
┌──────────────┴──────────────────────────┐
│  Repositories                           │
│  AppConfigRepository (DataStore)        │
│  SessionRepository (Room)               │
└──────────────┬──────────────────────────┘
               │
      Data Sources / Providers
               │
┌──────────────┴──────────────────────────┐
│  FeedSessionService (foreground)        │
│  ├── AppUsageTracker                    │
│  ├── AppLauncher                        │
│  └── NotificationHelper                 │
└─────────────────────────────────────────┘
```

## Layers

### UI layer
- Single Activity, Compose screens, Navigation Component.
- ViewModels expose `StateFlow<UiState>`.
- Screens collect state and trigger one-shot events via ViewModel functions.

### Domain layer
- Plain Kotlin data classes: `FeedConfig`, `FeedApp`, `TimeRange`, `SessionState`, `CompletedSession`.
- Business rules live in ViewModels and the service, not in the UI.

### Data layer
- `AppConfigRepository` persists configs as JSON in DataStore.
- `SessionRepository` persists completed sessions in Room.
- `InstalledAppsProvider` queries the device package manager.

### Service layer
- `FeedSessionService` is the only Android component that stays alive during a session.
- It polls `UsageStatsManager` once per second.
- It updates a persistent notification and writes session history on end.

## Data flow

1. User starts session → `HomeViewModel` → `FeedSessionService`.
2. Service launches no app; it waits for user to open one.
3. User opens a feed app → `AppUsageTracker` detects it → service increments that app’s timer.
4. User leaves app → timer pauses.
5. User taps notification **Switch** → service marks current app done, prepares next.
6. User taps **End** → service writes session to Room and stops.

## Key files

- `app/src/main/java/com/lawrathod/fastfeed/service/FeedSessionService.kt`
- `app/src/main/java/com/lawrathod/fastfeed/data/repository/AppConfigRepository.kt`
- `app/src/main/java/com/lawrathod/fastfeed/data/repository/SessionRepository.kt`
- `app/src/main/java/com/lawrathod/fastfeed/ui/home/HomeViewModel.kt`
- `app/src/main/java/com/lawrathod/fastfeed/di/AppModule.kt`
