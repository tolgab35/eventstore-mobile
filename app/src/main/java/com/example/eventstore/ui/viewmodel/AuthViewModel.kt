package com.example.eventstore.ui.viewmodel

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.eventstore.data.remote.api.SupabaseModule
import com.example.eventstore.domain.model.UserRole
import com.example.eventstore.ui.screen.AuthState
import io.github.jan.supabase.gotrue.auth
import io.github.jan.supabase.gotrue.providers.builtin.Email
import io.github.jan.supabase.postgrest.from
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

/**
 * Auth ViewModel
 * 
 * Supabase GoTrue kullanarak authentication işlemlerini yönetir
 * - signInWith(Email): Email ile giriş
 * - signUpWith(Email): Email ile kayıt
 * - Kullanıcının rolünü profiles tablosundan çeker
 */
class AuthViewModel : ViewModel() {
    
    companion object {
        private const val TAG = "AuthViewModel"
    }
    
    private val _authState = MutableStateFlow(AuthState())
    val authState: StateFlow<AuthState> = _authState.asStateFlow()
    
    private val supabaseClient = SupabaseModule.client
    
    init {
        // Uygulama açıldığında mevcut session'ı kontrol et
        checkCurrentSession()
    }
    
    /**
     * Mevcut session'ı kontrol eder
     */
    private fun checkCurrentSession() {
        viewModelScope.launch {
            try {
                Log.d(TAG, "🔍 Checking current session...")
                val session = supabaseClient.auth.currentSessionOrNull()
                
                if (session != null) {
                    Log.d(TAG, "✅ Session found!")
                    val userId = session.user?.id ?: run {
                        Log.e(TAG, "❌ User ID is null in session")
                        return@launch
                    }
                    val userEmail = session.user?.email ?: ""
                    
                    Log.d(TAG, "📧 User ID: $userId")
                    Log.d(TAG, "📧 User Email: $userEmail")
                    
                    // Kullanıcının profilini çek
                    Log.d(TAG, "🔍 Fetching user profile...")
                    val profile = fetchUserProfile(userId)
                    val role = UserRole.fromString(profile?.role ?: "") ?: UserRole.STUDENT
                    Log.d(TAG, "✅ User role: ${role.value}")
                    
                    _authState.value = AuthState(
                        isAuthenticated = true,
                        userId = userId,
                        userEmail = userEmail,
                        userRole = role,
                        userFullName = profile?.fullName,
                        managedClubId = profile?.managedClubId
                    )
                    Log.d(TAG, "✅ Auth state updated successfully")
                } else {
                    Log.d(TAG, "⚠️ No session found")
                    _authState.value = AuthState(isAuthenticated = false)
                }
            } catch (e: Exception) {
                Log.e(TAG, "❌ Error checking session: ${e.message}", e)
                // Session yoksa veya hata varsa, authenticated değil
                _authState.value = AuthState(isAuthenticated = false)
            }
        }
    }
    
    /**
     * Email ile giriş yapar
     * 
     * @param email Kullanıcı email
     * @param password Kullanıcı şifresi
     */
    fun signInWithEmail(email: String, password: String) {
        viewModelScope.launch {
            try {
                Log.d(TAG, "🔐 Starting sign in for: $email")
                _authState.value = _authState.value.copy(isLoading = true, errorMessage = null)
                
                // Supabase GoTrue ile giriş
                supabaseClient.auth.signInWith(Email) {
                    this.email = email
                    this.password = password
                }
                
                Log.d(TAG, "✅ Sign in successful")
                
                // Giriş başarılı, kullanıcı bilgilerini al
                val session = supabaseClient.auth.currentSessionOrNull()
                val userId = session?.user?.id ?: throw Exception("User ID not found")
                val userEmail = session.user?.email ?: ""
                
                Log.d(TAG, "📧 User ID: $userId")
                Log.d(TAG, "📧 User Email: $userEmail")
                
                // Kullanıcının profilini çek
                Log.d(TAG, "🔍 Fetching user profile...")
                val profile = fetchUserProfile(userId)
                val role = UserRole.fromString(profile?.role ?: "") ?: UserRole.STUDENT
                Log.d(TAG, "✅ User role: ${role.value}")
                
                _authState.value = AuthState(
                    isLoading = false,
                    isAuthenticated = true,
                    userId = userId,
                    userEmail = userEmail,
                    userRole = role,
                    userFullName = profile?.fullName,
                    managedClubId = profile?.managedClubId
                )
                
                Log.d(TAG, "✅ Auth state updated after sign in")
                
            } catch (e: Exception) {
                Log.e(TAG, "❌ Sign in failed: ${e.message}", e)
                _authState.value = AuthState(
                    isLoading = false,
                    isAuthenticated = false,
                    errorMessage = translateErrorMessage(e.message)
                )
            }
        }
    }
    
