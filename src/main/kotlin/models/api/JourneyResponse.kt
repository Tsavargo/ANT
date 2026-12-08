package com.example.models.api

import com.example.models.routing.Leg
import com.example.util.TimeConverter
import kotlinx.serialization.Serializable

@Serializable
data class LegResponse(
    val route: String,
    val color: String,
    val textColor: String,
    val from: String,
    val to: String,
    val departure: String,
    val arrival: String
)

@Serializable
data class JourneyResponse(
    val from: String,
    val to: String,
    val legs: List<LegResponse>
)

@Serializable
data class ErrorResponse(val error: String)

fun Leg.toResponse() = LegResponse(
    route = trip.route.name,
    color = trip.route.color.toString(),
    textColor = trip.route.textColor.toString(),
    from = fromStop.stopName,
    to = toStop.stopName,
    departure = TimeConverter.timeToClock(departureTime),
    arrival = TimeConverter.timeToClock(arrivalTime)
)
