package com.example.services

import com.example.models.routing.Connection
import com.example.repositories.Repositories

fun Repositories.buildConnections(): List<Connection> =
    trips.all()
        .flatMap { trip ->
            stopTimes.forTrip(trip.tripId).zipWithNext { from, to ->
                Connection(
                    fromStop = stops[from.stopId],
                    toStop = stops[to.stopId],
                    departure = from.departure,
                    arrival = to.arrival,
                    trip = trip
                )
            }
        }
        .sortedBy { it.departure }
