package com.dnyzhnyk.models.auth

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

/**
 * Response structure for the custom Telegram-Auth0 token exchange
 * @param accessToken The JWT or exchange code
 * @param userProfile Basic user profile information retrieved from Telegram
 */
@Serializable
data class TokenResponse(
    @SerialName("access_token") val accessToken: String,
    @SerialName("user_profile") val userProfile: Map<String, String>
)