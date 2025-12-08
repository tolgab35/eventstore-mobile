package com.example.eventstore.domain.model

/**
 * Event Domain Model
 */
data class Event(
    val id: String,
    val clubId: String,
    val title: String,
    val description: String,
    val date: String,
    val location: String,
    val ticketPrice: Double,
    val imageUrl: String? = null,
    val createdAt: String? = null
)

