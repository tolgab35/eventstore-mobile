package com.example.eventstore.domain.usecase

import com.example.eventstore.domain.model.Event
import com.example.eventstore.domain.repository.EventRepository
import kotlinx.coroutines.flow.Flow

/**
 * Use Case for getting all events
 * İş mantığını kapsüller
 */
class GetEventsUseCase(
    private val repository: EventRepository
) {
    suspend operator fun invoke(): Flow<List<Event>> {
        return repository.getEvents()
    }
}
