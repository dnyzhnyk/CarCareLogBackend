package com.dnyzhnyk.models.internal

import kotlinx.serialization.Serializable

/**
 * Internal model representing a default category loaded from JSON
 */
@Serializable
data class SeedCategory(
    val name: String
)