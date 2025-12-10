package com.example.eventstore.domain.model

/**
 * Ticket Domain Model
 * QR kod için id kullanılır
 */
data class Ticket(
    val id: String,
    val eventId: String,
    val userId: String,
    val isUsed: Boolean = false,
    val purchaseDate: String? = null,
    // Joined Event Details
    val eventTitle: String? = null,
    val eventClubId: String? = null,
    val eventClubName: String? = null,
    val eventDate: String? = null,
    val eventLocation: String? = null,
    val eventImageUrl: String? = null
)
