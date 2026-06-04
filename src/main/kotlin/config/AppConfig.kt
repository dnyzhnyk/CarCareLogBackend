package com.dnyzhnyk.config

/**
 * Centralized application configuration
 * Retrieves values from environment variables
 */
object AppConfig {

    val port: Int = System.getenv("PORT")?.toIntOrNull() ?: 8080
    val baseUrl: String = System.getenv("BASE_URL") ?: "https://1b79-194-107-178-255.ngrok-free.app"

    object Db {
        val url: String = System.getenv("DB_URL") ?: "jdbc:postgresql://localhost:5432/carcarelog"
        val user: String = System.getenv("DB_USER") ?: "postgres"
        val password: String = System.getenv("DB_PASSWORD") ?: error("DB_PASSWORD is strictly required!")
    }

    object Auth0 {
        val domain: String = System.getenv("AUTH0_DOMAIN") ?: "https://dev-dnyzhnyk.eu.auth0.com/"
        val audience: String = System.getenv("AUTH0_AUDIENCE") ?: "https://dev-dnyzhnyk.eu.auth0.com/api/v2/"
    }

    object Telegram {
        val botToken: String = System.getenv("TELEGRAM_BOT_TOKEN") ?: error("TELEGRAM_BOT_TOKEN is strictly required!")
        val botName: String = System.getenv("TELEGRAM_BOT_NAME") ?: "CarCareLogBot"
    }

}