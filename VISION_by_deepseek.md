# Commuter Schedule — Vision

Android application for commute train schedules. Kotlin, Kotlin Multiplatform, Jetpack Compose.
Architecture: strict Model-View-Intent with clear layer separation.

---

## Screens

```
  ┌─────────────────────────────────────────────────────────────────┐
  │                        MAIN VIEW                                │
  │                                                                 │
  │   ┌─────────────────────────────────────────────────────────┐   │
  │   │  From:  [ Central Station ▾ ]                           │   │
  │   │  To:    [ West End ▾        ]    [ ⇅ swap ]             │   │
  │   └─────────────────────────────────────────────────────────┘   │
  │                                                                 │
  │   ┌─────────────────────────────────────────────────────────┐   │
  │   │  ⭐ BOOKMARKED ROUTES                                    │   │
  │   │                                                         │   │
  │   │  Central → West End          08:15  08:37  08:52        │   │
  │   │  Central → North Gate        08:20  08:45  09:10        │   │
  │   │  East → Central              08:30  08:55  09:05        │   │
  │   └─────────────────────────────────────────────────────────┘   │
  └─────────────────────────────────────────────────────────────────┘

  ┌─────────────────────────────────────────────────────────────────┐
  │                     ROUTE SCHEDULE VIEW                         │
  │                                                                 │
  │   Central Station ──────────────────────► West End              │
  │                                                                 │
  │        09:05 → 09:22    ◄── departed (scrolled up)              │
  │        09:15 → 09:32    ◄── departed                            │
  │      ┌──────────────────────────────────────┐                   │
  │      │  09:25 → 09:42   ◄── NEAREST (center) │  ← highlighted   │
  │      └──────────────────────────────────────┘                   │
  │        09:35 → 09:52    ◄── forecoming                           │
  │        09:45 → 10:02    ◄── forecoming (scrolled down)          │
  │        09:55 → 10:12    ◄── forecoming                           │
  │                                                                 │
  └─────────────────────────────────────────────────────────────────┘
```

---

## Layer Diagram

```
  ┌─────────────────────────────────────────────────────────────────┐
  │                         COMPOSE NODES                           │
  │  @Composable functions. Stateless. Render state, emit intents.  │
  │  MainScreen(), ScheduleScreen(), LocationPicker(), RouteCard()  │
  └──────────────────────────────┬──────────────────────────────────┘
                                 │ Intent
                                 ▼
  ┌─────────────────────────────────────────────────────────────────┐
  │                         VIEWMODEL (MVI)                         │
  │  Holds StateFlow<State>. Processes Intent → updates State.      │
  │  MainViewModel, ScheduleViewModel                               │
  └──────────────────────────────┬──────────────────────────────────┘
                                 │ suspend call
                                 ▼
  ┌─────────────────────────────────────────────────────────────────┐
  │                           SERVICE                              │
  │  Business logic. Use cases. Orchestrates data from Repositories.│
  │  ScheduleService, LocationService, BookmarkService               │
  └──────────────────────────────┬──────────────────────────────────┘
                                 │ suspend call
                                 ▼
  ┌─────────────────────────────────────────────────────────────────┐
  │                         REPOSITORY                              │
  │  Data access abstraction. Single source of truth.               │
  │  ScheduleRepository, LocationRepository, BookmarkRepository      │
  └──────┬──────────────────────────────────────────────────────────┘
         │
    ┌────┴────────────┐
    ▼                 ▼
  ┌──────────┐  ┌──────────┐
  │  Remote  │  │  Local   │
  │ DataSrc  │  │ DataSrc  │
  │ (API)    │  │ (SQLite) │
  └──────────┘  └──────────┘
```

**Direction rule:** each layer only knows the layer directly below it. Compose nodes never call Repository. ViewModel never touches DataSource.

---

## State-Flow Diagram

### MainViewModel State

```
                    ┌─────────────────────┐
                    │    MainViewState    │
                    └──────────┬──────────┘
                               │
            ┌──────────────────┼──────────────────┐
            │                  │                  │
            ▼                  ▼                  ▼
   ┌────────────────┐ ┌──────────────┐ ┌──────────────────┐
   │ LocationLoading│ │LocationsReady│ │ BookmarkedRoutes │
   │                │ │              │ │                  │
   │ from: String   │ │ from: Loc    │ │ routes: List<    │
   │ to: String     │ │ to: Loc      │ │   BookmarkedRoute│
   │                │ │ stations:    │ │ >                │
   │                │ │   List<Loc>  │ │ isLoading: Bool  │
   └────────────────┘ └──────┬───────┘ └──────────────────┘
                             │
              ┌──────────────┴──────────────┐
              ▼                             ▼
   ┌──────────────────┐           ┌──────────────────┐
   │ BookmarkedRoute  │           │      Loc         │
   │                  │           │                  │
   │ id: String       │           │ id: String       │
   │ from: Loc        │           │ name: String     │
   │ to: Loc          │           │ code: String     │
   │ nextTrains:      │           │                  │
   │   List<TrainTime>│           │                  │
   └──────────────────┘           └──────────────────┘
```

