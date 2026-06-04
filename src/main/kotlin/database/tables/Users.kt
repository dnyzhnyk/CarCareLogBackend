package com.dnyzhnyk.database.tables

import org.jetbrains.exposed.sql.Table

object Users : Table("users") {

    val id = integer("id").autoIncrement()
    val auth0Id = varchar("auth0_id", 255).uniqueIndex()
    val username = varchar("username", 100).nullable()
    val avatarUrl = varchar("avatarUrl", 500).nullable()
    val pushEnabled = bool("push_enabled").default(true)

    override val primaryKey = PrimaryKey(id)

}