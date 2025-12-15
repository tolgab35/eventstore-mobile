package com.example.eventstore.domain.model

data class Announcement(
    val id: String,
    val clubId: String,
    val title: String,
    val content: String,
    val createdAt: String? = null,
    val clubName: String? = null
)