### ScheduleViewModel State

```
                    ┌───────────────────────┐
                    │   ScheduleViewState   │
                    └───────────┬───────────┘
                                │
          ┌─────────────────────┼─────────────────────┐
          │                     │                     │
          ▼                     ▼                     ▼
  ┌──────────────┐    ┌──────────────┐     ┌──────────────────┐
  │   Loading    │    │   Ready      │     │     Error        │
  │              │    │              │     │                  │
  │              │    │ from: Loc    │     │ message: String  │
  │              │    │ to: Loc      │     │                  │
  │              │    │ records:     │     │                  │
  │              │    │  List<Record>│     │                  │
  │              │    │ nearestIndex:│     │                  │
  │              │    │  Int         │     │                  │
  │              │    │ isBookmarked:│     │                  │
  │              │    │  Bool        │     │                  │
  │              │    │              │     │                  │
  └──────────────┘    └──────┬───────┘     └──────────────────┘
                             │
                    ┌────────┴────────┐
                    ▼                 ▼
          ┌──────────────────┐ ┌──────────────────┐
          │     Record       │ │   DepartureTime  │
          │                  │ │   (value object) │
          │ departure: Time  │ │                  │
          │ arrival: Time    │ │ year, month, day │
          │ isPast: Bool     │ │ hour, minute     │
          │ isNearest: Bool  │ │                  │
          └──────────────────┘ └──────────────────┘
```

### State transitions

```
  ┌──────────┐  SelectLocationIntent  ┌──────────────┐
  │  Idle    │ ─────────────────────► │   Loading    │
  └──────────┘                        └──────┬───────┘
       ▲                                     │
       │                          ┌──────────┴──────────┐
       │                          ▼                     ▼
       │                   ┌──────────┐          ┌──────────┐
       └───────────────────│  Ready   │          │  Error   │
            RetryIntent    └──────────┘          └──────────┘
```

---

## Event-Flow Diagram (Intent → State)

### Main screen: select location and load bookmarks

```
  USER                    NODE               VIEWMODEL              SERVICE            REPOSITORY
  ────                    ────               ────────              ───────            ──────────

  Taps "From" field
    │
    ▼
  LocationPicker ────── SelectFromIntent ─────►
  opens                              processIntent(intent)
                                           │
                                           ▼
                                     _state.value =
                                     state.copy(
                                       isDropdownOpen = true
                                     )
                                           │
  User types "Cent"                       │
    │                                      │
    ▼                                      ▼
  LocationPicker ────── SearchLocationIntent ──►
  shows filtered                        processIntent(intent)
  list                                        │
                                              ▼
                                        locationService
                                            .search("Cent") ────►
                                                                   │
                                                                   ▼
                                                              locationRepo
                                                                .search("Cent")
                                                                   │
                                              ◄─────────────────────┘
                                        List<Loc>
                                              │
                                              ▼
                                        _state.value =
                                        state.copy(
                                          suggestions = results
                                        )
  Taps "Central"
    │
    ▼
  LocationPicker ────── SelectLocationIntent("Central") ──►
  closes                              processIntent(intent)
                                           │
                                           ▼
                                     _state.value =
                                     state.copy(
                                       from = central,
                                       isDropdownOpen = false
                                     )

  Taps "To" field
    │
    ▼                               ... same flow for "to" ...

  Both selected
    │
    ▼
  MainScreen ────────── LoadBookmarksIntent ──────────►
  shows routes                       processIntent(intent)
                                           │
                                           ▼
                                     bookmarkService
                                       .loadBookmarkedRoutes() ──►
                                                                   │
                                                                   ▼
                                                              bookmarkRepo
                                                                .getAll()
                                                                   │
                                                                   ▼
                                                              scheduleRepo
                                                                .getNextTrains(
                                                                  routeIds
                                                                )
                                                                   │
                                              ◄─────────────────────┘
                                        List<BookmarkedRoute>
                                              │
                                              ▼
                                        _state.value =
                                        state.copy(
                                          routes = result,
                                          isLoading = false
                                        )

  Taps route card
    │
    ▼
  RouteCard ──── OpenRouteIntent(routeId) ──►
  navigates                          processIntent(intent)
                                           │
                                           ▼
                                     emit navigation event
                                     ScheduleView(from, to)
```

