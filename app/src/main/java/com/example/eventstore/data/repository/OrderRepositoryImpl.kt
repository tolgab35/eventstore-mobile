package com.example.eventstore.data.repository

import com.example.eventstore.data.remote.api.SupabaseModule
import com.example.eventstore.data.remote.dto.OrderDto
import com.example.eventstore.data.remote.dto.OrderItemDto
import com.example.eventstore.data.remote.dto.TicketDto
import com.example.eventstore.domain.model.Order
import com.example.eventstore.domain.model.OrderItem
import com.example.eventstore.domain.repository.OrderRepository
import io.github.jan.supabase.postgrest.from
import io.github.jan.supabase.postgrest.query.Columns
import io.github.jan.supabase.postgrest.rpc
import io.github.jan.supabase.postgrest.postgrest
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.jsonPrimitive

import kotlinx.serialization.json.Json
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.put
import kotlinx.serialization.json.encodeToJsonElement

class OrderRepositoryImpl : OrderRepository {
    
    private val supabase = SupabaseModule.client

    override suspend fun createOrder(
        userId: String, 
        items: List<OrderItemDto>, 
        totalAmount: Double
    ): Result<Order> {
        return try {
            val params = buildJsonObject {
                put("p_user_id", userId)
                put("p_total_amount", totalAmount)
                put("p_items", Json.encodeToJsonElement(items))
            }
            
            val result = supabase.postgrest.rpc(
                function = "place_order",
                parameters = params
            )
            
            val response = Json.decodeFromString<JsonObject>(result.data)
            
            val orderId = response["id"]?.jsonPrimitive?.content ?: throw Exception("Order ID returned null")
            
             // Construct domain domainItems partially since we assume success
            val domainItems = items.map { dto ->
                 OrderItem(
                     id = "", 
                     orderId = orderId,
                     productId = dto.productId,
                     eventId = dto.eventId,
                     quantity = dto.quantity,
                     price = dto.price
                 )
            }

            val domainOrder = Order(
                id = orderId,
                userId = userId,
                totalAmount = totalAmount,
                status = "completed",
                createdAt = null,
                items = domainItems
            )
            
            Result.success(domainOrder)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun getPurchasedProducts(userId: String): kotlinx.coroutines.flow.Flow<List<com.example.eventstore.domain.model.PurchasedProduct>> = kotlinx.coroutines.flow.flow {
        try {
            // Fetch order items joined with Orders (to filter by user) and Products
            // Note: PostgREST embedded resources.
            // We want order_items where order.user_id = userId AND product_id is not null
            // Supabase-kt DSL is powerful.
            
            val items = supabase.from(SupabaseModule.Tables.ORDER_ITEMS)
                .select(columns = Columns.raw("*, orders!inner(*), products(*)")) {
                    filter {
                         // Only fetch items belonging to this user
                        eq("orders.user_id", userId)
                    }
                }
                .decodeList<OrderItemDto>()
            
            val purchasedProducts = items.mapNotNull { it.toPurchasedProduct() }
            emit(purchasedProducts)
            
        } catch (e: Exception) {
            e.printStackTrace()
            emit(emptyList())
        }
    }
}
