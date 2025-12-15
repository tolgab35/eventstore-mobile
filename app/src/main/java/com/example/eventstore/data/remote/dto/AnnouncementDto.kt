package com.example.eventstore.data.remote.dto

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class AnnouncementDto(
    @SerialName("id")
    val id: String? = null,
    
    @SerialName("club_id")
    val clubId: String,
    
    @SerialName("title")
    val title: String,
    
    @SerialName("content")
    val content: String,
    
    @SerialName("created_at")
    val createdAt: String? = null,
    
    @SerialName("clubs")
    val club: ClubDto? = null

)