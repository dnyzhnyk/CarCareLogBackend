package com.dnyzhnyk.models.user

import kotlinx.serialization.Serializable

/**
 * Request body for saving the uploaded S3 image key to the user's profile
 */
@Serializable
data class UpdateAvatarRequest(val imageKey: String)