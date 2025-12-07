package com.example.eventstore.data.remote.dto

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

/**
 * Order DTO
 * Supabase orders tablosuna karşılık gelir
 */
@Serializable
data class OrderDto(
    @SerialName("id")
    val id: String? = null,
    
    @SerialName("user_id")
    val userId: String,
    
    @SerialName("total_amount")
    val totalAmount: Double,
    
    @SerialName("status")
    val status: String = "completed",
    
    @SerialName("created_at")
    val createdAt: String? = null
)

/**
 * Order Item DTO
 * Supabase order_items tablosuna karşılık gelir
 */
@Serializable
data class OrderItemDto(
    @SerialName("id")
    val id: String? = null,
    
    @SerialName("order_id")
    val orderId: String,
    
    @SerialName("product_id")
    val productId: String? = null,
    
    @SerialName("event_id")
    val eventId: String? = null,
    
    @SerialName("quantity")
    val quantity: Int = 1,
    
    @SerialName("price")
    val price: Double,
    
    @SerialName("created_at")
    val createdAt: String? = null,
    
    @SerialName("products")
    val product: ProductDto? = null
) {
    fun toPurchasedProduct(): com.example.eventstore.domain.model.PurchasedProduct? {
        if (product == null) return null
        return com.example.eventstore.domain.model.PurchasedProduct(
            id = product.id ?: productId ?: "",
            name = product.name,
            price = price,
            imageUrl = product.imageUrl,
            purchaseDate = createdAt,
            quantity = quantity
        )
    }
}
