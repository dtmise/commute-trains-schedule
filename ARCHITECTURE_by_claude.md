# Commuter Schedule — Architecture Plan

## Context

Android app for browsing commuter train schedules. Users bookmark routes and see the nearest
departures at a glance on the Main screen. Tapping a route opens the Schedule screen — a
scrollable list of all departures for the day, auto-centred on the nearest one.

Stack: Kotlin · Kotlin Multiplatform · Jetpack Compose · strict MVI.

---

## Layer Diagram

> User's proposed flow: `composing node → View → Model → … → Service → Repository`
>
> **Corrections:**
> 1. In Jetpack Compose a composable function **is** the View — "composing node" and "View" are
>    the same layer, not two.
> 2. `Service → Repository` is **reversed**. The Repository is the domain-level abstraction; it
>    *calls* the lower-level DataSource / API Service. Correct order:
>    `Repository → DataSource → Service`.

```
┌────────────────────────────────────────────────────┐
│  UI Layer          (androidMain)                   │
│  Composable = View                                 │
│  · renders State                                   │
│  · emits Intent                                    │
│  · reacts to Effect via LaunchedEffect             │
└──────────────────────┬─────────────────────────────┘
                       │ depends on
┌──────────────────────▼─────────────────────────────┐
│  Presentation Layer  (commonMain)                  │
│  ViewModel  — processIntent → reduce State         │
│  State      — immutable data class  (the Model)    │
│  Intent     — sealed interface  (user actions)     │
│  Effect     — sealed interface  (one-shot events)  │
└──────────────────────┬─────────────────────────────┘
                       │ depends on
┌──────────────────────▼─────────────────────────────┐
│  Domain Layer        (commonMain)                  │
│  UseCase            — single-responsibility ops    │
│  Repository         — interfaces (contracts only)  │
│  Domain Model       — pure Kotlin data classes     │
└──────────────────────┬─────────────────────────────┘
                       │ implemented by (via DI)
┌──────────────────────▼─────────────────────────────┐
│  Data Layer          (commonMain)                  │
│  RepositoryImpl     — orchestrates sources         │
│  DataSource         — remote / local abstraction   │
│  DTO + Mapper       — network ↔ domain conversion  │
└──────────────────────┬─────────────────────────────┘
                       │ calls
┌──────────────────────▼─────────────────────────────┐
│  Service Layer       (commonMain / androidMain)    │
│  TrainScheduleApiService  — Ktor HTTP client       │
│  BookmarkLocalDataSource  — SQLDelight / DataStore │
└────────────────────────────────────────────────────┘
```

---

## State-Flow Diagram

```
  ┌──────────────────────────────────────────────────────────┐
  │  Composable (View)                                       │
  │                                                          │
  │  val state by viewModel.state.collectAsState()           │
  │  LaunchedEffect { viewModel.effect.collect { … } }       │
  └──────┬──────────────────────▲──────────────────▲─────────┘
         │ Intent                │ State             │ Effect
         ▼                      │                   │
  ┌──────────────────────────────────────────────────────────┐
  │  ViewModel                                               │
  │                                                          │
  │  fun processIntent(intent: Intent) {                     │
  │      val result = useCase(intent.payload)                │
  │      _state.update { reduce(it, result) }                │
  │      _effect.emit(sideEffect)                            │
  │  }                                                       │
  │                                                          │
  │  _state  : MutableStateFlow<State>    (hot, replayed)    │
  │  _effect : MutableSharedFlow<Effect>  (hot, no replay)   │
  └──────┬───────────────────────────────────────────────────┘
         │ suspend fun / Flow
         ▼
  ┌──────────────────────────────────────────────────────────┐
  │  UseCase → Repository → DataSource → Service             │
  │  (returns domain models via suspend / Flow)              │
  └──────────────────────────────────────────────────────────┘
```

---

## Event (Intent) Flow — Main Screen

```
User types in "From" field
  → MainIntent.SearchFromStation(query)
      → SearchStationsUseCase(query)
          → StationRepository.searchStations(query)
              → TrainScheduleApiService.searchStations(query)
              → List<StationDto> → StationMapper → List<Station>
      → reduce: MainState(stationSearchResults = stations, isSearchingFromStation = true)
      → Composable recomposes → dropdown appears

User selects a result
  → MainIntent.ConfirmFromStation(station)
      → reduce: MainState(fromStation = station, stationSearchResults = emptyList())

User taps a bookmarked route card
  → MainIntent.OpenRouteSchedule(route)
      → MainEffect.NavigateToSchedule(route) emitted
      → LaunchedEffect in AppNavigation collects effect
      → navController.navigate(Screen.Schedule(route))

User taps bookmark icon
  → MainIntent.BookmarkCurrentRoute
      → BookmarkRouteUseCase(fromStation, toStation)
          → BookmarkLocalDataSource.saveBookmark(route)
      → reduce: MainState(bookmarkedRoutes = updatedList)
```

## Event (Intent) Flow — Schedule Screen

```
Screen enters composition
  → ScheduleIntent.LoadSchedule(route)
      → reduce: ScheduleState(isLoading = true)
      → FetchRouteScheduleUseCase(route)
          → ScheduleRepository.fetchDepartures(from, to, date)
              → TrainScheduleApiService.getDepartures(...)
              → List<TrainDepartureDto> → TrainDepartureMapper → List<TrainDeparture>
      → split on currentTime:
            pastDepartures     = departures before now   (shown above centre, dimmed)
            upcomingDepartures = departures from now     (shown below centre)
            nearestIndex       = pastDepartures.size
      → reduce: ScheduleState(isLoading = false, past = […], upcoming = […], nearestIndex = N)
      → ScheduleEffect.ScrollToNearestDeparture(nearestIndex) emitted
      → LaunchedEffect: lazyListState.scrollToItem(nearestIndex, centreOffset)

User pulls to refresh
  → ScheduleIntent.Refresh  →  same flow as LoadSchedule

User taps Back
  → ScheduleIntent.NavigateBack
      → ScheduleEffect.NavigateBack emitted
      → navController.popBackStack()
```

