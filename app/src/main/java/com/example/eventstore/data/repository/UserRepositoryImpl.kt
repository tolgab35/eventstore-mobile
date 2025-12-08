package com.example.eventstore.data.repository

import com.example.eventstore.data.remote.api.SupabaseModule
import com.example.eventstore.domain.model.UserProfile
import com.example.eventstore.domain.model.UserRole
import com.example.eventstore.domain.repository.UserRepository
import io.github.jan.supabase.postgrest.from
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

class UserRepositoryImpl : UserRepository {
    
    private val supabase = SupabaseModule.client

    override suspend fun getAllUsers(): Flow<List<UserProfile>> = flow {
        try {
            val profiles = supabase.from(SupabaseModule.Tables.PROFILES)
                .select()
                .decodeList<ProfileDto>()
            
            emit(profiles.map { it.toDomain() })
        } catch (e: Exception) {
            e.printStackTrace()
            emit(emptyList())
        }
    }

    @Serializable
    private data class ProfileDto(
        val id: String,
        val role: String,
        @SerialName("full_name")
        val fullName: String? = null,
        @SerialName("managed_club_id")
        val managedClubId: String? = null,
        @SerialName("created_at")
        val createdAt: String? = null
    ) {
        fun toDomain(): UserProfile {
            return UserProfile(
                id = id,
                fullName = fullName ?: "İsimsiz Kullanıcı",
                role = UserRole.fromString(role) ?: UserRole.STUDENT,
                managedClubId = managedClubId,
                createdAt = createdAt
            )
        }
    }
}
