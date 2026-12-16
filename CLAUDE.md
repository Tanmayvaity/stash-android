# Stash (Android)

Stash is a link saver app. This repo is the Android client.

## Stack
- Kotlin, Jetpack Compose (Material 3 Expressive), Dagger Hilt, Room, DataStore, Navigation 3
- Clean Architecture + MVVM
- Versions live in `gradle/libs.versions.toml`. AGP 9.0.0, Gradle 9.3.0 and Kotlin 2.3.0 match the
  memories-android project so both build on the same machine; do not upgrade them, or move to
  compileSdk 37, without asking. Libraries stay on the newest versions that support compileSdk 36.

## Package structure (by feature)
Code is grouped by feature first, then by layer:

```
io.github.tanmayvaity.stash
├── core/            shared code, split by layer like a feature
│   ├── domain/      shared models (model/) and coroutine qualifiers (coroutines/); pure Kotlin
│   ├── data/        Room database (database/: DAOs, entities, DI) and app-wide DI modules (di/)
│   └── presentation/ design system (designsystem/) and platform helpers (platform/)
└── feature/<name>/
    ├── domain/      models, repository interfaces, use cases (pure Kotlin, no Android imports)
    ├── data/        repository implementations, DAOs/DataStore mapping, DI modules
    └── presentation/ Compose screens, ViewModels, UI state
```

Rules:
- `domain` never depends on `data` or `presentation`.
- ViewModels talk to use cases, not to repositories or DAOs directly.
- Screens get state from the ViewModel as an immutable `UiState` and send events back as lambdas.
- Dependency injection is split: no single app-wide Hilt module. Each feature binds its own
  dependencies in `feature/<name>/data/di`, and shared infrastructure lives in `core/data/di` and `core/data/database/di`.

## UI
The UI must match the Android row of the design mockup (Material 3 Expressive, monochrome base,
pastel category colours, Roboto Flex). Reuse the components in `core/presentation/designsystem`.

## Testing
There is no physical device. Every change must keep these green:

```
./gradlew assembleDebug testDebugUnitTest
```

Write JVM unit tests for use cases and ViewModels; use Robolectric for Compose screen tests.

## Commits
Use [Conventional Commits](https://www.conventionalcommits.org/en/v1.0.0/):

```
<type>(<optional scope>): <short summary in imperative mood>
```

- Types: `feat`, `fix`, `refactor`, `test`, `docs`, `build`, `ci`, `chore`, `style`, `perf`.
- Scope is the feature or core module, e.g. `feat(links): group links by date`.
- Summary in lower case, no trailing period, at most 72 characters.
- One logical change per commit; the build and tests must pass at every commit.
- Do not add `Co-authored-by` trailers and do not mention AI assistants in commit messages.
