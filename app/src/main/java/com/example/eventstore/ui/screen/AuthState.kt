package com.example.eventstore.ui.screen

import com.example.eventstore.domain.model.UserRole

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
    val userFullName: String? = null,
    val managedClubId: String? = null,
    val errorMessage: String? = null
)

