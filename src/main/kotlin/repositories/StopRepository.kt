package com.example.repositories

import com.example.models.data.Stop

class StopRepository {
    private val stops = mutableMapOf<String, Stop>()

    fun add(stop: Stop) {
        stops[stop.stopId] = stop
    }

    operator fun get(stopId: String): Stop = stops[stopId] ?: error("Unknown Stop: $stopId")

    fun findOrNull(stopName: String): Stop? =
        stops.values.find { it.stopName.equals(stopName.trim(), ignoreCase = true) }

    fun all(): Collection<Stop> = stops.values
}
