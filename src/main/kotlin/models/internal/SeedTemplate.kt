package com.dnyzhnyk.models.internal

import com.dnyzhnyk.models.maintenance.AdditionalField
import kotlinx.serialization.Serializable

/**
 * Internal model representing a default maintenance template loaded from JSON
 */
@Serializable
data class SeedTemplate(
    val title: String,
    val description: String,
    val categoryName: String,
    val isCompleted: Boolean = false,
    val repeatIntervalDistance: Int? = null,
    val repeatIntervalTime: Int? = null,
    val customFields: List<AdditionalField> = emptyList(),
    val compatibleTransports: List<Int> = emptyList(),
    val compatibleFuels: List<Int> = emptyList(),
    val compatibleTransmissions: List<Int> = emptyList()
)