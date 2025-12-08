package com.example.eventstore.data.repository

import com.example.eventstore.data.remote.api.SupabaseModule
import com.example.eventstore.data.remote.dto.EventDto
import com.example.eventstore.domain.model.Event
import com.example.eventstore.domain.repository.EventRepository
import io.github.jan.supabase.postgrest.from
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow

/**
 * Repository Implementation
 * Supabase ile iletişimi sağlar
 */
class EventRepositoryImpl : EventRepository {
    
    private val supabase = SupabaseModule.client
    
    override suspend fun getEvents(): Flow<List<Event>> = flow {
        try {
            android.util.Log.d("EventRepository", "Loading all events...")
            val events = supabase.from(SupabaseModule.Tables.EVENTS)
                .select()
                .decodeList<EventDto>()
            
            android.util.Log.d("EventRepository", "Loaded ${events.size} events")
            emit(events.map { it.toDomain() })
        } catch (e: Exception) {
            android.util.Log.e("EventRepository", "Error loading events: ${e.message}", e)
            emit(emptyList())
        }
    }
    
    override suspend fun getEventsByClubId(clubId: String): Flow<List<Event>> = flow {
        try {
            android.util.Log.d("EventRepository", "Loading events for clubId: $clubId")
            val events = supabase.from(SupabaseModule.Tables.EVENTS)
                .select {
                    filter {
                        eq("club_id", clubId)
                    }
                }
                .decodeList<EventDto>()
            
            android.util.Log.d("EventRepository", "Loaded ${events.size} events for club $clubId")
            emit(events.map { it.toDomain() })
        } catch (e: Exception) {
            android.util.Log.e("EventRepository", "Error loading events for club $clubId: ${e.message}", e)
            emit(emptyList())
        }
    }

    
    override suspend fun getEventById(id: String): Event? {
        return try {
            val event = supabase.from(SupabaseModule.Tables.EVENTS)
                .select {
                    filter {
                        eq("id", id)
                    }
                }
                .decodeSingle<EventDto>()
            
            event.toDomain()
        } catch (e: Exception) {
            null
        }
    }
    
    override suspend fun createEvent(event: Event): Result<Event> {
        return try {
            val dto = event.toDto()
            val created = supabase.from(SupabaseModule.Tables.EVENTS)
                .insert(dto) {
                    select() // Correct way if supported, checking docs... wait. 
                             // The error said "Unresolved reference 'select'". 
                             // Postgrest-kt syntax is .insert(value) { select() } OR .insert(value).select().
                             // If .select() is unresolved on the result of insert(), maybe imports are missing or version mismatch.
                             // But wait, postgrest-kt has .select() as an extension? 
                             // Actually, let's just go back to previous state and maybe add { select() } block TO insert function?
                             // No, insert takes value and request builder.
                             // Let's try: .insert(dto) { select() } 
                }
                .decodeSingle<EventDto>()
            
            Result.success(created.toDomain())
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
    
    override suspend fun updateEvent(event: Event): Result<Event> {
        return try {
            val dto = event.toDto()
            val updated = supabase.from(SupabaseModule.Tables.EVENTS)
                .update(dto) {
                    filter {
                        eq("id", event.id)
                    }
                    select() 
                }
                .decodeSingle<EventDto>()
            
            Result.success(updated.toDomain())
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
    
    override suspend fun deleteEvent(id: String): Result<Unit> {
        return try {
            supabase.from(SupabaseModule.Tables.EVENTS)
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
    private fun EventDto.toDomain() = Event(
        id = id ?: "",
        clubId = clubId,
        title = title,
        description = description,
        date = date,
        location = location,
        ticketPrice = ticketPrice,
        imageUrl = imageUrl,
        createdAt = createdAt
    )
    
    private fun Event.toDto() = EventDto(
        id = if (id.isEmpty()) null else id,
        clubId = clubId,
        title = title,
        description = description,
        date = date,
        location = location,
        ticketPrice = ticketPrice,
        imageUrl = imageUrl,
        createdAt = createdAt
    )
}