### Schedule screen: load and display with nearest centered

```
  USER                    NODE               VIEWMODEL              SERVICE            REPOSITORY
  ────                    ────               ────────              ───────            ──────────

  Screen opens
    │
    ▼
  ScheduleScreen ──── LoadScheduleIntent(from, to) ──►
  shows loading                   processIntent(intent)
                                        │
                                        ▼
                                  _state.value = Loading
                                        │
                                        ▼
                                  scheduleService
                                    .getSchedule(from, to) ──►
                                                                │
                                                                ▼
                                                           scheduleRepo
                                                             .getSchedule(
                                                               from.id, to.id
                                                             )
                                                                │
                                           ◄─────────────────────┘
                                     List<Record>
                                           │
                                           ▼
                                     val nearestIndex =
                                       findNearestIndex(records)
                                           │
                                           ▼
                                     _state.value = Ready(
                                       from = from,
                                       to = to,
                                       records = records,
                                       nearestIndex = nearestIndex,
                                       isBookmarked = ...
                                     )

  Compose renders list
    │
    ▼
  LazyColumn
    initialFirstVisibleItemIndex =
    state.nearestIndex - 1

  ┌──────────────┐
  │  departed    │ past records (index < nearest)
  │  records     │ dimmed style
  ├──────────────┤
  │ ════════════ │ NEAREST (center) — highlighted card
  ├──────────────┤
  │  forecoming  │ future records (index > nearest)
  │  records     │ standard style
  └──────────────┘

  User scrolls
    │
    ▼
  ScheduleScreen ──── RefreshScheduleIntent ──►
  pull-to-refresh               processIntent(intent)
                                     │
                                     ▼
                               ... same load flow ...
```

---

## File List

```
  shared/
  └── src/
      └── commonMain/
          └── kotlin/
              └── com/
                  └── commuter/
                      ├── model/
                      │   ├── Loc.kt
                      │   ├── Record.kt
                      │   ├── TrainTime.kt
                      │   ├── BookmarkedRoute.kt
                      │   ├── MainViewState.kt
                      │   └── ScheduleViewState.kt
                      │
                      ├── intent/
                      │   ├── Intent.kt
                      │   ├── MainIntent.kt
                      │   └── ScheduleIntent.kt
                      │
                      ├── viewmodel/
                      │   ├── MainViewModel.kt
                      │   └── ScheduleViewModel.kt
                      │
                      ├── service/
                      │   ├── LocationService.kt
                      │   ├── ScheduleService.kt
                      │   └── BookmarkService.kt
                      │
                      ├── repository/
                      │   ├── LocationRepository.kt
                      │   ├── ScheduleRepository.kt
                      │   └── BookmarkRepository.kt
                      │
                      └── datasource/
                          ├── LocationRemoteDataSource.kt
                          ├── LocationLocalDataSource.kt
                          ├── ScheduleRemoteDataSource.kt
                          └── ScheduleLocalDataSource.kt

  composeApp/
  └── src/
      └── commonMain/
          └── kotlin/
              └── com/
                  └── commuter/
                      ├── App.kt
                      ├── navigation/
                      │   └── Navigation.kt
                      ├── screen/
                      │   ├── MainScreen.kt
                      │   └── ScheduleScreen.kt
                      ├── component/
                      │   ├── LocationPicker.kt
                      │   ├── RouteCard.kt
                      │   ├── ScheduleRecord.kt
                      │   └── NearestRecord.kt
                      └── theme/
                          └── Theme.kt
```

```
  ┌─────────────────────────────────────────────────────────────────┐
  │                      PACKAGE STRUCTURE                          │
  │                                                                 │
  │  composeApp/              shared/                               │
  │  ┌──────────────────┐    ┌──────────────────────────────────┐   │
  │  │ App.kt           │    │ model/       data classes        │   │
  │  │ navigation/      │    │ intent/      sealed user actions │   │
  │  │ screen/          │    │ viewmodel/   state + processing  │   │
  │  │ component/       │    │ service/     business logic      │   │
  │  │ theme/           │    │ repository/  data abstraction    │   │
  │  │                  │    │ datasource/  API + local DB      │   │
  │  └──────────────────┘    └──────────────────────────────────┘   │
  │                                                                 │
  │  composeApp references shared.                                  │
  │  shared never references composeApp.                            │
  └─────────────────────────────────────────────────────────────────┘
```
