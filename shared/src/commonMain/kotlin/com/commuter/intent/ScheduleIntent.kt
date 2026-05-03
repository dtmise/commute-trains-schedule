package com.commuter.intent

import com.commuter.model.Loc

sealed class ScheduleIntent : Intent {

    data class LoadScheduleIntent(val from: Loc, val to: Loc) : ScheduleIntent()

    object RefreshScheduleIntent : ScheduleIntent()

    object RetryIntent : ScheduleIntent()

    object ToggleBookmarkIntent : ScheduleIntent()
}
