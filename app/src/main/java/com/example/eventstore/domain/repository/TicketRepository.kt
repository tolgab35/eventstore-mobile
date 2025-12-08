package com.example.eventstore.domain.repository

import com.example.eventstore.domain.model.Ticket
import kotlinx.coroutines.flow.Flow

interface TicketRepository {
    suspend fun getMyTickets(userId: String): Flow<List<Ticket>>
    suspend fun getTicketById(ticketId: String): Ticket?
    suspend fun markTicketAsUsed(ticketId: String): Result<Unit>
}
