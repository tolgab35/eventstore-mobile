package com.example.eventstore.domain.model

data class PurchasedProduct(
    val id: String,
    val name: String,
    val price: Double,
    val imageUrl: String?,
    val purchaseDate: String?,
    val quantity: Int
)
