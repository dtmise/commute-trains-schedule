package com.commuter.repository

import com.commuter.datasource.ScheduleLocalDataSource
import com.commuter.model.BookmarkedRoute
import com.commuter.model.Loc

class BookmarkRepository(private val local: ScheduleLocalDataSource) {

    suspend fun getAll(): List<BookmarkedRoute> = local.getAllBookmarks()

    suspend fun add(from: Loc, to: Loc): BookmarkedRoute {
        val route = newRouteFor(from, to)
        local.saveBookmark(route)
        return route
    }

    suspend fun remove(routeId: String) = local.removeBookmark(routeId)

    suspend fun findByEndpoints(from: Loc, to: Loc): BookmarkedRoute? {
        return local.getAllBookmarks().firstOrNull { it.from.id == from.id && it.to.id == to.id }
    }

    private fun newRouteFor(from: Loc, to: Loc): BookmarkedRoute {
        return BookmarkedRoute(
            id = "${from.id}->${to.id}",
            from = from,
            to = to,
            nextTrains = emptyList()
        )
    }
}
