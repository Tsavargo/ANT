package com.example.pipeline.steps

import com.example.models.data.Color
import com.example.models.data.Route
import com.example.models.data.RouteType
import com.example.parser.Parser
import com.example.pipeline.Step
import com.example.repositories.Repositories

class LoadRoutes(private val path: String) : Step {
    override fun run(repositories: Repositories) {
        Parser().read(path) { record ->
            Route(
                routeId = record.getValue("route_id"),
                name = record.getValue("route_short_name"),
                type = RouteType.fromCode(record.getValue("route_type").toInt()),
                color = Color.fromHex(record.getValue("route_color")),
                textColor = Color.fromHex(record.getValue("route_text_color"))
            )
        }.forEach(repositories.routes::add)
    }
}
