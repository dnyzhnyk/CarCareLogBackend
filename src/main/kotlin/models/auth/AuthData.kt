package com.dnyzhnyk.models.auth

/**
 * Internal state holder for the Telegram OAuth flow
 * @param state Security state parameter
 * @param redirectUri The URI to redirect to after successful authentication
 */
data class AuthData(
    val state: String,
    val redirectUri: String
)