package com.dnyzhnyk.models.maintenance

import kotlinx.serialization.Serializable

@Serializable
data class TaskImageResponse(
    val key: String,
    val url: String
)