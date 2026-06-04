package com.dnyzhnyk.models.maintenance

import kotlinx.serialization.Serializable

/**
 * Response structure for a maintenance entry
 */
@Serializable
data class MaintenanceResponse(
    val id: Int,
    val vehicleId: Int,
    val categoryId: Int?,
    val title: String,
    val description: String?,
    val totalPrice: Double,
    val isCompleted: Boolean,
    val date: String?,
    val mileage: Int?,
    val targetDate: String?,
    val targetMileage: Int?,
    val repeatIntervalDistance: Int?,
    val repeatIntervalTime: Int?,
    val customFields: List<AdditionalField>,
    val images: List<TaskImageResponse> = emptyList()
)