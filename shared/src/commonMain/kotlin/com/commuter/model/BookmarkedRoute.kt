package com.commuter.model

data class BookmarkedRoute(
    val id: String,
    val from: Loc,
    val to: Loc,
    val nextTrains: List<TrainTime>
)
