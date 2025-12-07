package com.example.eventstore.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.eventstore.data.remote.dto.OrderItemDto
import com.example.eventstore.domain.repository.OrderRepository
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.launch

class OrderViewModel(
    private val orderRepository: OrderRepository
) : ViewModel() {

    private val _orderEvent = Channel<OrderEvent>()
    val orderEvent = _orderEvent.receiveAsFlow()

    fun placeOrder(userId: String, items: List<OrderItemDto>, totalAmount: Double) {
        viewModelScope.launch {
            _orderEvent.send(OrderEvent.Loading)
            val result = orderRepository.createOrder(userId, items, totalAmount)
            result.onSuccess {
                _orderEvent.send(OrderEvent.Success("Sipariş başarıyla oluşturuldu!"))
            }.onFailure { e ->
                _orderEvent.send(OrderEvent.Error(e.message ?: "Bir hata oluştu"))
            }
        }
    }
}

sealed class OrderEvent {
    object Loading : OrderEvent()
    data class Success(val message: String) : OrderEvent()
    data class Error(val message: String) : OrderEvent()
}
