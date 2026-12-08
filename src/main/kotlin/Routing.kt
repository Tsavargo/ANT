package com.example

import com.example.models.api.ErrorResponse
import com.example.models.api.JourneyResponse
import com.example.models.api.StopResponse
import com.example.models.api.toResponse
import com.example.models.routing.Network
import com.example.pipeline.Pipeline
import com.example.pipeline.steps.LoadRoutes
import com.example.pipeline.steps.LoadStopTimes
import com.example.pipeline.steps.LoadStops
import com.example.pipeline.steps.LoadTrips
import com.example.services.ConnectionBuilder
import com.example.services.Planner
import com.example.services.StopLines
import com.example.util.TimeConverter
import io.ktor.http.HttpStatusCode
import io.ktor.server.application.*
import io.ktor.server.http.content.staticResources
import io.ktor.server.response.*
import io.ktor.server.routing.*
import java.time.LocalTime

fun Application.configureRouting() {
    val repositories = Pipeline()
        .step(LoadStops("data/simplified/stops.txt"))
        .step(LoadRoutes("data/routes.txt"))
        .step(LoadTrips("data/trips.txt"))
        .step(LoadStopTimes("data/simplified/stop_times.txt"))
        .run()
    val network = Network(ConnectionBuilder.build(repositories))
    val planner = Planner(network)
    val stopLines = StopLines(repositories)
    log.info(
        "Loaded stops=${repositories.stops.all().size} routes=${repositories.routes.all().size} " +
            "trips=${repositories.trips.all().size} connections=${network.connections.size}"
    )

    routing {
        // pages/style.css at /style.css, pages/<page>/index.html at /<page>
        staticResources("/", "pages")

        get("/") {
            call.respondRedirect("/landing/")
        }

        get("/api/journey") {
            val params = call.request.queryParameters
            val fromName = params["from"]?.takeIf { it.isNotBlank() }
            val toName = params["to"]?.takeIf { it.isNotBlank() }
            if (fromName == null || toName == null) {
                return@get call.respond(HttpStatusCode.BadRequest, ErrorResponse("Both 'from' and 'to' are required"))
            }

            val timeText = params["time"]?.takeIf { it.isNotBlank() }
            val startTime = try {
                timeText?.let(TimeConverter::textToTime) ?: LocalTime.now().toSecondOfDay()
            } catch (exception: IllegalArgumentException) {
                return@get call.respond(HttpStatusCode.BadRequest, ErrorResponse("Invalid time: $timeText"))
            }

            val fromStop = repositories.stops.findOrNull(fromName)
                ?: return@get call.respond(HttpStatusCode.NotFound, ErrorResponse("Unknown stop: $fromName"))
            val toStop = repositories.stops.findOrNull(toName)
                ?: return@get call.respond(HttpStatusCode.NotFound, ErrorResponse("Unknown stop: $toName"))

            val legs = planner.plan(sourceStop = fromStop, destinationStop = toStop, startTime = startTime)
                ?: return@get call.respond(
                    HttpStatusCode.NotFound,
                    ErrorResponse("${toStop.stopName} is not reachable from ${fromStop.stopName} after ${TimeConverter.timeToClock(startTime)}")
                )

            call.respond(JourneyResponse(fromStop.stopName, toStop.stopName, legs.map { it.toResponse() }))
        }

        get("/api/stop") {
            val stopName = call.request.queryParameters["name"]?.takeIf { it.isNotBlank() }
                ?: return@get call.respond(HttpStatusCode.BadRequest, ErrorResponse("A stop name is required"))

            val stops = repositories.stops.all().filter { it.stopName.equals(stopName.trim(), ignoreCase = true) }
            if (stops.isEmpty()) {
                return@get call.respond(HttpStatusCode.NotFound, ErrorResponse("Unknown stop: $stopName"))
            }

            call.respond(StopResponse(stops.first().stopName, stops.map { it.toResponse(stopLines.at(it.stopId)) }))
        }
    }
}