    /**
     * Email ile kayıt olur
     * 
     * @param email Kullanıcı email
     * @param password Kullanıcı şifresi
     * @param fullName Kullanıcının tam adı
     */
    fun signUpWithEmail(email: String, password: String, fullName: String) {
        viewModelScope.launch {
            try {
                _authState.value = _authState.value.copy(isLoading = true, errorMessage = null)
                
                // Supabase GoTrue ile kayıt
                supabaseClient.auth.signUpWith(Email) {
                    this.email = email
                    this.password = password
                }
                
                // Kayıt başarılı, kullanıcı bilgilerini al
                val session = supabaseClient.auth.currentSessionOrNull()
                val userId = session?.user?.id ?: throw Exception("User ID not found")
                val userEmail = session.user?.email ?: ""
                
                // Profiles tablosunu güncelle (full_name ekle)
                // Not: Trigger otomatik olarak profile oluşturur, biz sadece full_name'i update ediyoruz
                updateUserProfile(userId, fullName)
                
                // Kullanıcının profilini çek (default: student)
                val profile = fetchUserProfile(userId)
                val role = UserRole.fromString(profile?.role ?: "") ?: UserRole.STUDENT
                
                _authState.value = AuthState(
                    isLoading = false,
                    isAuthenticated = true,
                    userId = userId,
                    userEmail = userEmail,
                    userRole = role,
                    userFullName = fullName,
                    managedClubId = profile?.managedClubId
                )
                
            } catch (e: Exception) {
                _authState.value = AuthState(
                    isLoading = false,
                    isAuthenticated = false,
                    errorMessage = translateErrorMessage(e.message)
                )
            }
        }
    }
    
    /**
     * Çıkış yapar
     */
    suspend fun signOut() {
        try {
            Log.d(TAG, "🚪 Signing out user...")
            supabaseClient.auth.signOut()
            _authState.value = AuthState(isAuthenticated = false)
            Log.d(TAG, "✅ User signed out successfully")
        } catch (e: Exception) {
            Log.e(TAG, "❌ Sign out error: ${e.message}", e)
            _authState.value = _authState.value.copy(
                errorMessage = e.message ?: "Çıkış başarısız oldu"
            )
        }
    }
    
    /**
     * Kullanıcının profilini profiles tablosundan çeker
     */
    private suspend fun fetchUserProfile(userId: String): ProfileDto? {
        return try {
            Log.d(TAG, "🔍 Fetching profile for user: $userId")
            val response = supabaseClient
                .from(SupabaseModule.Tables.PROFILES)
                .select {
                    filter {
                        eq("id", userId)
                    }
                }
                .decodeSingle<ProfileDto>()
            
            Log.d(TAG, "✅ Profile fetched: id=${response.id}, role=${response.role}, managedClubId=${response.managedClubId}")
            response
        } catch (e: Exception) {
            Log.e(TAG, "❌ Error fetching user profile: ${e.message}", e)
            null
        }
    }
    
