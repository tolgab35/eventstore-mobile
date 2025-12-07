package com.example.eventstore.ui.viewmodel

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.eventstore.data.remote.api.SupabaseModule
import com.example.eventstore.domain.model.Club
import io.github.jan.supabase.postgrest.from
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

/**
 * Club ViewModel
 * 
 * Kulüp işlemlerini yönetir
 */
class ClubViewModel : ViewModel() {
    
    companion object {
        private const val TAG = "ClubViewModel"
    }
    
    private val _clubs = MutableStateFlow<List<Club>>(emptyList())
    val clubs: StateFlow<List<Club>> = _clubs.asStateFlow()
    
    private val _selectedClub = MutableStateFlow<Club?>(null)
    val selectedClub: StateFlow<Club?> = _selectedClub.asStateFlow()
    
    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()
    
    private val _errorMessage = MutableStateFlow<String?>(null)
    val errorMessage: StateFlow<String?> = _errorMessage.asStateFlow()
    
    private val supabaseClient = SupabaseModule.client
    
    /**
     * Tüm kulüpleri yükler
     */
    fun loadClubs() {
        viewModelScope.launch {
            try {
                Log.d(TAG, "🔍 Loading clubs...")
                _isLoading.value = true
                _errorMessage.value = null
                
                val response = supabaseClient
                    .from(SupabaseModule.Tables.CLUBS)
                    .select()
                    .decodeList<ClubDto>()
                
                Log.d(TAG, "✅ Loaded ${response.size} clubs")
                
                _clubs.value = response.map { it.toDomain() }
                
            } catch (e: Exception) {
                Log.e(TAG, "❌ Error loading clubs: ${e.message}", e)
                _errorMessage.value = "Kulüpler yüklenirken hata oluştu: ${e.message}"
            } finally {
                _isLoading.value = false
            }
        }
    }
    
    /**
     * Belirli bir kulübü ID ile yükler
     */
    fun loadClubById(clubId: String) {
        viewModelScope.launch {
            try {
                Log.d(TAG, "🔍 Loading club with ID: $clubId")
                _isLoading.value = true
                _errorMessage.value = null
                
                val response = supabaseClient
                    .from(SupabaseModule.Tables.CLUBS)
                    .select {
                        filter {
                            eq("id", clubId)
                        }
                    }
                    .decodeSingle<ClubDto>()
                
                Log.d(TAG, "✅ Loaded club: ${response.name}")
                
                _selectedClub.value = response.toDomain()
                
            } catch (e: Exception) {
                Log.e(TAG, "❌ Error loading club: ${e.message}", e)
                _errorMessage.value = "Kulüp yüklenirken hata oluştu: ${e.message}"
            } finally {
                _isLoading.value = false
            }
        }
    }
    
    /**
     * Error mesajını temizler
     */
    fun clearError() {
        _errorMessage.value = null
    }
}

/**
 * Club DTO - Supabase'den gelen veri
 */
@Serializable
private data class ClubDto(
    val id: String,
    val name: String,
    val description: String? = null,
    @SerialName("logo_url")
    val logoUrl: String? = null,
    @SerialName("created_at")
    val createdAt: String? = null
) {
    fun toDomain() = Club(
        id = id,
        name = name,
        description = description ?: "",
        logoUrl = logoUrl,
        createdAt = createdAt
    )
}
