package com.dnyzhnyk.routes

import com.dnyzhnyk.models.vehicle.UpdateOdometerRequest
import com.dnyzhnyk.models.vehicle.VehicleRequest
import com.dnyzhnyk.repositories.UserRepository
import com.dnyzhnyk.repositories.VehicleRepository
import com.dnyzhnyk.services.S3Service
import io.ktor.http.HttpStatusCode
import io.ktor.server.auth.authenticate
import io.ktor.server.auth.jwt.JWTPrincipal
import io.ktor.server.auth.principal
import io.ktor.server.request.receive
import io.ktor.server.response.respond
import io.ktor.server.routing.*

fun Route.vehicleRoutes() {

    authenticate("auth0") {

        route("/vehicles") {

            get {
                val userId = UserRepository.getOrCreateUser(call.principal<JWTPrincipal>()!!)
                val userVehicles = VehicleRepository.getUserVehicles(userId)
                call.respond(userVehicles)
            }

            post {
                val userId = UserRepository.getOrCreateUser(call.principal<JWTPrincipal>()!!)
                val data = call.receive<VehicleRequest>()
                VehicleRepository.createVehicle(userId, data)
                call.respond(HttpStatusCode.Created)
            }

            put("/{id}") {
                val id = call.parameters["id"]?.toIntOrNull()
                    ?: return@put call.respond(HttpStatusCode.BadRequest, "Invalid ID")
                val userId = UserRepository.getOrCreateUser(call.principal<JWTPrincipal>()!!)
                val data = call.receive<VehicleRequest>()
                val success = VehicleRepository.updateVehicle(id, userId, data)
                if (success) call.respond(HttpStatusCode.OK) else call.respond(HttpStatusCode.NotFound)
            }

            patch("/{id}/odometer") {
                val id = call.parameters["id"]?.toIntOrNull()
                    ?: return@patch call.respond(HttpStatusCode.BadRequest, "Invalid ID")
                val update = call.receive<UpdateOdometerRequest>()
                val success = VehicleRepository.updateOdometer(id, update)
                if (success) call.respond(HttpStatusCode.OK) else call.respond(HttpStatusCode.NotFound)
            }

            delete("/{id}") {
                val id = call.parameters["id"]?.toIntOrNull()
                    ?: return@delete call.respond(HttpStatusCode.BadRequest, "Invalid ID")
                val success = VehicleRepository.deleteVehicle(id)
                if (success) call.respond(HttpStatusCode.OK) else call.respond(HttpStatusCode.NotFound)
            }

            get("/image-upload-url") {
                val userId = UserRepository.getOrCreateUser(call.principal<JWTPrincipal>()!!)
                val (uploadUrl, imageKey) = S3Service.generateUploadUrl(userId)
                call.respond(mapOf("uploadUrl" to uploadUrl, "imageKey" to imageKey))
            }

        }

    }

}