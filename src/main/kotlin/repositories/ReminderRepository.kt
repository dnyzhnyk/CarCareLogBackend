package com.dnyzhnyk.repositories

import com.dnyzhnyk.database.DatabaseFactory
import com.dnyzhnyk.database.tables.DeviceTokens
import com.dnyzhnyk.database.tables.Tasks
import com.dnyzhnyk.database.tables.Users
import com.dnyzhnyk.database.tables.Vehicles
import com.dnyzhnyk.models.internal.MileageReminderData
import com.dnyzhnyk.models.internal.TaskReminderData
import org.jetbrains.exposed.sql.*
import org.jetbrains.exposed.sql.SqlExpressionBuilder.eq
import org.jetbrains.exposed.sql.transactions.transaction
import java.time.LocalDateTime

/**
 * Handles complex database queries required for background reminder jobs
 */
object ReminderRepository {

    /**
     * Retrieves a list of vehicles and associated user tokens that require a mileage update reminder
     */
    fun getPendingMileageReminders(sevenDaysAgo: LocalDateTime, threeDaysAgo: LocalDateTime): List<MileageReminderData> {
        return transaction(DatabaseFactory.db) {
            Vehicles
                .join(Users, JoinType.INNER, additionalConstraint = { Vehicles.userId eq Users.id })
                .join(DeviceTokens, JoinType.INNER, additionalConstraint = { Users.id eq DeviceTokens.userId })
                .selectAll()
                .where {
                    (Vehicles.odometerUpdatedAt.isNotNull()) and
                            (Vehicles.odometerUpdatedAt less sevenDaysAgo) and
                            (Vehicles.lastMileageReminderSentAt.isNull() or (Vehicles.lastMileageReminderSentAt less threeDaysAgo)) and
                            (Users.pushEnabled eq true)
                }
                .map { row ->
                    MileageReminderData(
                        vehicleId = row[Vehicles.id],
                        vehicleName = row[Vehicles.name] ?: "${row[Vehicles.make]} ${row[Vehicles.model]}",
                        fcmToken = row[DeviceTokens.fcmToken]
                    )
                }
        }
    }

    /**
     * Retrieves a list of uncompleted tasks and associated user tokens to evaluate for reminders
     */
    fun getPendingTaskReminders(): List<TaskReminderData> {
        return transaction(DatabaseFactory.db) {
            Tasks
                .join(Vehicles, JoinType.INNER, additionalConstraint = { Tasks.vehicleId eq Vehicles.id })
                .join(Users, JoinType.INNER, additionalConstraint = { Tasks.userId eq Users.id })
                .join(DeviceTokens, JoinType.INNER, additionalConstraint = { Users.id eq DeviceTokens.userId })
                .selectAll()
                .where { (Tasks.isCompleted eq false) and (Users.pushEnabled eq true) }
                .map { row ->
                    TaskReminderData(
                        taskId = row[Tasks.id],
                        fcmToken = row[DeviceTokens.fcmToken],
                        vehicleName = row[Vehicles.name] ?: "${row[Vehicles.make]} ${row[Vehicles.model]}",
                        title = row[Tasks.title],
                        targetDate = row[Tasks.targetDate],
                        targetMileage = row[Tasks.targetMileage],
                        currentMileage = row[Vehicles.odometer],
                        notifiedYellow = row[Tasks.notifiedYellow],
                        notifiedRed = row[Tasks.notifiedRed],
                        lastReminderSentAt = row[Tasks.lastReminderSentAt],
                        repeatIntervalDistance = row[Tasks.repeatIntervalDistance],
                        repeatIntervalTime = row[Tasks.repeatIntervalTime]
                    )
                }
        }
    }

    fun markMileageReminderSent(vehicleId: Int, time: LocalDateTime) {
        transaction(DatabaseFactory.db) {
            Vehicles.update({ Vehicles.id eq vehicleId }) { it[lastMileageReminderSentAt] = time }
        }
    }

    fun updateTaskNotificationFlags(taskId: Int, yellow: Boolean, red: Boolean) {
        transaction(DatabaseFactory.db) {
            Tasks.update({ Tasks.id eq taskId }) {
                it[notifiedYellow] = yellow
                it[notifiedRed] = red
            }
        }
    }

    fun updateTaskLastReminderTime(taskId: Int, time: LocalDateTime) {
        transaction(DatabaseFactory.db) {
            Tasks.update({ Tasks.id eq taskId }) { it[lastReminderSentAt] = time }
        }
    }

    fun deleteDeadToken(fcmToken: String) {
        transaction(DatabaseFactory.db) {
            DeviceTokens.deleteWhere { DeviceTokens.fcmToken eq fcmToken }
        }
    }

}