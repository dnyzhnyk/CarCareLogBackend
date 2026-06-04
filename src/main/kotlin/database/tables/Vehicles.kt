package com.dnyzhnyk.database.tables

import java.time.LocalDateTime
import org.jetbrains.exposed.sql.Table
import org.jetbrains.exposed.sql.javatime.datetime

object Vehicles : Table("vehicles") {

    val id = integer("id").autoIncrement()
    val userId = integer("user_id").references(Users.id)

    val transportTypeId = integer("transport_type_id")
    val transmissionTypeId = integer("transmission_type_id")
    val fuelTypeId = integer("fuel_type_id")

    val name = varchar("name", 100).nullable()
    val make = varchar("make", 100)
    val model = varchar("model", 100)
    val yearProduced = integer("year_produced")

    val odometer = integer("odometer").default(0)
    val odometerUpdatedAt = datetime("odometer_updated_at").nullable()
    val lastMileageReminderSentAt = datetime("last_mileage_reminder_sent_at").nullable()

    val imageUrl = varchar("image_url", 500).nullable()
    val vin = varchar("vin", 17).nullable()
    val createdAt = datetime("created_at").default(LocalDateTime.now())

    override val primaryKey = PrimaryKey(id)

}