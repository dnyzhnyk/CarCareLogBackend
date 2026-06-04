package com.dnyzhnyk.repositories

import com.dnyzhnyk.database.DatabaseFactory
import com.dnyzhnyk.database.tables.Tasks
import com.dnyzhnyk.models.maintenance.AdditionalField
import com.dnyzhnyk.models.maintenance.MaintenanceResponse
import com.dnyzhnyk.models.maintenance.MaintenanceRequest
import com.dnyzhnyk.models.maintenance.TaskImageResponse
import com.dnyzhnyk.services.S3Service
import org.jetbrains.exposed.sql.*
import org.jetbrains.exposed.sql.SqlExpressionBuilder.eq
import org.jetbrains.exposed.sql.transactions.transaction
import java.time.LocalDateTime
import java.time.format.DateTimeParseException

/**
 * Handles database operations for maintenance entries (tasks and expenses)
 */
object MaintenanceRepository {

    /**
     * Retrieves all maintenance entries for a specific user, sorted by creation date
     */
    fun getAllEntries(userId: Int): List<MaintenanceResponse> {
        val rawEntries = transaction(DatabaseFactory.db) {
            Tasks.selectAll()
                .where { Tasks.userId eq userId }
                .orderBy(Tasks.createdAt to SortOrder.DESC)
                .map { it.toMaintenanceEntryResponse() }
        }
        return processS3Links(rawEntries)
    }

    /**
     * Retrieves all maintenance entries for a specific vehicle, sorted by creation date
     */
    fun getEntriesForVehicle(vehicleId: Int): List<MaintenanceResponse> {
        val rawEntries = transaction(DatabaseFactory.db) {
            Tasks.selectAll()
                .where { Tasks.vehicleId eq vehicleId }
                .orderBy(Tasks.createdAt to SortOrder.DESC)
                .map { it.toMaintenanceEntryResponse() }
        }
        return processS3Links(rawEntries)
    }

    /**
     * Creates a new maintenance entry (task or expense).
     * Objects are passed directly to JSONB columns without manual serialization
     */
    fun createEntry(userId: Int, data: MaintenanceRequest) {
        transaction(DatabaseFactory.db) {
            Tasks.insert {
                it[Tasks.userId] = userId
                it[vehicleId] = data.vehicleId
                it[title] = data.title
                it[description] = data.description
                it[categoryId] = data.categoryId
                it[totalPrice] = data.totalPrice
                it[isCompleted] = data.isCompleted
                it[date] = parseIso(data.date)
                it[mileage] = data.mileage
                it[targetDate] = parseIso(data.targetDate)
                it[targetMileage] = data.targetMileage
                it[repeatIntervalDistance] = data.repeatIntervalDistance
                it[repeatIntervalTime] = data.repeatIntervalTime
                it[customFieldsJson] = data.customFields
                it[imagesJson] = data.images
            }
        }
    }

    /**
     * Completely updates an existing maintenance entry
     * Replaces existing S3 image keys with the updated list and resets notification flags
     * @return True if the entry was updated, false if it was not found
     */
    fun updateEntry(id: Int, userId: Int, data: MaintenanceRequest): Boolean {
        return transaction(DatabaseFactory.db) {
            val updatedRows = Tasks.update({ (Tasks.id eq id) and (Tasks.userId eq userId) }) {
                it[vehicleId] = data.vehicleId
                it[title] = data.title
                it[description] = data.description
                it[categoryId] = data.categoryId
                it[totalPrice] = data.totalPrice
                it[isCompleted] = data.isCompleted
                it[date] = parseIso(data.date)
                it[mileage] = data.mileage
                it[targetDate] = parseIso(data.targetDate)
                it[targetMileage] = data.targetMileage
                it[repeatIntervalDistance] = data.repeatIntervalDistance
                it[repeatIntervalTime] = data.repeatIntervalTime
                it[customFieldsJson] = data.customFields
                it[imagesJson] = data.images
                it[notifiedYellow] = false
                it[notifiedRed] = false
                it[lastReminderSentAt] = null
            }
            updatedRows > 0
        }
    }

    /**
     * Deletes a maintenance entry from the database
     * If the deletion is successful, also deletes all associated images from AWS S3
     * @param id The ID of the entry to delete
     * @param userId The ID of the owner user
     * @return True if the entry was successfully deleted
     */
    fun deleteEntry(id: Int, userId: Int): Boolean {
        return transaction(DatabaseFactory.db) {
            val entryRow = Tasks.selectAll().where { (Tasks.id eq id) and (Tasks.userId eq userId) }.singleOrNull()
            if (entryRow == null) return@transaction false

            val parsedKeys = entryRow[Tasks.imagesJson] ?: emptyList()

            val deletedRows = Tasks.deleteWhere { (Tasks.id eq id) and (Tasks.userId eq userId) }

            if (deletedRows > 0) {
                parsedKeys.forEach { key ->
                    S3Service.deleteFile(key)
                }
                true
            } else {
                false
            }
        }
    }

    /**
     * Extension function to map a database ResultRow to a MaintenanceResponse object.
     * Exposed natively extracts the typed collections from JSONB.
     */
    private fun ResultRow.toMaintenanceEntryResponse(): MaintenanceResponse {
        val parsedFields = this[Tasks.customFieldsJson] ?: emptyList()
        val parsedKeys = this[Tasks.imagesJson] ?: emptyList()

        val imageObjects = parsedKeys.map { key ->
            TaskImageResponse(
                key = key,
                url = ""
            )
        }

        return MaintenanceResponse(
            id = this[Tasks.id],
            vehicleId = this[Tasks.vehicleId],
            categoryId = this[Tasks.categoryId],
            title = this[Tasks.title],
            description = this[Tasks.description],
            totalPrice = this[Tasks.totalPrice],
            isCompleted = this[Tasks.isCompleted],
            date = this[Tasks.date]?.toString(),
            mileage = this[Tasks.mileage],
            targetDate = this[Tasks.targetDate]?.toString(),
            targetMileage = this[Tasks.targetMileage],
            repeatIntervalDistance = this[Tasks.repeatIntervalDistance],
            repeatIntervalTime = this[Tasks.repeatIntervalTime],
            customFields = parsedFields,
            images = imageObjects
        )
    }

    /**
     * Safely parses an ISO date string into a LocalDateTime object
     */
    private fun parseIso(dateStr: String?): LocalDateTime? {
        if (dateStr.isNullOrBlank()) return null
        return try {
            LocalDateTime.parse(dateStr)
        } catch (e: DateTimeParseException) {
            null
        }
    }

    private fun processS3Links(entries: List<MaintenanceResponse>): List<MaintenanceResponse> {
        return entries.map { entry ->
            val signedImages = entry.images.map { img ->
                img.copy(url = S3Service.generateViewUrl(img.key))
            }
            entry.copy(images = signedImages)
        }
    }

}