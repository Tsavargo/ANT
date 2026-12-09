package com.example.models.api

import com.example.models.data.Route
import com.example.models.data.RouteType
import com.example.models.data.Stop
import kotlinx.serialization.Serializable

@Serializable
data class LineResponse(
    val name: String,
    val color: String,
    val textColor: String
)

@Serializable
data class LineGroupResponse(
    val type: String,
    val lines: List<LineResponse>
)

@Serializable
data class StopLinesResponse(
    val id: String,
    val latitude: Double,
    val longitude: Double,
    val groups: List<LineGroupResponse>
)

@Serializable
data class StopResponse(
    val name: String,
    val stops: List<StopLinesResponse>
)

fun Stop.toResponse(lines: Collection<Route>) = StopLinesResponse(
    id = stopId,
    latitude = latitude,
    longitude = longitude,
    groups = lines.sortedWith(lineOrder)
        .groupBy { it.type }
        .entries
        .sortedBy { typeOrder.indexOf(it.key) }
        .map { (type, routes) -> LineGroupResponse(type.label, routes.map { it.toResponse() }) }
)

fun Route.toResponse() = LineResponse(
    name = name,
    color = color.toString(),
    textColor = textColor.toString()
)

private val typeOrder = listOf(
    RouteType.METRO,
    RouteType.HEV,
    RouteType.RAIL,
    RouteType.TRAM,
    RouteType.TROLLEY,
    RouteType.BUS,
    RouteType.FERRY
)

private val RouteType.label: String
    get() = when (this) {
        RouteType.METRO -> "Metro"
        RouteType.HEV -> "HÉV"
        RouteType.RAIL -> "Rail"
        RouteType.TRAM -> "Tram"
        RouteType.TROLLEY -> "Trolleybus"
        RouteType.BUS -> "Bus"
        RouteType.FERRY -> "Ferry"
    }

private val lineOrder = compareBy<Route>(
    { it.name.takeWhile { char -> !char.isDigit() } },
    { it.name.dropWhile { char -> !char.isDigit() }.takeWhile(Char::isDigit).toIntOrNull() ?: 0 },
    { it.name }
)
