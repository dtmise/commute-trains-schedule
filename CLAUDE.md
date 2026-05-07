# CLAUDE.md

This file provides guidance to Claude Code (claude.ai/code) when working with code in this repository.

## Project Overview

Android app (Kotlin Multiplatform / Jetpack Compose) showing commuter train schedules. Two screens: a main screen with location pickers and bookmarked routes, and a schedule screen centered on the nearest upcoming train.

The repository is currently an **architectural skeleton** — no Gradle build files are present. The authoritative architecture reference is `VISION_by_deepseek.md`.

## Architecture: Strict MVI, Five Layers

Data flows in one direction only. Each layer calls only the layer immediately below it.

```
UI (Compose, stateless) → emit Intent
ViewModel               → processes Intent, updates StateFlow<State>
Service                 → business logic, orchestrates repositories
Repository              → single source of truth, cache-first
DataSource              → Remote (network/mock) or Local (persistence)
```

**Dependency injection** is manual via `AppContainer` in `composeApp/App.kt` — no Hilt/Koin. All objects are constructed there and passed down.

**Navigation** is state-based (not NavController). `AppNavigation` in `composeApp` switches between screens by holding a Compose state variable.

**Navigation events** from ViewModels use a `Channel<NavigationEvent>` so one-shot events are not replayed on recomposition.

## Module Split

- `shared/` — all business logic: `model/`, `intent/`, `viewmodel/`, `service/`, `repository/`, `datasource/`
- `composeApp/` — UI only: `screen/`, `component/`, `navigation/`, `theme/`

`shared` has zero UI dependencies. `composeApp` depends on `shared` but not vice versa.

## Key Patterns

- **Intents are sealed classes** in `shared/intent/`. Add a new user action by adding a subclass there, then handling it in the corresponding ViewModel's `processIntent` `when` block.
- **State is sealed or data classes** in `shared/model/`. States like `LocationsState` use sealed subclasses (`LocationsReady`, `Loading`, `Error`) to make impossible states unrepresentable.
- **Compose functions are stateless** — they receive state and an `onIntent` lambda; they never own state or call ViewModels directly.
- `TrainTime` is a value object implementing `Comparable` — used for sorting and finding the nearest upcoming train.
- `ScheduleService` sets `isPast` and `isNearest` flags on `Record` objects; the UI reads these flags to style rows without any additional logic.
