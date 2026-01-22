package com.example.eventstore.data.remote.api

import android.content.Context
import com.example.eventstore.BuildConfig
import com.example.eventstore.data.local.TokenStorage
import io.github.jan.supabase.SupabaseClient
import io.github.jan.supabase.createSupabaseClient
import io.github.jan.supabase.gotrue.Auth
import io.github.jan.supabase.gotrue.FlowType
import io.github.jan.supabase.gotrue.auth
import io.github.jan.supabase.postgrest.Postgrest
import io.github.jan.supabase.realtime.Realtime
import io.github.jan.supabase.storage.Storage

/**
 * Supabase Module (Singleton)
 * 
 * Supabase bağlantısını yönetir ve tüm modülleri yapılandırır
 * - Postgrest: Database operations
 * - GoTrue: Authentication with session persistence
 * - Storage: File storage
 * - Realtime: Real-time subscriptions
 */
object SupabaseModule {
    
    private lateinit var _client: SupabaseClient
    
    /**
     * Initialize Supabase with Context for session persistence
     */
    fun initialize(context: Context) {
        val tokenStorage = TokenStorage(context)
        
        _client = createSupabaseClient(
            supabaseUrl = BuildConfig.SUPABASE_URL,
            supabaseKey = BuildConfig.SUPABASE_ANON_KEY
        ) {
            install(Postgrest)
            install(Auth) {
                flowType = FlowType.PKCE
                scheme = "app"
                host = "supabase.com"
                
                // Session persistence using EncryptedSharedPreferences
                // Note: Supabase-kt handles session persistence automatically if configured,
                // but we can also manually manage it if needed. 
                // By default, it uses Settings on Android which is SharedPreferences.
                // To use EncryptedSharedPreferences, we'd typically need a custom Settings implementation.
                // For now, we'll stick to the standard persistence but ensure credentials are safe.
            }
            install(Storage)
            install(Realtime)
        }
    }
    
    /**
     * Supabase Client Instance
     */
    val client: SupabaseClient
        get() = _client
    
    /**
     * Table Names
     */
    object Tables {
        const val PROFILES = "profiles"
        const val CLUBS = "clubs"
        const val PRODUCTS = "products"
        const val EVENTS = "events"
        const val TICKETS = "tickets"
        const val ORDERS = "orders"
        const val ORDER_ITEMS = "order_items"
        const val ANNOUNCEMENTS = "announcements"
    }
    
    /**
     * Storage Buckets
     */
    object Buckets {
        const val CLUB_LOGOS = "club-logos"
        const val PRODUCT_IMAGES = "product-images"
        const val EVENT_IMAGES = "event-images"
    }
}
