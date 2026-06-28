# fastfeed — Development Guide

## Getting started

1. Open the project root in Android Studio or your preferred editor.
2. Sync Gradle.
3. Run `./gradlew :app:assembleDebug`.
4. Install the APK on a device or emulator.
5. Grant usage stats permission when prompted.

## Common commands

```bash
# Build debug APK
./gradlew :app:assembleDebug

# Run unit tests
./gradlew :app:testDebugUnitTest

# Install on connected device
./gradlew :app:installDebug

# Clean build
./gradlew clean
```

## How to run a session manually

1. Launch the app.
2. Complete the permission setup.
3. On the Home screen, review the active config.
4. Tap **Start session**.
5. Open one of the configured feed apps.
6. Watch the notification countdown.
7. Leave the app to pause, open another feed app to hand off, or tap **Switch** / **End**.

## Testing checklist for new features

- [ ] `./gradlew :app:assembleDebug` succeeds.
- [ ] `./gradlew :app:testDebugUnitTest` passes.
- [ ] New feature works on a real device or emulator.
- [ ] Permission denial paths are handled gracefully.
- [ ] Service lifecycle is correct (start, pause, resume, end).

## Where to add things

- New screen → `ui.<feature>/<Feature>Screen.kt` + `<Feature>ViewModel.kt`
- New data model → `data/model/`
- New repository → `data/repository/`
- New local data source → `data/local/`
- New DI binding → `di/AppModule.kt`
- New utility → `util/`

## Useful references

- [UsageStatsManager docs](https://developer.android.com/reference/android/app/usage/UsageStatsManager)
- [Foreground services](https://developer.android.com/develop/background-work/services/foreground-services)
- [DataStore](https://developer.android.com/topic/libraries/architecture/datastore)
- [Room](https://developer.android.com/training/data-storage/room)
