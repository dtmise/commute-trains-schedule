package com.commuter.model

data class Record(
    val departure: TrainTime,
    val arrival: TrainTime,
    val isPast: Boolean,
    val isNearest: Boolean
)
