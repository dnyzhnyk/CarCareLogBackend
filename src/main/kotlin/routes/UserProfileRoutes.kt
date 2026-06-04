package com.dnyzhnyk.routes

import com.dnyzhnyk.models.user.FcmTokenRequest
import com.dnyzhnyk.models.user.PushPreferenceRequest
import com.dnyzhnyk.models.user.SyncUserRequest
import com.dnyzhnyk.models.user.UpdateAvatarRequest
import com.dnyzhnyk.models.user.UpdateUsernameRequest
import com.dnyzhnyk.repositories.UserRepository
import com.dnyzhnyk.services.S3Service
import io.ktor.http.HttpStatusCode
import io.ktor.server.auth.authenticate
import io.ktor.server.auth.jwt.JWTPrincipal
import io.ktor.server.auth.principal
import io.ktor.server.request.receive
import io.ktor.server.request.receiveNullable
import io.ktor.server.response.respond
import io.ktor.server.routing.*

fun Route.userProfileRoutes() {

    authenticate("auth0") {

        route("/profile") {

            post("/sync") {
                val principal = call.principal<JWTPrincipal>() ?: return@post call.respond(HttpStatusCode.Unauthorized)

                val request = kotlin.runCatching { call.receiveNullable<SyncUserRequest>() }.getOrNull()
                val languageCode = request?.language ?: "en"

                UserRepository.getOrCreateUser(principal, languageCode)
                call.respond(HttpStatusCode.OK)
            }

            get {
                val principal = call.principal<JWTPrincipal>() ?: return@get call.respond(HttpStatusCode.Unauthorized)
                val userId = UserRepository.getOrCreateUser(principal)
                val profile = UserRepository.getUserProfile(userId)
                if (profile != null) call.respond(profile) else call.respond(HttpStatusCode.NotFound)
            }

            put("/username") {
                val principal = call.principal<JWTPrincipal>() ?: return@put call.respond(HttpStatusCode.Unauthorized)
                val userId = UserRepository.getOrCreateUser(principal)
                val request = call.receive<UpdateUsernameRequest>()
                if (request.username.isBlank()) return@put call.respond(HttpStatusCode.BadRequest, "Username cannot be empty")
                UserRepository.updateUsername(userId, request.username.trim())
                call.respond(HttpStatusCode.OK)
            }

            put("/avatar") {
                val principal = call.principal<JWTPrincipal>() ?: return@put call.respond(HttpStatusCode.Unauthorized)
                val userId = UserRepository.getOrCreateUser(principal)
                val request = call.receive<UpdateAvatarRequest>()
                if (request.imageKey.isBlank()) {
                    return@put call.respond(HttpStatusCode.BadRequest, "Image key cannot be empty")
                }
                UserRepository.updateAvatarUrl(userId, request.imageKey.trim())
                call.respond(HttpStatusCode.OK)
            }

            get("/avatar-upload-url") {
                val principal = call.principal<JWTPrincipal>() ?: return@get call.respond(HttpStatusCode.Unauthorized)
                val userId = UserRepository.getOrCreateUser(principal)
                val objectKey = "users/$userId/avatars/avatar_${System.currentTimeMillis()}.jpg"
                val (uploadUrl, imageKey) = S3Service.generateCustomUploadUrl(objectKey)
                call.respond(mapOf("uploadUrl" to uploadUrl, "imageKey" to imageKey))
            }

            put("/push-preference") {
                val principal = call.principal<JWTPrincipal>() ?: return@put call.respond(HttpStatusCode.Unauthorized)
                val userId = UserRepository.getOrCreateUser(principal)
                val request = call.receive<PushPreferenceRequest>()
                UserRepository.updatePushPreference(userId, request.pushEnabled)
                call.respond(HttpStatusCode.OK)
            }

            post("/fcm-token") {
                val principal = call.principal<JWTPrincipal>() ?: return@post call.respond(HttpStatusCode.Unauthorized)
                val userId = UserRepository.getOrCreateUser(principal)
                val request = call.receive<FcmTokenRequest>()
                if (request.fcmToken.isBlank()) return@post call.respond(HttpStatusCode.BadRequest, "Token cannot be empty")
                UserRepository.saveFcmToken(userId, request.fcmToken)
                call.respond(HttpStatusCode.OK)
            }

        }

    }

}