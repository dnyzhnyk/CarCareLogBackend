package com.dnyzhnyk.models.vehicle

import kotlinx.serialization.Serializable

/**
 * Request body for partial odometer updates
 */
@Serializable
data class UpdateOdometerRequest(val odometer: Int)