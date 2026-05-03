package com.commuter.viewmodel

import com.commuter.intent.MainIntent
import com.commuter.model.ActivePicker
import com.commuter.model.BookmarkedRoutes
import com.commuter.model.Loc
import com.commuter.model.LocationsState
import com.commuter.model.MainViewState
import com.commuter.service.BookmarkService
import com.commuter.service.LocationService
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.launch

class MainViewModel(
    private val locationService: LocationService,
    private val bookmarkService: BookmarkService
) {

    private val viewModelScope = CoroutineScope(SupervisorJob() + Dispatchers.Main)

    private val _state = MutableStateFlow(initialState())
    val state: StateFlow<MainViewState> = _state.asStateFlow()

    private val _navigation = Channel<MainNavigationEvent>(Channel.BUFFERED)
    val navigation: Flow<MainNavigationEvent> = _navigation.receiveAsFlow()

    fun processIntent(intent: MainIntent) {
        when (intent) {
            is MainIntent.SelectFromIntent -> openPicker(ActivePicker.FROM)
            is MainIntent.SelectToIntent -> openPicker(ActivePicker.TO)
            is MainIntent.SearchLocationIntent -> searchLocations(intent.query)
            is MainIntent.SelectLocationIntent -> selectLocation(intent.location)
            is MainIntent.SwapLocationsIntent -> swapLocations()
            is MainIntent.LoadBookmarksIntent -> loadBookmarkedRoutes()
            is MainIntent.OpenRouteIntent -> emitOpenRoute(intent.routeId)
        }
    }

    private fun openPicker(picker: ActivePicker) {
        updateLocations { it.copy(activePicker = picker) }
    }

    private fun searchLocations(query: String) {
        viewModelScope.launch { applySuggestions(locationService.search(query)) }
    }

    private fun selectLocation(location: Loc) {
        updateLocations { current -> placeLocationInActiveSlot(current, location) }
    }

    private fun placeLocationInActiveSlot(
        current: LocationsState.LocationsReady,
        location: Loc
    ): LocationsState.LocationsReady {
        return when (current.activePicker) {
            ActivePicker.FROM -> current.copy(from = location, activePicker = ActivePicker.NONE)
            ActivePicker.TO -> current.copy(to = location, activePicker = ActivePicker.NONE)
            ActivePicker.NONE -> current
        }
    }

    private fun swapLocations() {
        updateLocations { it.copy(from = it.to, to = it.from) }
    }

    private fun loadBookmarkedRoutes() {
        markBookmarksLoading()
        viewModelScope.launch {
            val routes = bookmarkService.loadBookmarkedRoutes()
            _state.value = _state.value.copy(bookmarkedRoutes = BookmarkedRoutes(routes, false))
        }
    }

    private fun emitOpenRoute(routeId: String) {
        val readyRoutes = _state.value.bookmarkedRoutes.routes
        val route = readyRoutes.first { it.id == routeId }
        viewModelScope.launch { _navigation.send(MainNavigationEvent.OpenSchedule(route.from, route.to)) }
    }

    private fun applySuggestions(results: List<Loc>) {
        updateLocations { it.copy(suggestions = results) }
    }

    private fun markBookmarksLoading() {
        _state.value = _state.value.copy(
            bookmarkedRoutes = _state.value.bookmarkedRoutes.copy(isLoading = true)
        )
    }

    private fun updateLocations(transform: (LocationsState.LocationsReady) -> LocationsState.LocationsReady) {
        val current = _state.value.locations as LocationsState.LocationsReady
        _state.value = _state.value.copy(locations = transform(current))
    }

    private fun initialState(): MainViewState {
        return MainViewState(
            locations = LocationsState.LocationsReady(
                from = emptyLocation(),
                to = emptyLocation(),
                stations = emptyList(),
                activePicker = ActivePicker.NONE,
                suggestions = emptyList()
            ),
            bookmarkedRoutes = BookmarkedRoutes(routes = emptyList(), isLoading = false)
        )
    }

    private fun emptyLocation(): Loc = Loc(id = "", name = "", code = "")
}

sealed class MainNavigationEvent {
    data class OpenSchedule(val from: Loc, val to: Loc) : MainNavigationEvent()
}
