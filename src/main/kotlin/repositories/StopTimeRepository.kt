package com.example.repositories

import com.example.models.data.StopTime

/** Stores the stop times grouped by trip, so all stops of a trip can be looked up by its trip id. */
class StopTimeRepository {
    private val tripStopTimes = mutableMapOf<String, MutableList<StopTime>>()

    fun add(stopTime: StopTime) =
        tripStopTimes.getOrPut(stopTime.tripId) { mutableListOf() }.add(stopTime)

    /** The stop times of one trip, in the order the vehicle visits them. */
    fun forTrip(tripId: String): List<StopTime> =
        tripStopTimes[tripId]?.sortedBy { it.sequence }.orEmpty()
}
