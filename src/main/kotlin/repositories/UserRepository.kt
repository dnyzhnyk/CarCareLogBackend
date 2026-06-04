package com.dnyzhnyk.repositories

import com.dnyzhnyk.database.DatabaseFactory
import com.dnyzhnyk.database.tables.DeviceTokens
import com.dnyzhnyk.database.tables.Users
import com.dnyzhnyk.models.user.UserProfileResponse
import com.dnyzhnyk.services.DataSeedingService
import com.dnyzhnyk.services.S3Service
import io.ktor.server.auth.jwt.JWTPrincipal
import org.jetbrains.exposed.sql.*
import java.sql.Connection
import org.jetbrains.exposed.sql.transactions.transaction

/**
 * Handles database operations related to users and their devices
 */
object UserRepository {

    /**
     * Retrieves an existing user ID or creates a new record based on the Auth0 JWT token
     */
    fun getOrCreateUser(principal: JWTPrincipal, language: String = "en"): Int {

        val auth0Id = principal.payload.subject ?: throw IllegalArgumentException("Auth0 ID is missing")
        val nickname = principal.payload.getClaim("nickname").asString() ?: "New User"

        val existingId = transaction(DatabaseFactory.db) {
            Users.selectAll().where { Users.auth0Id eq auth0Id }.map { it[Users.id] }.singleOrNull()
        }

        if (existingId != null) return existingId

        return try {
            transaction(DatabaseFactory.db) {
                val newUserId = Users.insert {
                    it[Users.auth0Id] = auth0Id
                    it[Users.username] = nickname
                }[Users.id]

                DataSeedingService.seedForNewUser(newUserId, language)

                newUserId
            }
        } catch (e: Exception) {
            transaction(DatabaseFactory.db) {
                Users.selectAll().where { Users.auth0Id eq auth0Id }.map { it[Users.id] }.single()
            }
        }
    }

    /**
     * Retrieves the user's profile information, generating a temporary S3 URL for the avatar
     */
    fun getUserProfile(userId: Int): UserProfileResponse? {
        return transaction(DatabaseFactory.db) {
            Users.selectAll().where { Users.id eq userId }.singleOrNull()?.let { row ->
                val rawKey = row[Users.avatarUrl]
                val signedUrl = rawKey?.let { key ->
                    if (key.startsWith("http")) key else S3Service.generateViewUrl(key)
                }

                UserProfileResponse(
                    id = row[Users.id],
                    username = row[Users.username],
                    avatarUrl = signedUrl
                )
            }
        }
    }

    fun updateUsername(userId: Int, username: String): Boolean {
        return transaction(DatabaseFactory.db) {
            Users.update({ Users.id eq userId }) { it[Users.username] = username } > 0
        }
    }

    fun updatePushPreference(userId: Int, pushEnabled: Boolean): Boolean {
        return transaction(DatabaseFactory.db) {
            Users.update({ Users.id eq userId }) { it[Users.pushEnabled] = pushEnabled } > 0
        }
    }

    /**
     * Saves or updates a Firebase Cloud Messaging (FCM) token for a user
     */
    fun saveFcmToken(userId: Int, token: String) {
        val currentTime = System.currentTimeMillis()

        try {
            transaction(
                transactionIsolation = Connection.TRANSACTION_READ_COMMITTED,
                readOnly = false,
                db = DatabaseFactory.db
            ) {
                DeviceTokens.upsert(DeviceTokens.fcmToken) {
                    it[DeviceTokens.userId] = userId
                    it[DeviceTokens.fcmToken] = token
                    it[updatedAt] = currentTime
                }
            }
        } catch (e: Exception) { }
    }

    /**
     * Updates the user's avatar URL (S3 object key) in the database
     */
    fun updateAvatarUrl(userId: Int, avatarUrl: String): Boolean {
        return transaction(DatabaseFactory.db) {
            val oldAvatarKey = Users.selectAll()
                .where { Users.id eq userId }
                .map { it[Users.avatarUrl] }
                .singleOrNull()

            val updated = Users.update({ Users.id eq userId }) {
                it[Users.avatarUrl] = avatarUrl
            } > 0

            if (updated && !oldAvatarKey.isNullOrBlank() && oldAvatarKey != avatarUrl) {
                if (!oldAvatarKey.startsWith("http")) {
                    S3Service.deleteFile(oldAvatarKey)
                }
            }

            updated
        }
    }

}