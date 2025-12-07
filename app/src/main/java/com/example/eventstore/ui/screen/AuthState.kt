package com.example.eventstore.ui.screen

/**
 * Authentication State
 * Kullanıcının authentication durumunu ve rolünü tutar
 */
data class AuthState(
    val isLoading: Boolean = false,
    val isAuthenticated: Boolean = false,
    val userId: String? = null,
    val userEmail: String? = null,
    val userRole: UserRole? = null,
    val errorMessage: String? = null
)

/**
 * User Role Enum
 * Database'deki user_role enum ile eşleşir
 */
enum class UserRole(val value: String) {
    STUDENT("student"),
    CLUB_ADMIN("club_admin"),
    ADMIN("admin");
    
    companion object {
        fun fromString(value: String): UserRole? {
            return entries.find { it.value == value }
        }
    }
}
