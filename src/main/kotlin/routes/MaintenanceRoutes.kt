package com.dnyzhnyk.routes

import com.dnyzhnyk.models.maintenance.CategoryResponse
import com.dnyzhnyk.models.maintenance.CreateCategoryRequest
import com.dnyzhnyk.models.maintenance.MaintenanceRequest
import com.dnyzhnyk.repositories.CategoryRepository
import com.dnyzhnyk.repositories.MaintenanceRepository
import com.dnyzhnyk.repositories.UserRepository
import com.dnyzhnyk.services.S3Service
import io.ktor.http.HttpStatusCode
import io.ktor.server.auth.authenticate
import io.ktor.server.auth.jwt.JWTPrincipal
import io.ktor.server.auth.principal
import io.ktor.server.request.receive
import io.ktor.server.response.respond
import io.ktor.server.routing.*

fun Route.maintenanceRoutes() {

    authenticate("auth0") {

        route("/maintenance") {

            get("/all") {
                val userId = UserRepository.getOrCreateUser(call.principal<JWTPrincipal>()!!)
                val entries = MaintenanceRepository.getAllEntries(userId)
                call.respond(entries)
            }

            get("/vehicle/{vehicleId}") {
                val vehicleId = call.parameters["vehicleId"]?.toIntOrNull()
                    ?: return@get call.respond(HttpStatusCode.BadRequest, "Invalid vehicle ID")
                val entries = MaintenanceRepository.getEntriesForVehicle(vehicleId)
                call.respond(entries)
            }

            post {
                val userId = UserRepository.getOrCreateUser(call.principal<JWTPrincipal>()!!)
                val req = call.receive<MaintenanceRequest>()
                MaintenanceRepository.createEntry(userId, req)
                call.respond(HttpStatusCode.Created)
            }

            put("/{id}") {
                val id = call.parameters["id"]?.toIntOrNull()
                    ?: return@put call.respond(HttpStatusCode.BadRequest, "Invalid ID")
                val userId = UserRepository.getOrCreateUser(call.principal<JWTPrincipal>()!!)
                val req = call.receive<MaintenanceRequest>()
                val success = MaintenanceRepository.updateEntry(id, userId, req)
                if (success) call.respond(HttpStatusCode.OK) else call.respond(HttpStatusCode.NotFound)
            }

            delete("/{id}") {
                val id = call.parameters["id"]?.toIntOrNull()
                    ?: return@delete call.respond(HttpStatusCode.BadRequest, "Invalid ID")
                val userId = UserRepository.getOrCreateUser(call.principal<JWTPrincipal>()!!)
                val success = MaintenanceRepository.deleteEntry(id, userId)
                if (success) call.respond(HttpStatusCode.OK) else call.respond(HttpStatusCode.NotFound)
            }

            route("/categories") {

                get {
                    val userId = UserRepository.getOrCreateUser(call.principal<JWTPrincipal>()!!)
                    val categories = CategoryRepository.getUserCategories(userId)
                    call.respond(categories)
                }

                post {
                    val userId = UserRepository.getOrCreateUser(call.principal<JWTPrincipal>()!!)
                    val req = call.receive<CreateCategoryRequest>()

                    val newId = CategoryRepository.createCategoryIfNotExists(userId, req.name)
                    if (newId != null) {
                        call.respond(HttpStatusCode.Created, CategoryResponse(id = newId, name = req.name))
                    } else {
                        call.respond(HttpStatusCode.Conflict, "Category already exists")
                    }
                }

                delete("/{id}") {
                    val id = call.parameters["id"]?.toIntOrNull()
                        ?: return@delete call.respond(HttpStatusCode.BadRequest, "Invalid ID")
                    val userId = UserRepository.getOrCreateUser(call.principal<JWTPrincipal>()!!)
                    val success = CategoryRepository.deleteCategory(id, userId)
                    if (success) call.respond(HttpStatusCode.OK) else call.respond(HttpStatusCode.NotFound)
                }

            }

            get("/upload-url") {
                val userId = UserRepository.getOrCreateUser(call.principal<JWTPrincipal>()!!)
                val (uploadUrl, objectKey) = S3Service.generateUploadUrl(userId)
                call.respond(mapOf("uploadUrl" to uploadUrl, "objectKey" to objectKey))
            }

        }

    }

}