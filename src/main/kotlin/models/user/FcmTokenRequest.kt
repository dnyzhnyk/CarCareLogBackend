package com.dnyzhnyk.models.user

import kotlinx.serialization.Serializable

/**
 * Request body for updating the user's Firebase Cloud Messaging token
 */
@Serializable
data class FcmTokenRequest(val fcmToken: String)