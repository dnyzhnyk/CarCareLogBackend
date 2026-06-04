package com.dnyzhnyk.models.vehicle

import kotlinx.serialization.Serializable

/**
 * Data structure for returning vehicle information to the client
 */
@Serializable
data class VehicleResponse(
    val id: Int,
    val transportTypeId: Int,
    val transmissionTypeId: Int,
    val fuelTypeId: Int,
    val name: String?,
    val make: String,
    val model: String,
    val yearProduced: Int,
    val odometer: Int,
    val vin: String?,
    val imageUrl: String?,
    val createdAt: String
)