---

## File List

```
commuter-schedule/
├── gradle/
│   └── libs.versions.toml
├── build.gradle.kts
├── settings.gradle.kts
├── gradle.properties
└── composeApp/
    ├── build.gradle.kts
    └── src/
        │
        ├── commonMain/kotlin/com/commuterschedule/
        │   │
        │   ├── core/
        │   │   └── MviViewModel.kt                      ← abstract base: state + effect + processIntent
        │   │
        │   ├── domain/
        │   │   ├── model/
        │   │   │   ├── Station.kt                       ← data class (id, name, code)
        │   │   │   ├── Route.kt                         ← data class (from, to)
        │   │   │   └── TrainDeparture.kt                ← data class (boardingTime, arrivalTime)
        │   │   ├── repository/
        │   │   │   ├── StationRepository.kt             ← interface
        │   │   │   └── ScheduleRepository.kt            ← interface
        │   │   └── usecase/
        │   │       ├── SearchStationsUseCase.kt
        │   │       ├── FetchBookmarkedRoutesUseCase.kt
        │   │       ├── BookmarkRouteUseCase.kt
        │   │       ├── RemoveBookmarkUseCase.kt
        │   │       ├── FetchNearestDeparturesUseCase.kt
        │   │       └── FetchRouteScheduleUseCase.kt
        │   │
        │   ├── data/
        │   │   ├── dto/
        │   │   │   ├── StationDto.kt
        │   │   │   └── TrainDepartureDto.kt
        │   │   ├── mapper/
        │   │   │   ├── StationMapper.kt
        │   │   │   └── TrainDepartureMapper.kt
        │   │   ├── source/
        │   │   │   ├── remote/
        │   │   │   │   └── TrainScheduleApiService.kt   ← Ktor HttpClient
        │   │   │   └── local/
        │   │   │       └── BookmarkLocalDataSource.kt   ← SQLDelight / DataStore
        │   │   └── repository/
        │   │       ├── StationRepositoryImpl.kt
        │   │       └── ScheduleRepositoryImpl.kt
        │   │
        │   └── presentation/
        │       ├── main/
        │       │   ├── MainState.kt
        │       │   ├── MainIntent.kt
        │       │   ├── MainEffect.kt
        │       │   └── MainViewModel.kt
        │       └── schedule/
        │           ├── ScheduleState.kt
        │           ├── ScheduleIntent.kt
        │           ├── ScheduleEffect.kt
        │           └── ScheduleViewModel.kt
        │
        ├── androidMain/kotlin/com/commuterschedule/
        │   ├── MainActivity.kt
        │   ├── di/
        │   │   └── AppModule.kt                         ← Koin / Hilt bindings
        │   └── ui/
        │       ├── navigation/
        │       │   ├── AppNavigation.kt                 ← NavHost + effect collectors
        │       │   └── Screen.kt                        ← sealed class of destinations
        │       ├── main/
        │       │   ├── MainScreen.kt                    ← top-level composable
        │       │   └── component/
        │       │       ├── StationSearchField.kt
        │       │       ├── BookmarkedRouteCard.kt
        │       │       └── NearestDepartureItem.kt
        │       └── schedule/
        │           ├── ScheduleScreen.kt                ← centred LazyColumn
        │           └── component/
        │               └── DepartureRow.kt              ← past (dimmed) / upcoming (highlighted)
        │
        └── commonTest/kotlin/com/commuterschedule/
            ├── MainViewModelTest.kt
            └── ScheduleViewModelTest.kt
```

---

## Key State Shapes

```kotlin
// MainState.kt
data class MainState(
    val isLoading: Boolean = false,
    val fromStation: Station? = null,
    val toStation: Station? = null,
    val isSearchingFromStation: Boolean = false,
    val stationSearchResults: List<Station> = emptyList(),
    val bookmarkedRoutes: List<Route> = emptyList(),
    val nearestDepartures: Map<Route, List<TrainDeparture>> = emptyMap(),
    val error: String? = null,
)

// ScheduleState.kt
data class ScheduleState(
    val isLoading: Boolean = true,
    val route: Route? = null,
    val pastDepartures: List<TrainDeparture> = emptyList(),
    val upcomingDepartures: List<TrainDeparture> = emptyList(),
    val nearestDepartureIndex: Int = 0,
    val error: String? = null,
)
```

---

## MVI Base Contract

```kotlin
// core/MviViewModel.kt
abstract class MviViewModel<State, Intent, Effect>(
    initialState: State,
) : ViewModel() {
    private val _state = MutableStateFlow(initialState)
    val state: StateFlow<State> = _state.asStateFlow()

    private val _effect = MutableSharedFlow<Effect>()
    val effect: Flow<Effect> = _effect.asSharedFlow()

    abstract fun processIntent(intent: Intent)

    protected fun updateState(transform: State.() -> State) = _state.update(transform)
    protected suspend fun emitEffect(effect: Effect) = _effect.emit(effect)
}
```

---

## Verification

1. `./gradlew :composeApp:assembleDebug` — clean build, no errors
2. Run on emulator: Main screen loads, station search dropdown appears, bookmarks persist across restarts
3. Tap route → Schedule screen centres on nearest departure, past trains visually dimmed
4. `./gradlew :composeApp:testDebugUnitTest` — ViewModel unit tests pass