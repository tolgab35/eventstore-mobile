package com.example.eventstore.data.repository

import com.example.eventstore.data.remote.api.SupabaseModule
import com.example.eventstore.data.remote.dto.TicketDto
import com.example.eventstore.domain.model.Ticket
import com.example.eventstore.domain.repository.TicketRepository
import io.github.jan.supabase.postgrest.from
import io.github.jan.supabase.postgrest.query.Columns
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow

class TicketRepositoryImpl : TicketRepository {
    
    private val supabase = SupabaseModule.client
    
    override suspend fun getMyTickets(userId: String): Flow<List<Ticket>> = flow {
        try {
            val tickets = supabase.from(SupabaseModule.Tables.TICKETS)
                .select(columns = Columns.raw("*, events(*, clubs(*))")) {
                    filter {
                        eq("user_id", userId)
                    }
                }
                .decodeList<TicketDto>()
            
            emit(tickets.map { it.toDomain() })
        } catch (e: Exception) {
            e.printStackTrace()
            emit(emptyList()) // Emit empty list on error for now
        }
    }

    override suspend fun getTicketById(ticketId: String): Ticket? {
        return try {
            val ticket = supabase.from(SupabaseModule.Tables.TICKETS)
                .select(columns = Columns.raw("*, events(*, clubs(*))")) {
                    filter {
                        eq("id", ticketId)
                    }
                }
                .decodeSingleOrNull<TicketDto>()
            
            ticket?.toDomain()
        } catch (e: Exception) {
            e.printStackTrace()
            null
        }
    }

    override suspend fun markTicketAsUsed(ticketId: String): Result<Unit> {
        return try {
            supabase.from(SupabaseModule.Tables.TICKETS)
                .update({
                    set("is_used", true)
                }) {
                    filter {
                        eq("id", ticketId)
                    }
                }
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}
