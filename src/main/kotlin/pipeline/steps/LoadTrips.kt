package com.example.pipeline.steps

import com.example.models.data.Trip
import com.example.parser.Parser
import com.example.pipeline.Step
import com.example.repositories.Repositories

/** Needs [LoadRoutes] to run first. */
class LoadTrips(private val path: String) : Step {
    override fun run(repositories: Repositories) {
        Parser().read(path) { record ->
            Trip(
                tripId = record.getValue("trip_id"),
                route = repositories.routes[record.getValue("route_id")]
            )
        }.forEach(repositories.trips::add)
    }
}
