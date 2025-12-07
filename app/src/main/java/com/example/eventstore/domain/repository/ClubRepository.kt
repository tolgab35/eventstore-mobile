package com.example.eventstore.domain.repository

import com.example.eventstore.domain.model.Club
import kotlinx.coroutines.flow.Flow

/**
 * Repository Interface for Club operations
 * Data layer'dan domain layer'ı soyutlar
 */
interface ClubRepository {
    
    suspend fun getClubs(): Flow<List<Club>>
    
    suspend fun getClubById(id: String): Club?
    
    suspend fun createClub(club: Club): Result<Club>
    
    suspend fun updateClub(club: Club): Result<Club>
    
    suspend fun deleteClub(id: String): Result<Unit>
}
