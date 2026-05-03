package com.commuter.repository

import com.commuter.datasource.ScheduleLocalDataSource
import com.commuter.datasource.ScheduleRemoteDataSource
import com.commuter.model.Record
import com.commuter.model.TrainTime

class ScheduleRepository(
    private val remote: ScheduleRemoteDataSource,
    private val local: ScheduleLocalDataSource
) {

    suspend fun getSchedule(fromId: String, toId: String): List<Record> {
        val records = remote.fetchSchedule(fromId, toId)
        local.saveSchedule(fromId, toId, records)
        return records
    }

    suspend fun getNextTrains(routeIds: List<String>): Map<String, List<TrainTime>> {
        return routeIds.associateWith { remote.fetchNextTrains(it) }
    }
}