    /**
     * Kullanıcı profilini günceller (full_name)
     */
    private suspend fun updateUserProfile(userId: String, fullName: String) {
        try {
            supabaseClient
                .from(SupabaseModule.Tables.PROFILES)
                .update({
                    set("full_name", fullName)
                }) {
                    filter {
                        eq("id", userId)
                    }
                }
        } catch (e: Exception) {
            // Güncelleme başarısız olsa bile devam et
            println("Profile update failed: ${e.message}")
        }
    }
    
    /**
     * Kullanıcının rolünü günceller
     * 
     * @param newRole Yeni rol
     * @param managedClubId Kulüp yöneticisi olacaksa hangi kulüp (opsiyonel)
     * @param onComplete Tamamlandığında çağrılacak callback (başarılı mı?)
     */
    fun updateUserRole(newRole: UserRole, managedClubId: String? = null, onComplete: (Boolean) -> Unit) {
        viewModelScope.launch {
            try {
                Log.d(TAG, "🔄 Updating user role to: ${newRole.value}")
                if (managedClubId != null) {
                    Log.d(TAG, "   Managed Club ID: $managedClubId")
                }
                
                val userId = _authState.value.userId
                if (userId == null) {
                    Log.e(TAG, "❌ Cannot update role: User ID is null")
                    onComplete(false)
                    return@launch
                }
                
                // Supabase'de rolü ve managed_club_id'yi güncelle
                supabaseClient
                    .from(SupabaseModule.Tables.PROFILES)
                    .update({
                        set("role", newRole.toApiString())
                        // Eğer club_admin oluyorsa managed_club_id'yi set et
                        // Student oluyorsa null yap
                        if (newRole == UserRole.CLUB_ADMIN && managedClubId != null) {
                            set("managed_club_id", managedClubId)
                        } else if (newRole == UserRole.STUDENT) {
                            set("managed_club_id", null as String?)
                        }
                    }) {
                        filter {
                            eq("id", userId)
                        }
                    }
                
                Log.d(TAG, "✅ Role updated successfully in database")
                
                // Local state'i güncelle
                _authState.value = _authState.value.copy(
                    userRole = newRole,
                    managedClubId = managedClubId
                )
                Log.d(TAG, "✅ Local auth state updated - Role: ${newRole.value}, ManagedClubId: $managedClubId")
                
                onComplete(true)
                
            } catch (e: Exception) {
                Log.e(TAG, "❌ Error updating user role: ${e.message}", e)
                _authState.value = _authState.value.copy(
                    errorMessage = "Rol güncellenirken hata oluştu: ${e.message}"
                )
                onComplete(false)
            }
        }
    }
    
    /**
     * Error mesajını temizler
     */
    fun clearError() {
        _authState.value = _authState.value.copy(errorMessage = null)
    }
}

/**
 * Hata mesajlarını Türkçe'ye çevirir
 */
private fun translateErrorMessage(errorMessage: String?): String {
    return when {
        errorMessage == null -> "Bir hata oluştu"
        errorMessage.contains("Invalid login credentials", ignoreCase = true) -> "Email veya şifre hatalı"
        errorMessage.contains("Email not confirmed", ignoreCase = true) -> "Email adresinizi onaylayın"
        errorMessage.contains("User already registered", ignoreCase = true) -> "Bu email adresi zaten kayıtlı"
        errorMessage.contains("Password should be at least", ignoreCase = true) -> "Şifre en az 6 karakter olmalıdır"
        errorMessage.contains("Unable to validate email address", ignoreCase = true) -> "Geçersiz email adresi"
        errorMessage.contains("Invalid email", ignoreCase = true) -> "Geçersiz email adresi"
        errorMessage.contains("Network", ignoreCase = true) -> "İnternet bağlantısı hatası"
        errorMessage.contains("timeout", ignoreCase = true) -> "Bağlantı zaman aşımına uğradı"
        else -> errorMessage
    }
}

/**
 * Profile DTO - Sadece role çekmek için
 */
@Serializable
private data class ProfileDto(
    val id: String,
    val role: String,
    @SerialName("full_name")
    val fullName: String? = null,
    @SerialName("managed_club_id")
    val managedClubId: String? = null
)
