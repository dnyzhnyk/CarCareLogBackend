package com.dnyzhnyk.models.user

import kotlinx.serialization.Serializable

/**
 * Request body for updating push notification preferences
 */
@Serializable
data class PushPreferenceRequest(val pushEnabled: Boolean)