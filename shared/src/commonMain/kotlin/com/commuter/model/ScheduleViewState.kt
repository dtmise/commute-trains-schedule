package com.commuter.model

sealed class ScheduleViewState {

    object Loading : ScheduleViewState()

    data class Ready(
        val from: Loc,
        val to: Loc,
        val records: List<Record>,
        val nearestIndex: Int,
        val isBookmarked: Boolean
    ) : ScheduleViewState()

    data class Error(val message: String) : ScheduleViewState()
}
