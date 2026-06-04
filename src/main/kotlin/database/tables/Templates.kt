package com.dnyzhnyk.database.tables

import com.dnyzhnyk.models.maintenance.AdditionalField
import kotlinx.serialization.json.Json
import org.jetbrains.exposed.sql.ReferenceOption
import org.jetbrains.exposed.sql.Table
import org.jetbrains.exposed.sql.json.jsonb

object Templates : Table("tasks_templates") {

    private val jsonFormat = Json { ignoreUnknownKeys = true }

    val id = integer("id").autoIncrement()
    val userId = integer("user_id").references(Users.id)
    val title = varchar("title", 255)
    val description = varchar("description", 1000).nullable()
    val categoryId = integer("category_id").references(Categories.id, onDelete = ReferenceOption.SET_NULL).nullable()

    val repeatIntervalDistance = integer("repeat_interval_distance").nullable()
    val repeatIntervalTime = integer("repeat_interval_time").nullable()
    val customFieldsJson = jsonb<List<AdditionalField>>("custom_fields_json", jsonFormat).nullable()
    val isCompleted = bool("is_completed").default(false)

    val compatibleTransportsJson = varchar("compatible_transports", 255).nullable()
    val compatibleFuelsJson = varchar("compatible_fuels", 255).nullable()
    val compatibleTransmissionsJson = varchar("compatible_transmissions", 255).nullable()

    override val primaryKey = PrimaryKey(id)

}