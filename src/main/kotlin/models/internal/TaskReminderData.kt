package com.dnyzhnyk.models.internal

import java.time.LocalDateTime

/**
 * Internal data class holding information needed to evaluate and send task reminders
 */
data class TaskReminderData(
    val taskId: Int,
    val fcmToken: String,
    val vehicleName: String,
    val title: String,
    val targetDate: LocalDateTime?,
    val targetMileage: Int?,
    val currentMileage: Int,
    val notifiedYellow: Boolean,
    val notifiedRed: Boolean,
    val lastReminderSentAt: LocalDateTime?,
    val repeatIntervalDistance: Int?,
    val repeatIntervalTime: Int?
)