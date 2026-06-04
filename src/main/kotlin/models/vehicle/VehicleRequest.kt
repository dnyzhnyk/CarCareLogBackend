package com.dnyzhnyk.models.vehicle

import kotlinx.serialization.Serializable

/**
 * Data required to create or fully update a vehicle record
 */
@Serializable
data class VehicleRequest(
    val transportTypeId: Int,
    val transmissionTypeId: Int,
    val fuelTypeId: Int,
    val make: String,
    val model: String,
    val yearProduced: Int,
    val name: String? = null,
    val vin: String? = null,
    val odometer: Int = 0,
    val imageUrl: String? = null
)