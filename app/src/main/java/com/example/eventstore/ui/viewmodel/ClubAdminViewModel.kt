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
import com.example.eventstore.domain.repository.ClubRepository
import com.example.eventstore.utils.ImageUploader
import com.example.eventstore.data.remote.api.SupabaseModule
import java.util.UUID

class ClubAdminViewModel(
    private val productRepository: ProductRepository,
    private val eventRepository: EventRepository,
    private val clubRepository: ClubRepository
) : ViewModel() {

    private val _products = MutableStateFlow<List<Product>>(emptyList())
    val products: StateFlow<List<Product>> = _products.asStateFlow()

    private val _events = MutableStateFlow<List<Event>>(emptyList())
    val events: StateFlow<List<Event>> = _events.asStateFlow()

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()

    private val _message = MutableStateFlow<String?>(null)
    val message: StateFlow<String?> = _message.asStateFlow()

    private val _clubName = MutableStateFlow<String>("")
    val clubName: StateFlow<String> = _clubName.asStateFlow()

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

    fun loadClubName(clubId: String) {
        viewModelScope.launch {
            try {
                val club = clubRepository.getClubById(clubId)
                club?.let {
                    _clubName.value = it.name
                }
            } catch (e: Exception) {
                // Sessizce hatayı yutalım veya loglayalım, kritik değil
                android.util.Log.e("ClubAdminViewModel", "Error loading club name", e)
            }
        }
    }

    fun addProduct(clubId: String, name: String, price: Double, imageBytes: ByteArray?) {
        viewModelScope.launch {
            _isLoading.value = true

            var finalImageUrl: String? = null

            if (imageBytes != null) {
                val fileName = "${System.currentTimeMillis()}_${UUID.randomUUID()}.jpg"
                val uploadResult = ImageUploader.uploadImage(
                    bucketName = SupabaseModule.Buckets.PRODUCT_IMAGES,
                    data = imageBytes,
                    fileName = fileName
                )

                if (uploadResult.isSuccess) {
                    finalImageUrl = uploadResult.getOrNull()
                } else {
                    _message.value = "Resim yüklenemedi: ${uploadResult.exceptionOrNull()?.message}"
                    _isLoading.value = false
                    return@launch
                }
            }

            val newProduct = Product(
                id = "", // Will be null in DTO to allow DB generation
                clubId = clubId,
                name = name,
                price = price,
                imageUrl = finalImageUrl,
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
        ticketPrice: Double,
        imageBytes: ByteArray?
    ) {
        viewModelScope.launch {
            _isLoading.value = true

            var finalImageUrl: String? = null
             if (imageBytes != null) {
                val fileName = "${System.currentTimeMillis()}_${UUID.randomUUID()}.jpg"
                val uploadResult = ImageUploader.uploadImage(
                    bucketName = SupabaseModule.Buckets.EVENT_IMAGES,
                    data = imageBytes,
                    fileName = fileName
                )

                if (uploadResult.isSuccess) {
                    finalImageUrl = uploadResult.getOrNull()
                } else {
                    _message.value = "Etkinlik resmi yüklenemedi: ${uploadResult.exceptionOrNull()?.message}"
                    _isLoading.value = false
                    return@launch
                }
            }

            val newEvent = Event(
                id = "", // Supabase will generate
                clubId = clubId,
                title = title,
                description = description,
                date = date,
                location = location,
                ticketPrice = ticketPrice,
                imageUrl = finalImageUrl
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
