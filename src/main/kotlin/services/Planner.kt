package com.example.services

import com.example.models.data.Stop
import com.example.models.routing.Connection
import com.example.models.routing.Leg
import com.example.models.routing.Network

fun Network.plan(sourceStop: Stop, destinationStop: Stop, startTime: Int, minTransferTime: Int = 60): List<Leg>? {
    val earliestArrival = hashMapOf(sourceStop.stopId to startTime)
    val incomingConnection = hashMapOf<String, Connection>()
    val tripBoarding = hashMapOf<String, Connection>()

    fun arrivalAt(stopId: String) = earliestArrival[stopId] ?: Int.MAX_VALUE

    for (connection in connections) {
        if (connection.departure < startTime) continue
        if (connection.departure >= arrivalAt(destinationStop.stopId)) break

        val tripId = connection.trip.tripId
        val fromStopId = connection.fromStop.stopId
        val toStopId = connection.toStop.stopId

        val reachedAt = earliestArrival[fromStopId]
        val buffer = if (fromStopId == sourceStop.stopId) 0 else minTransferTime
        val canBoard = tripId in tripBoarding || (reachedAt != null && reachedAt + buffer <= connection.departure)
        if (!canBoard) continue

        tripBoarding.getOrPut(tripId) { connection }

        if (connection.arrival < arrivalAt(toStopId)) {
            earliestArrival[toStopId] = connection.arrival
            incomingConnection[toStopId] = connection
        }
    }

    if (destinationStop.stopId !in incomingConnection) return null

    val legs = mutableListOf<Leg>()
    var stopId = destinationStop.stopId
    while (stopId != sourceStop.stopId) {
        val lastConnection = incomingConnection[stopId] ?: return null
        val boarding = tripBoarding.getValue(lastConnection.trip.tripId)
        legs.add(
            Leg(
                trip = lastConnection.trip,
                fromStop = boarding.fromStop,
                toStop = lastConnection.toStop,
                departureTime = boarding.departure,
                arrivalTime = lastConnection.arrival
            )
        )
        stopId = boarding.fromStop.stopId
    }
    return legs.reversed()
}
