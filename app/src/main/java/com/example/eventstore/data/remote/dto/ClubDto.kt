package com.example.eventstore.data.remote.dto

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

/**
 * Club DTO
 * Supabase clubs tablosuna karşılık gelir
 */
@Serializable
data class ClubDto(
    @SerialName("id")
    val id: String? = null,
    
    @SerialName("name")
    val name: String,
    
    @SerialName("description")
    val description: String? = null,
    
    @SerialName("logo_url")
    val logoUrl: String? = null,
    
    @SerialName("created_at")
    val createdAt: String? = null
)
