package com.dnyzhnyk.database

import com.dnyzhnyk.config.AppConfig
import com.dnyzhnyk.database.tables.*
import com.zaxxer.hikari.HikariConfig
import com.zaxxer.hikari.HikariDataSource
import org.jetbrains.exposed.sql.Database
import org.jetbrains.exposed.sql.SchemaUtils
import org.jetbrains.exposed.sql.transactions.transaction
import org.slf4j.LoggerFactory

/**
 * Handles database connectivity, connection pooling, and schema initialization
 */
object DatabaseFactory {

    private val log = LoggerFactory.getLogger(DatabaseFactory::class.java)

    val db: Database by lazy {
        log.info("Initializing HikariCP connection pool...")

        val config = HikariConfig().apply {
            driverClassName = "org.postgresql.Driver"
            jdbcUrl = AppConfig.Db.url
            username = AppConfig.Db.user
            password = AppConfig.Db.password
            maximumPoolSize = 20
            isAutoCommit = false
            transactionIsolation = "TRANSACTION_REPEATABLE_READ"
            validate()
        }

        val database = Database.connect(HikariDataSource(config))

        transaction(database) {
            log.info("Verifying database schema and creating missing tables...")
            SchemaUtils.create(Users, Vehicles, Categories, Tasks, Templates, DeviceTokens)
            SchemaUtils.createMissingTablesAndColumns(Users, Vehicles, Categories, Tasks, Templates, DeviceTokens)
        }

        log.info("Database initialized successfully.")
        database
    }

}