package com.dnyzhnyk.models.internal

/**
 * Internal data class holding information needed to send a mileage reminder
 */
data class MileageReminderData(
    val vehicleId: Int,
    val vehicleName: String,
    val fcmToken: String
)