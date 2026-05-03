package com.commuter.service

import com.commuter.model.Loc
import com.commuter.model.Record
import com.commuter.model.TrainTime
import com.commuter.repository.ScheduleRepository

class ScheduleService(private val scheduleRepository: ScheduleRepository) {

    suspend fun getSchedule(from: Loc, to: Loc, currentTime: TrainTime): List<Record> {
        val rawRecords = scheduleRepository.getSchedule(from.id, to.id)
        return markPastRecords(rawRecords, currentTime)
    }

    suspend fun getNextTrains(routeIds: List<String>): Map<String, List<TrainTime>> {
        return scheduleRepository.getNextTrains(routeIds)
    }

    private fun markPastRecords(records: List<Record>, currentTime: TrainTime): List<Record> {
        return records.map { record -> record.copy(isPast = record.departure < currentTime) }
    }
}
