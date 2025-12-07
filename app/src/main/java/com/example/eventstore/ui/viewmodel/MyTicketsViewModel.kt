package com.example.eventstore.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.eventstore.domain.model.Ticket
import com.example.eventstore.domain.repository.TicketRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class MyTicketsViewModel(
    private val ticketRepository: TicketRepository
) : ViewModel() {
    
    private val _tickets = MutableStateFlow<List<Ticket>>(emptyList())
    val tickets: StateFlow<List<Ticket>> = _tickets.asStateFlow()
    
    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()
    
    fun loadTickets(userId: String) {
        viewModelScope.launch {
            _isLoading.value = true
            ticketRepository.getMyTickets(userId).collect { ticketList ->
                _tickets.value = ticketList
                _isLoading.value = false
            }
        }
    }
}
