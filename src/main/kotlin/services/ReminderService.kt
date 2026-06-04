package com.dnyzhnyk.services

import com.dnyzhnyk.models.internal.TaskReminderData
import com.dnyzhnyk.repositories.ReminderRepository
import org.slf4j.LoggerFactory
import java.time.LocalDateTime
import java.time.temporal.ChronoUnit

/**
 * Service responsible for evaluating and triggering scheduled push notifications
 */
object ReminderService {

    private val log = LoggerFactory.getLogger(ReminderService::class.java)

    /**
     * Checks for vehicles that haven't had their odometer updated in 7 days and sends a reminder
     */
    fun checkAndSendMileageReminders() {
        val now = LocalDateTime.now()
        val sevenDaysAgo = now.minusDays(7)
        val threeDaysAgo = now.minusDays(3)

        val reminders = ReminderRepository.getPendingMileageReminders(sevenDaysAgo, threeDaysAgo)

        reminders.forEach { data ->
            val isSuccess = PushService.sendPushNotification(
                fcmToken = data.fcmToken,
                titleLocKey = "MILEAGE_REMINDER_TITLE",
                bodyLocKey = "MILEAGE_REMINDER_BODY",
                bodyLocArgs = listOf(data.vehicleName)
            )

            if (isSuccess) {
                ReminderRepository.markMileageReminderSent(data.vehicleId, now)
            } else {
                ReminderRepository.deleteDeadToken(data.fcmToken)
                log.info("Deleted dead FCM token from database: ${data.fcmToken}")
            }
        }
    }

    /**
     * Checks uncompleted tasks and sends grouped push notifications based on urgency
     */
    fun checkAndSendTaskReminders() {
        val now = LocalDateTime.now()
        val sevenDaysAgo = now.minusDays(7)

        val pendingTasks = ReminderRepository.getPendingTaskReminders()
        val tasksByUser = mutableMapOf<String, MutableList<Pair<String, String>>>()

        pendingTasks.forEach { task ->
            val urgency = task.calculateUrgency(now.toLocalDate())
            var needsPush = false

            when (urgency) {
                Urgency.YELLOW -> {
                    if (!task.notifiedYellow && !task.notifiedRed) {
                        needsPush = true
                        ReminderRepository.updateTaskNotificationFlags(task.taskId, yellow = true, red = false)
                    }
                }
                Urgency.RED -> {
                    if (!task.notifiedRed || (task.lastReminderSentAt == null || task.lastReminderSentAt.isBefore(sevenDaysAgo))) {
                        needsPush = true
                        ReminderRepository.updateTaskNotificationFlags(task.taskId, yellow = true, red = true)
                        ReminderRepository.updateTaskLastReminderTime(task.taskId, now)
                    }
                }
                Urgency.NORMAL -> { }
            }

            if (needsPush) {
                tasksByUser.getOrPut(task.fcmToken) { mutableListOf() }.add(Pair(task.vehicleName, task.title))
            }
        }

        tasksByUser.forEach { (fcmToken, tasks) ->
            val titleKey: String
            val bodyKey: String
            val bodyArgs: List<String>

            if (tasks.size == 1) {
                val task = tasks.first()
                titleKey = "TASK_SINGLE_REMINDER_TITLE"
                bodyKey = "TASK_SINGLE_REMINDER_BODY"
                bodyArgs = listOf(task.first, task.second)
            } else {
                titleKey = "TASK_MULTIPLE_REMINDER_TITLE"
                bodyKey = "TASK_MULTIPLE_REMINDER_BODY"
                bodyArgs = listOf(tasks.size.toString())
            }

            val isSuccess = PushService.sendPushNotification(
                fcmToken = fcmToken,
                titleLocKey = titleKey,
                bodyLocKey = bodyKey,
                bodyLocArgs = bodyArgs
            )

            if (!isSuccess) {
                ReminderRepository.deleteDeadToken(fcmToken)
                log.info("Deleted dead FCM token after failed task reminder: $fcmToken")
            }
        }
    }

    enum class Urgency { NORMAL, YELLOW, RED }

    fun TaskReminderData.calculateUrgency(now: java.time.LocalDate): Urgency {

        val timeUrgency = if (targetDate != null && repeatIntervalTime != null && repeatIntervalTime > 0) {
            val daysLeft = java.time.temporal.ChronoUnit.DAYS.between(now, targetDate.toLocalDate())
            (repeatIntervalTime - daysLeft.toDouble()) / repeatIntervalTime
        } else {
            0.0
        }

        val mileageUrgency = if (targetMileage != null && repeatIntervalDistance != null && repeatIntervalDistance > 0 && currentMileage > 0) {
            val mileageLeft = targetMileage - currentMileage
            (repeatIntervalDistance - mileageLeft.toDouble()) / repeatIntervalDistance
        } else {
            0.0
        }

        val maxUrgency = maxOf(timeUrgency, mileageUrgency)

        if (maxUrgency == 0.0) {
            val daysLeft = targetDate?.let { ChronoUnit.DAYS.between(now, it.toLocalDate()) } ?: Long.MAX_VALUE
            val milLeft = if (targetMileage != null && currentMileage > 0) targetMileage - currentMileage else Int.MAX_VALUE
            return when {
                daysLeft <= 7 || milLeft <= 200 -> Urgency.RED
                daysLeft in 8..21 || milLeft in 201..600 -> Urgency.YELLOW
                else -> Urgency.NORMAL
            }
        }

        return when {
            maxUrgency >= 0.95 -> Urgency.RED
            maxUrgency >= 0.85 -> Urgency.YELLOW
            else -> Urgency.NORMAL
        }
    }

}