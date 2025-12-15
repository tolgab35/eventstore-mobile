package com.example.eventstore.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.eventstore.domain.model.Club
import com.example.eventstore.domain.model.UserProfile
import com.example.eventstore.domain.repository.ClubRepository
import com.example.eventstore.domain.repository.UserRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class AdminViewModel(
    private val clubRepository: ClubRepository,
    private val userRepository: UserRepository
) : ViewModel() {

    private val _clubs = MutableStateFlow<List<Club>>(emptyList())
    val clubs: StateFlow<List<Club>> = _clubs.asStateFlow()

    private val _users = MutableStateFlow<List<UserProfile>>(emptyList())
    val users: StateFlow<List<UserProfile>> = _users.asStateFlow()

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()

    private val _message = MutableStateFlow<String?>(null)
    val message: StateFlow<String?> = _message.asStateFlow()

    init {
        loadData()
    }

    fun loadData() {
        viewModelScope.launch {
            _isLoading.value = true
            try {
                // Fetch clubs
                launch {
                    clubRepository.getClubs().collect {
                        _clubs.value = it
                    }
                }
                // Fetch users
                launch {
                    userRepository.getAllUsers().collect {
                        _users.value = it
                    }
                }
            } catch (e: Exception) {
                _message.value = "Veri yüklenirken hata: ${e.message}"
            } finally {
                _isLoading.value = false
            }
        }
    }

    fun addClub(name: String, description: String, imageBytes: ByteArray?) {
        viewModelScope.launch {
            _isLoading.value = true
            
            var finalLogoUrl: String? = null
            
            if (imageBytes != null) {
                // Upload image
                val fileName = "club_${System.currentTimeMillis()}.jpg"
                val uploadResult = com.example.eventstore.utils.ImageUploader.uploadImage(
                    bucketName = com.example.eventstore.data.remote.api.SupabaseModule.Buckets.CLUB_LOGOS,
                    data = imageBytes,
                    fileName = fileName
                )
                
                if (uploadResult.isSuccess) {
                    finalLogoUrl = uploadResult.getOrNull()
                } else {
                    _message.value = "Logo yüklenemedi: ${uploadResult.exceptionOrNull()?.message}"
                    _isLoading.value = false
                    return@launch
                }
            }
            
            val newClub = Club(
                id = "", // Supabase will generate
                name = name,
                description = description,
                logoUrl = finalLogoUrl
            )
            val result = clubRepository.createClub(newClub)
            if (result.isSuccess) {
                _message.value = "Kulüp başarıyla oluşturuldu"
                loadData() // Refresh
            } else {
                _message.value = "Hata: ${result.exceptionOrNull()?.message}"
            }
            _isLoading.value = false
        }
    }

    fun deleteClub(id: String) {
        viewModelScope.launch {
            _isLoading.value = true
            val result = clubRepository.deleteClub(id)
            if (result.isSuccess) {
                _message.value = "Kulüp silindi"
                loadData()
            } else {
                _message.value = "Silme hatası: ${result.exceptionOrNull()?.message}"
            }
            _isLoading.value = false
        }
    }

    fun clearMessage() {
        _message.value = null
    }
}
