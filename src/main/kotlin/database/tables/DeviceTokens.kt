package com.dnyzhnyk.database.tables

import org.jetbrains.exposed.sql.Table

object DeviceTokens : Table("device_tokens") {

    val id = integer("id").autoIncrement()
    val userId = integer("user_id").references(Users.id)
    val fcmToken = varchar("fcm_token", 512).uniqueIndex()
    val updatedAt = long("updated_at")

    override val primaryKey = PrimaryKey(id)

}