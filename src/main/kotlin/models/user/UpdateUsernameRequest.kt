package com.dnyzhnyk.models.user

import kotlinx.serialization.Serializable

/**
 * Request body for updating the user's username
 */
@Serializable
data class UpdateUsernameRequest(val username: String)