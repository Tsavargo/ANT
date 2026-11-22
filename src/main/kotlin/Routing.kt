package com.example

import io.ktor.http.ContentType
import io.ktor.server.application.*
import io.ktor.server.http.content.defaultResource
import io.ktor.server.http.content.staticResources
import io.ktor.server.response.*
import io.ktor.server.routing.*

fun Application.configureRouting() {
    routing {
        staticResources("/landing", "pages/landing")

        get("/") {
            call.respondText("<h1>Hello World!</h1>", contentType = ContentType.Text.Html)
        }
    }
}