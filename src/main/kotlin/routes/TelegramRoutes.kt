package com.dnyzhnyk.routes

import com.dnyzhnyk.config.AppConfig
import com.dnyzhnyk.models.auth.TokenResponse
import com.dnyzhnyk.services.TelegramAuthService
import io.ktor.http.*
import io.ktor.server.request.*
import io.ktor.server.response.*
import io.ktor.server.routing.*

fun Route.telegramAuthRoutes() {

    get("/auth/telegram/login") {
        val state = call.parameters["state"] ?: ""
        val redirectUri = call.parameters["redirect_uri"] ?: ""

        val sessionId = TelegramAuthService.createSession(state, redirectUri)

        val template = object {}.javaClass.getResource("/static/login.html")?.readText()
            ?: return@get call.respondText("Error: login.html not found", status = HttpStatusCode.InternalServerError)

        val html = template
            .replace("{{botName}}", AppConfig.Telegram.botName)
            .replace("{{authUrl}}", "${AppConfig.baseUrl}/auth/telegram/callback?sessionId=$sessionId")

        call.respondText(html, ContentType.Text.Html)
    }

    get("/auth/telegram/callback") {
        val sessionId = call.parameters["sessionId"] ?: return@get call.respond(HttpStatusCode.BadRequest)
        val sessionData = TelegramAuthService.getSession(sessionId) ?: return@get call.respond(HttpStatusCode.BadRequest)

        if (!TelegramAuthService.verifyTelegramHash(call.parameters)) {
            return@get call.respond(HttpStatusCode.Unauthorized)
        }

        val telegramId = call.parameters["id"] ?: ""
        val username = call.parameters["username"] ?: "user"

        val auth0Code = TelegramAuthService.generateAuth0Code(telegramId, username)

        call.respondRedirect("${sessionData.redirectUri}?code=$auth0Code&state=${sessionData.state}")
    }

    post("/auth/telegram/token") {
        val code = call.receiveParameters()["code"] ?: return@post call.respond(HttpStatusCode.BadRequest)
        val profile = TelegramAuthService.consumeCode(code) ?: return@post call.respond(HttpStatusCode.Unauthorized)

        call.respond(TokenResponse(accessToken = code, userProfile = profile))
    }

    get("/auth/telegram/userinfo") {
        val token = call.request.headers["Authorization"]?.removePrefix("Bearer ")?.trim() ?: ""
        val profile = TelegramAuthService.consumeToken(token) ?: return@get call.respond(HttpStatusCode.Unauthorized)

        call.respond(profile)
    }

}