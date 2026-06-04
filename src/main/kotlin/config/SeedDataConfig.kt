package com.dnyzhnyk.config

import com.dnyzhnyk.models.internal.SeedCategory
import com.dnyzhnyk.models.internal.SeedTemplate
import kotlinx.serialization.json.Json
import org.slf4j.LoggerFactory

/**
 * Loads and caches default categories and templates from JSON resources into memory
 */
object SeedDataConfig {
    private val log = LoggerFactory.getLogger(SeedDataConfig::class.java)
    private val json = Json { ignoreUnknownKeys = true }

    private val defaultCategoriesEn: List<SeedCategory> by lazy { loadCategories("seed/default_categories.json") }
    private val defaultCategoriesRu: List<SeedCategory> by lazy { loadCategories("seed/default_categories_ru.json") }
    private val defaultCategoriesUk: List<SeedCategory> by lazy { loadCategories("seed/default_categories_uk.json") }

    private val defaultTemplatesEn: List<SeedTemplate> by lazy { loadTemplates("seed/default_templates.json") }
    private val defaultTemplatesRu: List<SeedTemplate> by lazy { loadTemplates("seed/default_templates_ru.json") }
    private val defaultTemplatesUk: List<SeedTemplate> by lazy { loadTemplates("seed/default_templates_uk.json") }

    fun init() {
        log.info("Loading seed data into memory")
        defaultCategoriesEn; defaultCategoriesRu; defaultCategoriesUk
        defaultTemplatesEn; defaultTemplatesRu; defaultTemplatesUk
        log.info("Seed data loaded successfully")
    }

    private fun loadCategories(fileName: String): List<SeedCategory> {
        return try {
            val stream = this::class.java.classLoader.getResourceAsStream(fileName)
            val text = stream?.reader()?.readText() ?: return emptyList()
            json.decodeFromString(text)
        } catch (e: Exception) {
            log.error("Failed to load default categories from $fileName: ${e.message}", e)
            emptyList()
        }
    }

    private fun loadTemplates(fileName: String): List<SeedTemplate> {
        return try {
            val stream = this::class.java.classLoader.getResourceAsStream(fileName)
            val text = stream?.reader()?.readText() ?: return emptyList()
            json.decodeFromString(text)
        } catch (e: Exception) {
            log.error("Failed to load default templates from $fileName: ${e.message}", e)
            emptyList()
        }
    }

    fun getCategories(language: String): List<SeedCategory> {
        return when (language) {
            "ru" -> defaultCategoriesRu
            "uk" -> defaultCategoriesUk
            else -> defaultCategoriesEn
        }
    }

    fun getTemplates(language: String): List<SeedTemplate> {
        return when (language) {
            "ru" -> defaultTemplatesRu
            "uk" -> defaultTemplatesUk
            else -> defaultTemplatesEn
        }
    }

}