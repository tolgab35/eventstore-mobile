package com.example.eventstore.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.eventstore.domain.model.PurchasedProduct
import com.example.eventstore.domain.model.Ticket
import com.example.eventstore.domain.repository.OrderRepository
import com.example.eventstore.domain.repository.TicketRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.launch

class PurchasesViewModel(
    private val ticketRepository: TicketRepository,
    private val orderRepository: OrderRepository
) : ViewModel() {
    
    private val _tickets = MutableStateFlow<List<Ticket>>(emptyList())
    val tickets: StateFlow<List<Ticket>> = _tickets.asStateFlow()
    
    private val _purchasedProducts = MutableStateFlow<List<PurchasedProduct>>(emptyList())
    val purchasedProducts: StateFlow<List<PurchasedProduct>> = _purchasedProducts.asStateFlow()
    
    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()
    
    fun loadData(userId: String) {
        viewModelScope.launch {
            _isLoading.value = true
            
            // Load Tickets
            launch {
                ticketRepository.getMyTickets(userId).collect { ticketList ->
                    _tickets.value = ticketList
                }
            }
            
            // Load Purchased Products
            launch {
                orderRepository.getPurchasedProducts(userId).collect { productList ->
                    _purchasedProducts.value = productList
                }
            }

            // Simple loading logic: wait a bit or handle individually. 
            // For now, we assume streams will emit quickly.
             _isLoading.value = false
        }
    }
}
