package com.commuter.datasource

import com.commuter.model.Record
import com.commuter.model.TrainTime

class ScheduleRemoteDataSource {

    suspend fun fetchSchedule(fromId: String, toId: String): List<Record> {
        return generatedRecordsFor(fromId, toId)
    }

    suspend fun fetchNextTrains(routeId: String): List<TrainTime> {
        return generatedDeparturesFor(routeId).take(3)
    }

    private fun generatedRecordsFor(fromId: String, toId: String): List<Record> {
        return generatedDeparturesFor("$fromId-$toId").map { departure ->
            Record(
                departure = departure,
                arrival = departure.copy(minute = (departure.minute + 17) % 60),
                isPast = false,
                isNearest = false
            )
        }
    }

    private fun generatedDeparturesFor(seedKey: String): List<TrainTime> {
        val baseHour = 8 + (seedKey.hashCode() % 4 + 4) % 4
        return (0 until 12).map { index ->
            TrainTime(
                year = 2026,
                month = 5,
                day = 3,
                hour = baseHour + index / 6,
                minute = (index * 10) % 60
            )
        }
    }
}
