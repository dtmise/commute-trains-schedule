package com.commuter.service

import com.commuter.model.Loc
import com.commuter.repository.LocationRepository

class LocationService(private val locationRepository: LocationRepository) {

    suspend fun search(query: String): List<Loc> = locationRepository.search(query)

    suspend fun getAllStations(): List<Loc> = locationRepository.getAll()
}
