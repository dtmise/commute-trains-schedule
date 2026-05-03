package com.commuter.datasource

import com.commuter.model.Loc

class LocationLocalDataSource {

    private val cachedStations = mutableMapOf<String, Loc>()

    suspend fun getAll(): List<Loc> = cachedStations.values.toList()

    suspend fun search(query: String): List<Loc> {
        val needle = query.trim().lowercase()
        return cachedStations.values.filter { it.name.lowercase().contains(needle) }
    }

    suspend fun save(stations: List<Loc>) {
        stations.forEach { cachedStations[it.id] = it }
    }
}
