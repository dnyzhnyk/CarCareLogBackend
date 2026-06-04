package com.dnyzhnyk.repositories

import com.dnyzhnyk.database.DatabaseFactory
import com.dnyzhnyk.database.tables.Templates
import com.dnyzhnyk.models.maintenance.AdditionalField
import com.dnyzhnyk.models.maintenance.TemplateRequest
import com.dnyzhnyk.models.maintenance.TemplateResponse
import kotlinx.serialization.json.Json
import org.jetbrains.exposed.sql.*
import org.jetbrains.exposed.sql.SqlExpressionBuilder.eq
import org.jetbrains.exposed.sql.transactions.transaction

/**
 * Handles database operations for maintenance templates
 */
object TemplateRepository {

    private val json = Json { ignoreUnknownKeys = true }

    /**
     * Retrieves all templates created by a specific user
     */
    fun getUserTemplates(userId: Int): List<TemplateResponse> {
        return transaction(DatabaseFactory.db) {
            Templates.selectAll()
                .where { Templates.userId eq userId }
                .map { it.toTemplateResponse() }
        }
    }

    /**
     * Creates a new maintenance template
     */
    fun createTemplate(userId: Int, data: TemplateRequest) {
        transaction(DatabaseFactory.db) {
            Templates.insert {
                it[Templates.userId] = userId
                it[title] = data.title
                it[description] = data.description
                it[categoryId] = data.categoryId
                it[isCompleted] = data.isCompleted
                it[repeatIntervalDistance] = data.repeatIntervalDistance
                it[repeatIntervalTime] = data.repeatIntervalTime
                it[customFieldsJson] = data.customFields // Напрямую без encodeToString
                it[compatibleTransportsJson] = json.encodeToString(data.compatibleTransports)
                it[compatibleFuelsJson] = json.encodeToString(data.compatibleFuels)
                it[compatibleTransmissionsJson] = json.encodeToString(data.compatibleTransmissions)
            }
        }
    }

    /**
     * Updates an existing maintenance template
     * @return True if updated successfully, false if the template was not found
     */
    fun updateTemplate(id: Int, userId: Int, data: TemplateRequest): Boolean {
        return transaction(DatabaseFactory.db) {
            val updatedRows = Templates.update({ (Templates.id eq id) and (Templates.userId eq userId) }) {
                it[title] = data.title
                it[description] = data.description
                it[categoryId] = data.categoryId
                it[isCompleted] = data.isCompleted
                it[repeatIntervalDistance] = data.repeatIntervalDistance
                it[repeatIntervalTime] = data.repeatIntervalTime
                it[customFieldsJson] = data.customFields // Напрямую без encodeToString
                it[compatibleTransportsJson] = json.encodeToString(data.compatibleTransports)
                it[compatibleFuelsJson] = json.encodeToString(data.compatibleFuels)
                it[compatibleTransmissionsJson] = json.encodeToString(data.compatibleTransmissions)
            }
            updatedRows > 0
        }
    }

    /**
     * Deletes a maintenance template
     */
    fun deleteTemplate(id: Int, userId: Int): Boolean {
        return transaction(DatabaseFactory.db) {
            Templates.deleteWhere { (Templates.id eq id) and (Templates.userId eq userId) } > 0
        }
    }

    /**
     * Extension function to map a database ResultRow to a TemplateResponse object
     */
    private fun ResultRow.toTemplateResponse(): TemplateResponse {
        return TemplateResponse(
            id = this[Templates.id],
            title = this[Templates.title],
            description = this[Templates.description],
            categoryId = this[Templates.categoryId],
            isCompleted = this[Templates.isCompleted],
            repeatIntervalDistance = this[Templates.repeatIntervalDistance],
            repeatIntervalTime = this[Templates.repeatIntervalTime],
            customFields = this[Templates.customFieldsJson] ?: emptyList(), // Читаем напрямую как List<AdditionalField>
            compatibleTransports = decodeJsonList<Int>(this[Templates.compatibleTransportsJson]),
            compatibleFuels = decodeJsonList<Int>(this[Templates.compatibleFuelsJson]),
            compatibleTransmissions = decodeJsonList<Int>(this[Templates.compatibleTransmissionsJson])
        )
    }

    /**
     * Helper function to safely decode a JSON string into a List of type [T] (for VARCHAR columns)
     */
    private inline fun <reified T> decodeJsonList(jsonString: String?): List<T> {
        if (jsonString.isNullOrBlank()) return emptyList()
        return try {
            json.decodeFromString<List<T>>(jsonString)
        } catch (e: Exception) {
            emptyList()
        }
    }

}