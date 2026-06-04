package com.dnyzhnyk.models.maintenance

import com.dnyzhnyk.models.maintenance.AdditionalField
import kotlinx.serialization.Serializable

/**
 * Response structure representing a maintenance template
 */
@Serializable
data class TemplateResponse(
    val id: Int,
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