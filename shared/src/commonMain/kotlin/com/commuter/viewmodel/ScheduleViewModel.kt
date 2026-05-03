package com.commuter.viewmodel

import com.commuter.intent.ScheduleIntent
import com.commuter.model.Loc
import com.commuter.model.Record
import com.commuter.model.ScheduleViewState
import com.commuter.model.TrainTime
import com.commuter.service.BookmarkService
import com.commuter.service.ScheduleService
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class ScheduleViewModel(
    private val scheduleService: ScheduleService,
    private val bookmarkService: BookmarkService,
    private val currentTimeProvider: () -> TrainTime
) {

    private val viewModelScope = CoroutineScope(SupervisorJob() + Dispatchers.Main)

    private val _state = MutableStateFlow<ScheduleViewState>(ScheduleViewState.Loading)
    val state: StateFlow<ScheduleViewState> = _state.asStateFlow()

    private var lastFrom: Loc? = null
    private var lastTo: Loc? = null

    fun processIntent(intent: ScheduleIntent) {
        when (intent) {
            is ScheduleIntent.LoadScheduleIntent -> loadSchedule(intent.from, intent.to)
            is ScheduleIntent.RefreshScheduleIntent -> refreshSchedule()
            is ScheduleIntent.RetryIntent -> refreshSchedule()
            is ScheduleIntent.ToggleBookmarkIntent -> toggleBookmark()
        }
    }

    private fun loadSchedule(from: Loc, to: Loc) {
        lastFrom = from
        lastTo = to
        _state.value = ScheduleViewState.Loading
        viewModelScope.launch { fetchAndPublish(from, to) }
    }

    private fun refreshSchedule() {
        viewModelScope.launch { fetchAndPublish(lastFrom!!, lastTo!!) }
    }

    private suspend fun fetchAndPublish(from: Loc, to: Loc) {
        val records = scheduleService.getSchedule(from, to, currentTimeProvider())
        val nearestIndex = findNearestIndex(records)
        val isBookmarked = bookmarkService.isBookmarked(from, to)
        _state.value = readyState(from, to, records, nearestIndex, isBookmarked)
    }

    private fun readyState(
        from: Loc,
        to: Loc,
        records: List<Record>,
        nearestIndex: Int,
        isBookmarked: Boolean
    ): ScheduleViewState.Ready {
        val markedRecords = records.mapIndexed { index, record ->
            record.copy(isNearest = index == nearestIndex)
        }
        return ScheduleViewState.Ready(from, to, markedRecords, nearestIndex, isBookmarked)
    }

    private fun findNearestIndex(records: List<Record>): Int {
        val firstUpcoming = records.indexOfFirst { !it.isPast }
        return if (firstUpcoming == -1) records.lastIndex else firstUpcoming
    }

    private fun toggleBookmark() {
        viewModelScope.launch {
            val newState = bookmarkService.toggleBookmark(lastFrom!!, lastTo!!)
            updateBookmarkFlag(newState)
        }
    }

    private fun updateBookmarkFlag(isBookmarked: Boolean) {
        val ready = _state.value as ScheduleViewState.Ready
        _state.value = ready.copy(isBookmarked = isBookmarked)
    }
}
