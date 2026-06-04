package com.dnyzhnyk.repositories

import com.dnyzhnyk.database.DatabaseFactory
import com.dnyzhnyk.database.tables.Categories
import com.dnyzhnyk.models.maintenance.CategoryResponse
import org.jetbrains.exposed.sql.*
import org.jetbrains.exposed.sql.SqlExpressionBuilder.eq
import org.jetbrains.exposed.sql.transactions.transaction

/**
 * Handles database operations related to maintenance categories
 */
object CategoryRepository {

    /**
     * Retrieves all categories for a specific user
     * @param userId The ID of the user
     * @return A list of [CategoryResponse]
     */
    fun getUserCategories(userId: Int): List<CategoryResponse> {
        return transaction(DatabaseFactory.db) {
            Categories.selectAll()
                .where { Categories.userId eq userId }
                .map { CategoryResponse(id = it[Categories.id], name = it[Categories.name]) }
        }
    }

    /**
     * Creates a new category if one with the same name doesn't already exist for this user
     * @param userId The ID of the user creating the category
     * @param name The name of the new category
     * @return The ID of the newly created category, or null if it already exists
     */
    fun createCategoryIfNotExists(userId: Int, name: String): Int? {
        return transaction(DatabaseFactory.db) {
            val exists = Categories.selectAll()
                .where { (Categories.userId eq userId) and (Categories.name.lowerCase() eq name.lowercase()) }
                .empty().not()

            if (exists) return@transaction null

            Categories.insert {
                it[Categories.userId] = userId
                it[Categories.name] = name
            } get Categories.id
        }
    }

    /**
     * Deletes a category belonging to a specific user
     * @param id The ID of the category to delete
     * @param userId The ID of the user who owns the category
     * @return True if a row was successfully deleted, false otherwise
     */
    fun deleteCategory(id: Int, userId: Int): Boolean {
        return transaction(DatabaseFactory.db) {
            val deletedRows = Categories.deleteWhere {
                (Categories.id eq id) and (Categories.userId eq userId)
            }
            deletedRows > 0
        }
    }

}