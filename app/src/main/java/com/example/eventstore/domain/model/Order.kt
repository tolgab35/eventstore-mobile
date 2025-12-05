package com.example.eventstore.domain.model

/**
 * Order Domain Model
 */
data class Order(
    val id: String,
    val userId: String,
    val totalAmount: Double,
    val status: String = "completed",
    val createdAt: String? = null,
    val items: List<OrderItem> = emptyList()
)

/**
 * Order Item Domain Model
 */
data class OrderItem(
    val id: String,
    val orderId: String,
    val productId: String? = null,
    val eventId: String? = null,
    val quantity: Int = 1,
    val price: Double,
    val createdAt: String? = null
)
