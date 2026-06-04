package com.dnyzhnyk

import com.dnyzhnyk.config.AppConfig
import com.dnyzhnyk.config.FirebaseConfig
import com.dnyzhnyk.config.NotificationScheduler
import com.dnyzhnyk.config.SeedDataConfig
import com.dnyzhnyk.plugins.configureRouting
import com.dnyzhnyk.plugins.configureSecurity
import com.dnyzhnyk.plugins.configureSerialization
import io.ktor.server.application.*
import io.ktor.server.engine.*
import io.ktor.server.netty.*
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import org.slf4j.LoggerFactory

/**
 * Global coroutine scope for background tasks that should outlive individual requests
 */
val GlobalBackgroundScope = CoroutineScope(Dispatchers.IO + SupervisorJob())

fun main() {

    embeddedServer(
        factory = Netty,
        port = AppConfig.port,
        host = "0.0.0.0",
        module = Application::module
    ).start(wait = true)

}

/**
 * Main application module where all plugins and external services are initialized
 */
fun Application.module() {

    val log = LoggerFactory.getLogger("ApplicationMain")
    log.info("Starting application initialization")

    try {
        configureSerialization()
        configureSecurity()
        configureRouting()

        FirebaseConfig.init()
        NotificationScheduler.start(GlobalBackgroundScope)

        SeedDataConfig.init()

        log.info("Application initialized successfully")
    } catch (e: Exception) {
        log.error("Failed to initialize application: ${e.message}", e)
    }

}