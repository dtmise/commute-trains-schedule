package com.commuter.intent

import com.commuter.model.Loc

sealed class MainIntent : Intent {

    object SelectFromIntent : MainIntent()

    object SelectToIntent : MainIntent()

    data class SearchLocationIntent(val query: String) : MainIntent()

    data class SelectLocationIntent(val location: Loc) : MainIntent()

    object SwapLocationsIntent : MainIntent()

    object LoadBookmarksIntent : MainIntent()

    data class OpenRouteIntent(val routeId: String) : MainIntent()
}
