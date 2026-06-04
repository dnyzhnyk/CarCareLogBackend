package com.dnyzhnyk.database.tables

import org.jetbrains.exposed.sql.Table

object Categories : Table("tasks_categories") {

    val id = integer("id").autoIncrement()
    val userId = integer("user_id").references(Users.id)
    val name = varchar("name", 100)

    override val primaryKey = PrimaryKey(id)

}