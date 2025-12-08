package com.example.eventstore.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.eventstore.domain.model.Product
import com.example.eventstore.domain.repository.ProductRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class ClubAdminViewModel(
    private val productRepository: ProductRepository
) : ViewModel() {

    private val _products = MutableStateFlow<List<Product>>(emptyList())
    val products: StateFlow<List<Product>> = _products.asStateFlow()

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
                    _isLoading.value = false
                }
            } catch (e: Exception) {
                _message.value = "Ürünler yüklenirken hata oluştu: ${e.message}"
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
                // Refresh list not strictly needed if we are observing a flow, but our repo returns a flow of list which emits once.
                // The repo implementation uses .decodeList() and emits. It's not a realtime stream.
                // So we should reload.
                loadProducts(clubId)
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
