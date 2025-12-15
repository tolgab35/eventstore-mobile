package com.example.eventstore.data.repository

import com.example.eventstore.data.remote.api.SupabaseModule
import com.example.eventstore.data.remote.dto.AnnouncementDto
import com.example.eventstore.domain.model.Announcement
import com.example.eventstore.domain.repository.AnnouncementRepository
import io.github.jan.supabase.postgrest.from
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow

import io.github.jan.supabase.postgrest.query.Columns

class AnnouncementRepositoryImpl : AnnouncementRepository {

    private val supabase = SupabaseModule.client

    override suspend fun getAnnouncements(): Flow<List<Announcement>> = flow {
        try {
            val announcements = supabase.from(SupabaseModule.Tables.ANNOUNCEMENTS)
                .select(columns = Columns.raw("*, clubs(name)"))
                .decodeList<AnnouncementDto>()
            emit(announcements.map { it.toDomain() })
        } catch (e: Exception) {
            e.printStackTrace()
            emit(emptyList())
        }
    }

    override suspend fun getAnnouncementsByClub(clubId: String): Flow<List<Announcement>> = flow {
        try {
            val announcements = supabase.from(SupabaseModule.Tables.ANNOUNCEMENTS)
                .select(columns = Columns.raw("*, clubs(name)")) {
                    filter {
                        eq("club_id", clubId)
                    }
                }
                .decodeList<AnnouncementDto>()
            emit(announcements.map { it.toDomain() })
        } catch (e: Exception) {
            e.printStackTrace()
            emit(emptyList())
        }
    }

    override suspend fun createAnnouncement(clubId: String, title: String, content: String): Result<Announcement> {
        return try {
            val dto = AnnouncementDto(
                clubId = clubId,
                title = title,
                content = content
            )
            val created = supabase.from(SupabaseModule.Tables.ANNOUNCEMENTS)
                .insert(dto) {
                    select(columns = Columns.raw("*, clubs(name)"))
                }
                .decodeSingle<AnnouncementDto>()
            Result.success(created.toDomain())
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun deleteAnnouncement(announcementId: String): Result<Unit> {
        return try {
            supabase.from(SupabaseModule.Tables.ANNOUNCEMENTS)
                .delete {
                    filter {
                        eq("id", announcementId)
                    }
                }
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    private fun AnnouncementDto.toDomain() = Announcement(
        id = id ?: "",
        clubId = clubId,
        title = title,
        content = content,
        createdAt = createdAt,
        clubName = club?.name
    )
}
