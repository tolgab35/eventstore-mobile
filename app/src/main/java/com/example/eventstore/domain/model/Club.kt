package com.example.eventstore.domain.model

/**
 * Club Domain Model
 */
data class Club(
    val id: String,
    val name: String,
    val description: String,
    val logoUrl: String? = null,
    val createdAt: String? = null
)
