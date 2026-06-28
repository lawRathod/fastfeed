# fastfeed — Conventions

## Code style

- Kotlin only. No Java source files.
- Use `val` by default; `var` only when mutability is truly required.
- Prefer data classes for models.
- Use `Result` or nullable returns for recoverable failures; exceptions for programmer errors.
- Keep functions small and focused.

## Naming

- ViewModels: `<Screen>ViewModel`
- Screens: `<Screen>Screen`
- Repositories: `<Feature>Repository` / `<Feature>RepositoryImpl`
- Data sources: `<Feature>DataSource`
- Services: descriptive nouns (`FeedSessionService`, `NotificationHelper`)

## Dependency injection

- Use Hilt.
- Bind interfaces in `AppModule.kt`.
- Use `@ApplicationContext` for Context injection.
- Avoid passing `Context` into ViewModels.

## Async

- Use Kotlin Coroutines and Flow.
- ViewModels expose `StateFlow` to screens.
- Repositories expose `Flow` for observable data.
- One-shot operations are `suspend` functions.

## Android specifics

- Minimum SDK 26, target SDK 35.
- Request dangerous permissions at runtime (`POST_NOTIFICATIONS`).
- Direct users to system settings for special permissions (`PACKAGE_USAGE_STATS`, battery optimization).
- Foreground service must call `startForeground()` immediately in `onStartCommand()`.

## Compose

- Use Material3.
- Keep screens in `ui.<feature>` packages.
- State hoisting: ViewModel owns state, screen renders it.
- Avoid business logic in composables.

## Testing

- Unit tests for pure logic (`TimeOfDayResolver`, config selection).
- Instrumentation tests for UsageStats/launcher integration where possible.
- Manual smoke tests on a real device are required before claiming a feature works.
