package com.dnyzhnyk.plugins

import com.auth0.jwk.JwkProviderBuilder
import com.dnyzhnyk.config.AppConfig
import io.ktor.server.application.*
import io.ktor.server.auth.*
import io.ktor.server.auth.jwt.*
import java.net.URL
import java.util.concurrent.TimeUnit

/**
 * Configures JWT Authentication for Auth0
 */
fun Application.configureSecurity() {

    val jwkProvider = JwkProviderBuilder(URL("${AppConfig.Auth0.domain}.well-known/jwks.json"))
        .cached(10, 24, TimeUnit.HOURS)
        .rateLimited(10, 1, TimeUnit.MINUTES)
        .build()

    install(Authentication) {
        jwt("auth0") {
            verifier(jwkProvider, AppConfig.Auth0.domain) {
                acceptLeeway(3)
            }
            validate { credential ->
                if (credential.payload.audience.contains(AppConfig.Auth0.audience)) {
                    JWTPrincipal(credential.payload)
                } else null
            }
        }
    }

}