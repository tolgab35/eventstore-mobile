package com.example.eventstore.ui.viewmodel

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.eventstore.domain.model.Club
import com.example.eventstore.domain.model.Event
import com.example.eventstore.domain.model.Product
import com.example.eventstore.domain.repository.ClubRepository
import com.example.eventstore.domain.repository.EventRepository
import com.example.eventstore.domain.repository.ProductRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

/**
 * ClubDetailViewModel
 * Kulüp detayı, ürünler ve etkinlikler için ViewModel
 */
class ClubDetailViewModel(
    private val clubRepository: ClubRepository,
    private val productRepository: ProductRepository,
    private val eventRepository: EventRepository
) : ViewModel() {
    
    companion object {
        private const val TAG = "ClubDetailViewModel"
    }
    
    private val _club = MutableStateFlow<Club?>(null)
    val club: StateFlow<Club?> = _club.asStateFlow()
    
    private val _products = MutableStateFlow<List<Product>>(emptyList())
    val products: StateFlow<List<Product>> = _products.asStateFlow()
    
    private val _events = MutableStateFlow<List<Event>>(emptyList())
    val events: StateFlow<List<Event>> = _events.asStateFlow()
    
    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()
    
    private val _errorMessage = MutableStateFlow<String?>(null)
    val errorMessage: StateFlow<String?> = _errorMessage.asStateFlow()
    
    /**
     * Kulüp detayını ve ilgili verileri yükler
     */
    fun loadClubDetails(clubId: String) {
        viewModelScope.launch {
            try {
                Log.d(TAG, "🔍 Loading club details for ID: $clubId")
                _isLoading.value = true
                _errorMessage.value = null
                
                // Kulüp bilgisini yükle
                val clubData = clubRepository.getClubById(clubId)
                _club.value = clubData
                
                if (clubData == null) {
                    _errorMessage.value = "Kulüp bulunamadı"
                    _isLoading.value = false
                    return@launch
                }
                
                // Ürünleri yükle
                productRepository.getProductsByClubId(clubId).collect { productList ->
                    _products.value = productList
                    Log.d(TAG, "✅ Loaded ${productList.size} products")
                }
                
                // Etkinlikleri yükle
                eventRepository.getEventsByClubId(clubId).collect { eventList ->
                    _events.value = eventList
                    Log.d(TAG, "✅ Loaded ${eventList.size} events")
                }
                
            } catch (e: Exception) {
                Log.e(TAG, "❌ Error loading club details: ${e.message}", e)
                _errorMessage.value = "Veriler yüklenirken hata oluştu: ${e.message}"
            } finally {
                _isLoading.value = false
            }
        }
    }
    
    /**
     * Hata mesajını temizler
     */
    fun clearError() {
        _errorMessage.value = null
    }
}
