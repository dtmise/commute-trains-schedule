package com.commuter.datasource

import com.commuter.model.BookmarkedRoute
import com.commuter.model.Record

class ScheduleLocalDataSource {

    private val cachedSchedules = mutableMapOf<String, List<Record>>()
    private val storedBookmarks = mutableMapOf<String, BookmarkedRoute>()

    suspend fun getSchedule(fromId: String, toId: String): List<Record> {
        return cachedSchedules[scheduleKey(fromId, toId)].orEmpty()
    }

    suspend fun saveSchedule(fromId: String, toId: String, records: List<Record>) {
        cachedSchedules[scheduleKey(fromId, toId)] = records
    }

    suspend fun getAllBookmarks(): List<BookmarkedRoute> = storedBookmarks.values.toList()

    suspend fun saveBookmark(route: BookmarkedRoute) {
        storedBookmarks[route.id] = route
    }

    suspend fun removeBookmark(routeId: String) {
        storedBookmarks.remove(routeId)
    }

    private fun scheduleKey(fromId: String, toId: String): String = "$fromId->$toId"
}
