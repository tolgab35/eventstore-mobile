package com.example.eventstore.data.remote.dto

import com.example.eventstore.domain.model.Ticket
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

/**
 * Ticket DTO
 * Supabase tickets tablosuna karşılık gelir
 * QR kod için id kullanılacak
 */
@Serializable
data class TicketDto(
    @SerialName("id")
    val id: String? = null,
    
    @SerialName("event_id")
    val eventId: String,
    
    @SerialName("user_id")
    val userId: String,
    
    @SerialName("is_used")
    val isUsed: Boolean = false,
    
    @SerialName("purchase_date")
    val purchaseDate: String? = null,
    
    @SerialName("events")
    val event: EventDto? = null
) {
    fun toDomain(): Ticket {
         return Ticket(
             id = id ?: "",
             eventId = eventId,
             userId = userId,
             isUsed = isUsed,
             purchaseDate = purchaseDate,
             eventTitle = event?.title,
             eventClubId = event?.clubId,
             eventClubName = event?.club?.name,
             eventDate = event?.date,
             eventLocation = event?.location,
             eventImageUrl = event?.imageUrl
         )
    }
}
