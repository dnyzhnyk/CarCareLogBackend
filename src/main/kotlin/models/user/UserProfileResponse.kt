package com.dnyzhnyk.models.user

import kotlinx.serialization.Serializable

/**
 * Data structure for returning the user's profile information
 */
@Serializable
data class UserProfileResponse(
    val id: Int,
    val username: String?,
    val avatarUrl: String?
)