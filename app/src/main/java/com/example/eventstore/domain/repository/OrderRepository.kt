package com.example.eventstore.domain.repository

import com.example.eventstore.data.remote.dto.OrderItemDto
import com.example.eventstore.domain.model.Order

interface OrderRepository {
    suspend fun createOrder(
        userId: String, 
        items: List<OrderItemDto>, 
        totalAmount: Double
    ): Result<Order>
    
    suspend fun getPurchasedProducts(userId: String): kotlinx.coroutines.flow.Flow<List<com.example.eventstore.domain.model.PurchasedProduct>>
}
