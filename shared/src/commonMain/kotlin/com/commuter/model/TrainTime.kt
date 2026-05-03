package com.commuter.model

data class TrainTime(
    val year: Int,
    val month: Int,
    val day: Int,
    val hour: Int,
    val minute: Int
) : Comparable<TrainTime> {

    override fun compareTo(other: TrainTime): Int {
        return totalMinutes().compareTo(other.totalMinutes())
    }

    private fun totalMinutes(): Long {
        return ((year * 12L + month) * 31 + day) * 1440 + hour * 60 + minute
    }
}
