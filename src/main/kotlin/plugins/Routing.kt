package com.dnyzhnyk.plugins

import com.dnyzhnyk.routes.*
import io.ktor.server.application.*
import io.ktor.server.response.*
import io.ktor.server.routing.*

/**
 * Configures the routing tree for the application
 */
fun Application.configureRouting() {

    routing {
        get("/health") {
            call.respondText("OK")
        }

        vehicleRoutes()
        maintenanceRoutes()
        templateRoutes()
        userProfileRoutes()
        telegramAuthRoutes()
    }

}