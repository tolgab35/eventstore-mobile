package com.example.eventstore.domain.model

/**
 * Product Domain Model
 */
data class Product(
    val id: String,
    val clubId: String,
    val name: String,
    val price: Double,
    val imageUrl: String? = null,
    val isActive: Boolean = true,
    val createdAt: String? = null
)
