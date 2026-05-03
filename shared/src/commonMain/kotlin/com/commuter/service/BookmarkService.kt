package com.commuter.service

import com.commuter.model.BookmarkedRoute
import com.commuter.model.Loc
import com.commuter.model.TrainTime
import com.commuter.repository.BookmarkRepository
import com.commuter.repository.ScheduleRepository

class BookmarkService(
    private val bookmarkRepository: BookmarkRepository,
    private val scheduleRepository: ScheduleRepository
) {

    suspend fun loadBookmarkedRoutes(): List<BookmarkedRoute> {
        val savedRoutes = bookmarkRepository.getAll()
        val nextTrains = scheduleRepository.getNextTrains(savedRoutes.map { it.id })
        return mergeWithNextTrains(savedRoutes, nextTrains)
    }

    suspend fun toggleBookmark(from: Loc, to: Loc): Boolean {
        val existing = bookmarkRepository.findByEndpoints(from, to)
        return if (existing == null) addBookmark(from, to) else removeBookmark(existing.id)
    }

    suspend fun isBookmarked(from: Loc, to: Loc): Boolean {
        return bookmarkRepository.findByEndpoints(from, to) != null
    }

    private suspend fun addBookmark(from: Loc, to: Loc): Boolean {
        bookmarkRepository.add(from, to)
        return true
    }

    private suspend fun removeBookmark(routeId: String): Boolean {
        bookmarkRepository.remove(routeId)
        return false
    }

    private fun mergeWithNextTrains(
        routes: List<BookmarkedRoute>,
        trainsByRouteId: Map<String, List<TrainTime>>
    ): List<BookmarkedRoute> {
        return routes.map { it.copy(nextTrains = trainsByRouteId.getValue(it.id)) }
    }
}
