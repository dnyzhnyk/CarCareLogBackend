package com.dnyzhnyk.routes

import com.dnyzhnyk.models.maintenance.TemplateRequest
import com.dnyzhnyk.repositories.TemplateRepository
import com.dnyzhnyk.repositories.UserRepository
import io.ktor.http.HttpStatusCode
import io.ktor.server.auth.authenticate
import io.ktor.server.auth.jwt.JWTPrincipal
import io.ktor.server.auth.principal
import io.ktor.server.request.receive
import io.ktor.server.response.respond
import io.ktor.server.routing.*

fun Route.templateRoutes() {

    authenticate("auth0") {

        route("/templates") {

            get {
                val userId = UserRepository.getOrCreateUser(call.principal<JWTPrincipal>()!!)
                val templates = TemplateRepository.getUserTemplates(userId)
                call.respond(templates)
            }

            post {
                val userId = UserRepository.getOrCreateUser(call.principal<JWTPrincipal>()!!)
                val req = call.receive<TemplateRequest>()
                TemplateRepository.createTemplate(userId, req)
                call.respond(HttpStatusCode.Created)
            }

            put("/{id}") {
                val id = call.parameters["id"]?.toIntOrNull()
                    ?: return@put call.respond(HttpStatusCode.BadRequest, "Invalid ID")
                val userId = UserRepository.getOrCreateUser(call.principal<JWTPrincipal>()!!)
                val req = call.receive<TemplateRequest>()
                val success = TemplateRepository.updateTemplate(id, userId, req)
                if (success) call.respond(HttpStatusCode.OK) else call.respond(HttpStatusCode.NotFound)
            }

            delete("/{id}") {
                val id = call.parameters["id"]?.toIntOrNull()
                    ?: return@delete call.respond(HttpStatusCode.BadRequest, "Invalid ID")
                val userId = UserRepository.getOrCreateUser(call.principal<JWTPrincipal>()!!)
                val success = TemplateRepository.deleteTemplate(id, userId)
                if (success) call.respond(HttpStatusCode.OK) else call.respond(HttpStatusCode.NotFound)
            }

        }

    }

}