package com.example.eventstore.data.remote.dto

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

/**
 * User Role Enum
 */
enum class UserRole {
    @SerialName("admin")
    ADMIN,
    
    @SerialName("club_admin")
    CLUB_ADMIN,
    
    @SerialName("student")
    STUDENT
}

/**
 * User Profile DTO
 * Supabase profiles tablosuna karşılık gelir
 */
@Serializable
data class UserProfileDto(
    @SerialName("id")
    val id: String,
    
    @SerialName("full_name")
    val fullName: String,
    
    @SerialName("role")
    val role: String = "student",
    
    @SerialName("managed_club_id")
    val managedClubId: String? = null,
    
    @SerialName("created_at")
    val createdAt: String? = null
)
