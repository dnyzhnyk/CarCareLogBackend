package com.dnyzhnyk.database.tables

import com.dnyzhnyk.models.maintenance.AdditionalField
import kotlinx.serialization.json.Json
import org.jetbrains.exposed.sql.ReferenceOption
import org.jetbrains.exposed.sql.Table
import org.jetbrains.exposed.sql.javatime.datetime
import java.time.LocalDateTime
import org.jetbrains.exposed.sql.json.jsonb

object Tasks : Table("vehicle_tasks") {

    private val jsonFormat = Json { ignoreUnknownKeys = true }

    val id = integer("id").autoIncrement()
    val vehicleId = integer("vehicle_id").references(Vehicles.id, onDelete = ReferenceOption.CASCADE)
    val userId = integer("user_id").references(Users.id)
    val title = varchar("title", 255)
    val description = varchar("description", 1000).nullable()
    val categoryId = integer("category_id").references(Categories.id, onDelete = ReferenceOption.SET_NULL).nullable()

    val totalPrice = double("total_price").default(0.0)
    val isCompleted = bool("is_completed").default(false)

    val date = datetime("date").nullable()
    val mileage = integer("mileage").nullable()

    val targetDate = datetime("target_date").nullable()
    val targetMileage = integer("target_mileage").nullable()

    val repeatIntervalDistance = integer("repeat_interval_distance").nullable()
    val repeatIntervalTime = integer("repeat_interval_time").nullable()

    val customFieldsJson = jsonb<List<AdditionalField>>("custom_fields_json", jsonFormat).nullable()
    val imagesJson = jsonb<List<String>>("images_json", jsonFormat).nullable()

    val notifiedYellow = bool("notified_yellow").default(false)
    val notifiedRed = bool("notified_red").default(false)
    val lastReminderSentAt = datetime("last_reminder_sent_at").nullable()

    val createdAt = datetime("created_at").default(LocalDateTime.now())

    override val primaryKey = PrimaryKey(id)

}