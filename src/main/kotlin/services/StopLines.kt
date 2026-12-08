package com.example.services

import com.example.models.data.Route
import com.example.repositories.Repositories

class StopLines(repositories: Repositories) {
    private val linesByStop: Map<String, Set<Route>> = buildMap<String, MutableSet<Route>> {
        for (trip in repositories.trips.all()) {
            for (stopTime in repositories.stopTimes.forTrip(trip.tripId)) {
                getOrPut(stopTime.stopId) { mutableSetOf() }.add(trip.route)
            }
        }
    }

    fun at(stopId: String): Set<Route> = linesByStop[stopId].orEmpty()
}
