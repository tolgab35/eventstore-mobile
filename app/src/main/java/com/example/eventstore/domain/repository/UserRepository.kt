package com.example.eventstore.domain.repository

import com.example.eventstore.domain.model.UserProfile
import kotlinx.coroutines.flow.Flow

interface UserRepository {
    suspend fun getAllUsers(): Flow<List<UserProfile>>
}
