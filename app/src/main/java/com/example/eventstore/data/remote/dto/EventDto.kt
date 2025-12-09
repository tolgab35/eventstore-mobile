package com.example.eventstore.data.remote.dto

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

/**
 * Event DTO
 * Supabase events tablosuna karşılık gelir
 */
@Serializable
data class EventDto(
    @SerialName("id")
    val id: String? = null,
    
    @SerialName("club_id")
    val clubId: String,
    
    @SerialName("title")
    val title: String,
    
    @SerialName("description")
    val description: String,
    
    @SerialName("event_date")
    val date: String,
    
    @SerialName("location")
    val location: String,
    
    @SerialName("ticket_price")
    val ticketPrice: Double,

    @SerialName("image_url")
    val imageUrl: String? = null,
    
    @SerialName("created_at")
    val createdAt: String? = null,

    @SerialName("clubs")
    val club: ClubDto? = null
)

