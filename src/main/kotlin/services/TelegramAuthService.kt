package com.dnyzhnyk.services

import com.dnyzhnyk.config.AppConfig
import com.dnyzhnyk.models.auth.AuthData
import io.ktor.http.Parameters
import java.security.MessageDigest
import java.util.UUID
import java.util.concurrent.ConcurrentHashMap
import javax.crypto.Mac
import javax.crypto.spec.SecretKeySpec

/**
 * Handles internal state and validation for the Telegram-to-Auth0 login flow
 */
object TelegramAuthService {

    private val authSessions = ConcurrentHashMap<String, AuthData>()
    private val tempCodes = ConcurrentHashMap<String, Map<String, String>>()

    fun createSession(state: String, redirectUri: String): String {
        val sessionId = UUID.randomUUID().toString()
        authSessions[sessionId] = AuthData(state, redirectUri)
        return sessionId
    }

    fun getSession(sessionId: String): AuthData? {
        return authSessions[sessionId]
    }

    fun generateAuth0Code(telegramId: String, username: String): String {
        val auth0Code = UUID.randomUUID().toString()
        tempCodes[auth0Code] = mapOf(
            "user_id" to telegramId,
            "sub" to "telegram|$telegramId",
            "nickname" to username
        )
        return auth0Code
    }

    fun consumeCode(code: String): Map<String, String>? = tempCodes[code]

    fun consumeToken(token: String): Map<String, String>? = tempCodes.remove(token)

    /**
     * Validates the data received from the Telegram login widget
     */
    fun verifyTelegramHash(params: Parameters): Boolean {
        val hash = params["hash"] ?: return false
        val dataCheckString = params.entries()
            .filter { it.key != "hash" && it.key != "sessionId" }
            .map { "${it.key}=${it.value.first()}" }
            .sorted()
            .joinToString("\n")

        val secretKey = MessageDigest.getInstance("SHA-256").digest(AppConfig.Telegram.botToken.toByteArray())
        val mac = Mac.getInstance("HmacSHA256").apply { init(SecretKeySpec(secretKey, "HmacSHA256")) }
        val calculatedHash = mac.doFinal(dataCheckString.toByteArray()).joinToString("") { "%02x".format(it) }

        return calculatedHash == hash
    }

}