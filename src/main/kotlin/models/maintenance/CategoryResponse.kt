package com.dnyzhnyk.models.maintenance

import kotlinx.serialization.Serializable

/**
 * Response structure representing a maintenance category
 */
@Serializable
data class CategoryResponse(val id: Int, val name: String)