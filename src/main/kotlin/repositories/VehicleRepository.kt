package com.dnyzhnyk.repositories

import com.dnyzhnyk.database.DatabaseFactory
import com.dnyzhnyk.database.tables.Tasks
import com.dnyzhnyk.database.tables.Vehicles
import com.dnyzhnyk.models.vehicle.UpdateOdometerRequest
import com.dnyzhnyk.models.vehicle.VehicleRequest
import com.dnyzhnyk.models.vehicle.VehicleResponse
import com.dnyzhnyk.services.S3Service
import kotlinx.serialization.json.Json
import org.jetbrains.exposed.sql.*
import org.jetbrains.exposed.sql.SqlExpressionBuilder.eq
import org.jetbrains.exposed.sql.transactions.transaction
import java.time.LocalDateTime

/**
 * Handles database operations related to user vehicles
 */
object VehicleRepository {

    private val json = Json { ignoreUnknownKeys = true }

    /**
     * Retrieves all vehicles for a specific user and generates temporary S3 view URLs for images
     * @param userId The ID of the owner
     * @return A list of [VehicleResponse]
     */
    fun getUserVehicles(userId: Int): List<VehicleResponse> {
        val rawVehicles = transaction(DatabaseFactory.db) {
            Vehicles.selectAll().where { Vehicles.userId eq userId }.map { row ->
                VehicleResponse(
                    id = row[Vehicles.id],
                    transportTypeId = row[Vehicles.transportTypeId],
                    transmissionTypeId = row[Vehicles.transmissionTypeId],
                    fuelTypeId = row[Vehicles.fuelTypeId],
                    name = row[Vehicles.name],
                    make = row[Vehicles.make],
                    model = row[Vehicles.model],
                    yearProduced = row[Vehicles.yearProduced],
                    odometer = row[Vehicles.odometer],
                    vin = row[Vehicles.vin],
                    imageUrl = row[Vehicles.imageUrl],
                    createdAt = row[Vehicles.createdAt].toString()
                )
            }
        }

        return rawVehicles.map { vehicle ->
            val displayUrl = vehicle.imageUrl?.let { key ->
                if (key.startsWith("http")) key else S3Service.generateViewUrl(key)
            }
            vehicle.copy(imageUrl = displayUrl)
        }
    }

    /**
     * Creates a new vehicle record
     */
    fun createVehicle(userId: Int, data: VehicleRequest) {
        transaction(DatabaseFactory.db) {
            Vehicles.insert {
                it[Vehicles.userId] = userId
                it[transportTypeId] = data.transportTypeId
                it[transmissionTypeId] = data.transmissionTypeId
                it[fuelTypeId] = data.fuelTypeId
                it[make] = data.make
                it[model] = data.model
                it[yearProduced] = data.yearProduced
                it[odometer] = data.odometer
                it[name] = data.name
                it[vin] = data.vin
                it[imageUrl] = data.imageUrl
            }
        }
    }

    /**
     * Updates an existing vehicle completely
     * @return True if updated, false if not found
     */
    fun updateVehicle(id: Int, userId: Int, data: VehicleRequest): Boolean {
        return transaction(DatabaseFactory.db) {
            val updatedRows = Vehicles.update({ (Vehicles.id eq id) and (Vehicles.userId eq userId) }) {
                it[transportTypeId] = data.transportTypeId
                it[transmissionTypeId] = data.transmissionTypeId
                it[fuelTypeId] = data.fuelTypeId
                it[make] = data.make
                it[model] = data.model
                it[yearProduced] = data.yearProduced
                it[odometer] = data.odometer
                it[name] = data.name
                it[vin] = data.vin
                it[imageUrl] = data.imageUrl
            }
            updatedRows > 0
        }
    }

    /**
     * Partially updates the odometer reading of a vehicle
     */
    fun updateOdometer(id: Int, update: UpdateOdometerRequest): Boolean {
        return transaction(DatabaseFactory.db) {
            val updatedRows = Vehicles.update({ Vehicles.id eq id }) {
                it[odometer] = update.odometer
                it[odometerUpdatedAt] = LocalDateTime.now()
            }
            updatedRows > 0
        }
    }

    /**
     * Deletes a vehicle by its ID.
     * @param id The ID of the vehicle to delete
     * @return True if the vehicle was successfully deleted
     */
    fun deleteVehicle(id: Int): Boolean {
        return transaction(DatabaseFactory.db) {
            val vehicleRow = Vehicles.selectAll().where { Vehicles.id eq id }.singleOrNull()
                ?: return@transaction false
            val vehicleImageKey = vehicleRow[Vehicles.imageUrl]

            val taskRows = Tasks.selectAll().where { Tasks.vehicleId eq id }
            val allTaskImageKeys = mutableListOf<String>()

            taskRows.forEach { row ->
                val imagesList = row[Tasks.imagesJson]
                if (imagesList != null) {
                    allTaskImageKeys.addAll(imagesList)
                }
            }

            val deleted = Vehicles.deleteWhere { Vehicles.id eq id } > 0

            if (deleted) {
                if (!vehicleImageKey.isNullOrBlank() && !vehicleImageKey.startsWith("http")) {
                    S3Service.deleteFile(vehicleImageKey)
                }

                allTaskImageKeys.forEach { key ->
                    S3Service.deleteFile(key)
                }
            }

            deleted
        }
    }

}