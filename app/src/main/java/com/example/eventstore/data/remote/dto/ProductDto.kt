package com.example.eventstore.data.remote.dto

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

/**
 * Product DTO
 * Supabase products tablosuna karşılık gelir
 */
@Serializable
data class ProductDto(
    @SerialName("id")
    val id: String? = null,
    
    @SerialName("club_id")
    val clubId: String,
    
    @SerialName("name")
    val name: String,
    
    @SerialName("price")
    val price: Double,
    
    @SerialName("image_url")
    val imageUrl: String? = null,
    
    @SerialName("is_active")
    val isActive: Boolean = true,
    
    @SerialName("created_at")
    val createdAt: String? = null
)
