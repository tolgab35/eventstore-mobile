package com.example.eventstore.domain.repository

import com.example.eventstore.domain.model.Announcement
import kotlinx.coroutines.flow.Flow

interface AnnouncementRepository {
    suspend fun getAnnouncements(): Flow<List<Announcement>>
    suspend fun getAnnouncementsByClub(clubId: String): Flow<List<Announcement>>
    suspend fun createAnnouncement(clubId: String, title: String, content: String): Result<Announcement>
    suspend fun deleteAnnouncement(announcementId: String): Result<Unit>
}
