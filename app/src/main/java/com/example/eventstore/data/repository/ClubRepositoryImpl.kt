package com.example.eventstore.data.repository

import com.example.eventstore.data.remote.api.SupabaseModule
import com.example.eventstore.data.remote.dto.ClubDto
import com.example.eventstore.domain.model.Club
import com.example.eventstore.domain.repository.ClubRepository
import io.github.jan.supabase.postgrest.from
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow

/**
 * Club Repository Implementation
 * Supabase clubs tablosundan veri çeker
 */
class ClubRepositoryImpl : ClubRepository {
    
    private val supabase = SupabaseModule.client
    
    override suspend fun getClubs(): Flow<List<Club>> = flow {
        try {
            val clubs = supabase.from(SupabaseModule.Tables.CLUBS)
                .select()
                .decodeList<ClubDto>()
            
            emit(clubs.map { it.toDomain() })
        } catch (e: Exception) {
            emit(emptyList())
        }
    }
    
    override suspend fun getClubById(id: String): Club? {
        return try {
            val club = supabase.from(SupabaseModule.Tables.CLUBS)
                .select {
                    filter {
                        eq("id", id)
                    }
                }
                .decodeSingle<ClubDto>()
            
            club.toDomain()
        } catch (e: Exception) {
            null
        }
    }
    
    override suspend fun createClub(club: Club): Result<Club> {
        return try {
            val dto = club.toDto()
            val created = supabase.from(SupabaseModule.Tables.CLUBS)
                .insert(dto) {
                    select()
                }
                .decodeSingle<ClubDto>()
            
            Result.success(created.toDomain())
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
    
    override suspend fun updateClub(club: Club): Result<Club> {
        return try {
            val dto = club.toDto()
            val updated = supabase.from(SupabaseModule.Tables.CLUBS)
                .update(dto) {
                    filter {
                        eq("id", club.id)
                    }
                }
                .decodeSingle<ClubDto>()
            
            Result.success(updated.toDomain())
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
    
    override suspend fun deleteClub(id: String): Result<Unit> {
        return try {
            supabase.from(SupabaseModule.Tables.CLUBS)
                .delete {
                    filter {
                        eq("id", id)
                    }
                }
            
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
    
    // Mapper functions
    private fun ClubDto.toDomain() = Club(
        id = id ?: "",
        name = name,
        description = description ?: "",
        logoUrl = logoUrl,
        createdAt = createdAt
    )
    
    private fun Club.toDto() = ClubDto(
        id = if (id.isBlank()) null else id,
        name = name,
        description = description,
        logoUrl = logoUrl,
        createdAt = createdAt
    )
}
