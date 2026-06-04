package com.dnyzhnyk.models.maintenance

import kotlinx.serialization.Serializable

/**
 * Represents a generic sub-item, commonly used for custom fields in tasks or templates
 * @param name Name of the item or service
 * @param quantity Optional quantity of the item
 * @param price Optional price per item
 */
@Serializable
data class AdditionalField(
    val name: String,
    val quantity: Double? = null,
    val price: Double? = null
)