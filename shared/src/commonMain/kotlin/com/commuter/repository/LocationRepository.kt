package com.commuter.repository

import com.commuter.datasource.LocationLocalDataSource
import com.commuter.datasource.LocationRemoteDataSource
import com.commuter.model.Loc

class LocationRepository(
    private val remote: LocationRemoteDataSource,
    private val local: LocationLocalDataSource
) {

    suspend fun search(query: String): List<Loc> {
        val cached = local.search(query)
        return if (cached.isNotEmpty()) cached else fetchAndCache(query)
    }

    suspend fun getAll(): List<Loc> {
        val cached = local.getAll()
        return if (cached.isNotEmpty()) cached else refreshAll()
    }

    private suspend fun fetchAndCache(query: String): List<Loc> {
        val results = remote.search(query)
        local.save(results)
        return results
    }

    private suspend fun refreshAll(): List<Loc> {
        val all = remote.fetchAll()
        local.save(all)
        return all
    }
}
