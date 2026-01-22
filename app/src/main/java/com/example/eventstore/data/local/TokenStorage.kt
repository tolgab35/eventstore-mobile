package com.example.eventstore.data.local

import android.content.Context
import androidx.security.crypto.EncryptedSharedPreferences
import androidx.security.crypto.MasterKey

/**
 * Token Storage
 * 
 * JWT tokenlarını ve diğer hassas verileri EncryptedSharedPreferences kullanarak güvenli bir şekilde saklar.
 */
class TokenStorage(context: Context) {
    
    private val masterKey = MasterKey.Builder(context)
        .setKeyScheme(MasterKey.KeyScheme.AES256_GCM)
        .build()
    
    private val prefs = EncryptedSharedPreferences.create(
        context,
        "secure_prefs",
        masterKey,
        EncryptedSharedPreferences.PrefKeyEncryptionScheme.AES256_SIV,
        EncryptedSharedPreferences.PrefValueEncryptionScheme.AES256_GCM
    )
    
    /**
     * Token kaydeder
     */
    fun saveToken(token: String) {
        prefs.edit().putString(KEY_TOKEN, token).apply()
    }
    
    /**
     * Kayıtlı token'ı döner
     */
    fun getToken(): String? = prefs.getString(KEY_TOKEN, null)
    
    /**
     * Token'ı siler
     */
    fun clearToken() {
        prefs.edit().remove(KEY_TOKEN).apply()
    }
    
    companion object {
        private const val KEY_TOKEN = "jwt_token"
    }
}
