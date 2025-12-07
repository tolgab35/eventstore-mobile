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
 * Database'deki user_role enum ile eşleşir
 */
enum class UserRole(val value: String) {
    ADMIN("admin"),
    CLUB_ADMIN("club_admin"),
    STUDENT("student");
    
    companion object {
        fun fromString(value: String): UserRole? {
            return when (value.lowercase()) {
                "admin" -> ADMIN
                "club_admin" -> CLUB_ADMIN
                "student" -> STUDENT
                else -> null
            }
        }
    }
    
    fun toApiString(): String = value
}
