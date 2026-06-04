package com.dnyzhnyk.models.maintenance

import kotlinx.serialization.Serializable

/**
 * Request body for creating a new maintenance category
 */
@Serializable
data class CreateCategoryRequest(val name: String)