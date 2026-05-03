package com.commuter.model

data class MainViewState(
    val locations: LocationsState,
    val bookmarkedRoutes: BookmarkedRoutes
)

sealed class LocationsState {

    data class LocationLoading(
        val fromQuery: String,
        val toQuery: String
    ) : LocationsState()

    data class LocationsReady(
        val from: Loc,
        val to: Loc,
        val stations: List<Loc>,
        val activePicker: ActivePicker,
        val suggestions: List<Loc>
    ) : LocationsState()
}

enum class ActivePicker { NONE, FROM, TO }

data class BookmarkedRoutes(
    val routes: List<BookmarkedRoute>,
    val isLoading: Boolean
)
