package com.dnyzhnyk.models.user

import kotlinx.serialization.Serializable

@Serializable
data class SyncUserRequest(
    val language: String
)