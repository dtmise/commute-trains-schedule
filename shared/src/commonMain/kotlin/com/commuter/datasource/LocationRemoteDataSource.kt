package com.commuter.datasource

import com.commuter.model.Loc

class LocationRemoteDataSource {

    suspend fun fetchAll(): List<Loc> = sampleStations

    suspend fun search(query: String): List<Loc> {
        val needle = query.trim().lowercase()
        return sampleStations.filter { matchesQuery(it, needle) }
    }

    private fun matchesQuery(station: Loc, needle: String): Boolean {
        return station.name.lowercase().contains(needle)
            || station.code.lowercase().contains(needle)
    }

    private val sampleStations = listOf(
        Loc(id = "central", name = "Central Station", code = "CEN"),
        Loc(id = "west-end", name = "West End", code = "WST"),
        Loc(id = "north-gate", name = "North Gate", code = "NRG"),
        Loc(id = "east", name = "East", code = "EST"),
        Loc(id = "south-park", name = "South Park", code = "STP")
    )
}
