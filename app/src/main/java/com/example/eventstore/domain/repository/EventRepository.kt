package com.example.eventstore.domain.repository

import com.example.eventstore.domain.model.Event
import kotlinx.coroutines.flow.Flow

/**
 * Repository Interface for Event operations
 * Data layer'dan domain layer'ı soyutlar
 */
interface EventRepository {
    
    suspend fun getEvents(): Flow<List<Event>>
    
    suspend fun getEventsByClubId(clubId: String): Flow<List<Event>>
    
    suspend fun getEventById(id: String): Event?
    
    suspend fun createEvent(event: Event): Result<Event>
    
    suspend fun updateEvent(event: Event): Result<Event>
    
    suspend fun deleteEvent(id: String): Result<Unit>
}

