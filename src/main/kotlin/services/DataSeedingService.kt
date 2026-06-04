package com.dnyzhnyk.services

import com.dnyzhnyk.GlobalBackgroundScope
import com.dnyzhnyk.config.SeedDataConfig
import com.dnyzhnyk.database.DatabaseFactory
import com.dnyzhnyk.database.tables.Categories
import com.dnyzhnyk.database.tables.Templates
import kotlinx.coroutines.launch
import kotlinx.serialization.json.Json
import org.jetbrains.exposed.sql.batchInsert
import org.jetbrains.exposed.sql.insert
import org.jetbrains.exposed.sql.transactions.transaction
import org.slf4j.LoggerFactory

/**
 * Service responsible for populating the database with default templates for new users
 */
object DataSeedingService {
    private val log = LoggerFactory.getLogger(DataSeedingService::class.java)
    private val json = Json { ignoreUnknownKeys = true }

    /**
     * Seeds default categories and templates for a newly registered user based on their language
     */
    fun seedForNewUser(userId: Int, languageCode: String = "en") {
        GlobalBackgroundScope.launch {
            try {
                log.info("Starting background data seeding for new user ID: $userId with language: $languageCode")

                val categories = SeedDataConfig.getCategories(languageCode)
                val templates = SeedDataConfig.getTemplates(languageCode)

                transaction(DatabaseFactory.db) {
                    val categoryIdMap = mutableMapOf<String, Int>()

                    categories.forEach { seedCat ->
                        val newId = Categories.insert {
                            it[Categories.userId] = userId
                            it[name] = seedCat.name
                        } get Categories.id

                        categoryIdMap[seedCat.name] = newId
                    }

                    Templates.batchInsert(templates) { seedTemp ->
                        this[Templates.userId] = userId
                        this[Templates.title] = seedTemp.title
                        this[Templates.description] = seedTemp.description

                        this[Templates.categoryId] = categoryIdMap[seedTemp.categoryName]

                        this[Templates.isCompleted] = seedTemp.isCompleted
                        this[Templates.repeatIntervalDistance] = seedTemp.repeatIntervalDistance
                        this[Templates.repeatIntervalTime] = seedTemp.repeatIntervalTime

                        this[Templates.customFieldsJson] = seedTemp.customFields
                        this[Templates.compatibleTransportsJson] = json.encodeToString(seedTemp.compatibleTransports)
                        this[Templates.compatibleFuelsJson] = json.encodeToString(seedTemp.compatibleFuels)
                        this[Templates.compatibleTransmissionsJson] = json.encodeToString(seedTemp.compatibleTransmissions)
                    }
                }

                log.info("Successfully seeded ${templates.size} templates and ${categories.size} categories for user $userId ($languageCode)")

            } catch (e: Exception) {
                log.error("Failed to seed data for user $userId: ${e.message}", e)
            }
        }
    }

}