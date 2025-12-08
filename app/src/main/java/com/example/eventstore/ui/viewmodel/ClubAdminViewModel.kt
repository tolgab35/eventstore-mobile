package com.example.eventstore.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.eventstore.domain.model.Product
import com.example.eventstore.domain.repository.ProductRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

import com.example.eventstore.domain.model.Event
import com.example.eventstore.domain.repository.EventRepository

class ClubAdminViewModel(
    private val productRepository: ProductRepository,
    private val eventRepository: EventRepository
) : ViewModel() {

    private val _products = MutableStateFlow<List<Product>>(emptyList())
    val products: StateFlow<List<Product>> = _products.asStateFlow()

    private val _events = MutableStateFlow<List<Event>>(emptyList())
    val events: StateFlow<List<Event>> = _events.asStateFlow()

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()

    private val _message = MutableStateFlow<String?>(null)
    val message: StateFlow<String?> = _message.asStateFlow()

    fun loadProducts(clubId: String) {
        viewModelScope.launch {
            _isLoading.value = true
            try {
                productRepository.getProductsByClubId(clubId).collect {
                    _products.value = it
                }
            } catch (e: Exception) {
                _message.value = "Ürünler yüklenirken hata oluştu: ${e.message}"
            } finally {
                _isLoading.value = false
            }
        }
    }

    fun loadEvents(clubId: String) {
        viewModelScope.launch {
            _isLoading.value = true
            try {
                eventRepository.getEventsByClubId(clubId).collect {
                    _events.value = it
                }
            } catch (e: Exception) {
                _message.value = "Etkinlikler yüklenirken hata oluştu: ${e.message}"
            } finally {
                _isLoading.value = false
            }
        }
    }

    fun addProduct(clubId: String, name: String, price: Double, imageUrl: String?) {
        viewModelScope.launch {
            _isLoading.value = true
            val newProduct = Product(
                id = "", // Will be null in DTO to allow DB generation
                clubId = clubId,
                name = name,
                price = price,
                imageUrl = imageUrl,
                isActive = true
            )
            val result = productRepository.createProduct(newProduct)
            if (result.isSuccess) {
                _message.value = "Ürün başarıyla eklendi"
                loadProducts(clubId)
            } else {
                _message.value = "Hata: ${result.exceptionOrNull()?.message}"
            }
            _isLoading.value = false
        }
    }

    fun addEvent(
        clubId: String,
        title: String,
        description: String,
        date: String,
        location: String,
        ticketPrice: Double
    ) {
        viewModelScope.launch {
            _isLoading.value = true
            val newEvent = Event(
                id = "", // Supabase will generate
                clubId = clubId,
                title = title,
                description = description,
                date = date,
                location = location,
                ticketPrice = ticketPrice
            )
            val result = eventRepository.createEvent(newEvent)
            if (result.isSuccess) {
                _message.value = "Etkinlik başarıyla oluşturuldu"
                loadEvents(clubId)
            } else {
                _message.value = "Hata: ${result.exceptionOrNull()?.message}"
            }
            _isLoading.value = false
        }
    }

    fun clearMessage() {
        _message.value = null
    }
}
