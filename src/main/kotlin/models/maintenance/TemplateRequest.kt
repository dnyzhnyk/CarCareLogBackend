package com.dnyzhnyk.models.maintenance

import com.dnyzhnyk.models.maintenance.AdditionalField
import kotlinx.serialization.Serializable

/**
 * Request body for creating or updating a maintenance template
 */
@Serializable
data class TemplateRequest(
    val title: String,
    val description: String? = null,
    val categoryId: Int? = null,
    val repeatIntervalDistance: Int? = null,
    val repeatIntervalTime: Int? = null,
    val isCompleted: Boolean = false,
    val customFields: List<AdditionalField> = emptyList(),
    val compatibleTransports: List<Int> = emptyList(),
    val compatibleFuels: List<Int> = emptyList(),
    val compatibleTransmissions: List<Int> = emptyList()
)