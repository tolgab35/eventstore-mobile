package com.example.eventstore.domain.model

/**
 * User Profile Domain Model
 */
data class UserProfile(
    val id: String,
    val fullName: String,
    val role: UserRole,
    val managedClubId: String? = null,
    val createdAt: String? = null
)

/**
 * User Role
 */
enum class UserRole {
    ADMIN,
    CLUB_ADMIN,
    STUDENT;
    
    companion object {
        fun fromString(value: String): UserRole {
            return when (value.lowercase()) {
                "admin" -> ADMIN
                "club_admin" -> CLUB_ADMIN
                "student" -> STUDENT
                else -> STUDENT
            }
        }
    }
    
    fun toApiString(): String {
        return when (this) {
            ADMIN -> "admin"
            CLUB_ADMIN -> "club_admin"
            STUDENT -> "student"
        }
    }
}
