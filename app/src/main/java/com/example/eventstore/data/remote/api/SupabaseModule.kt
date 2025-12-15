package com.example.eventstore.data.remote.api

import android.content.Context
import io.github.jan.supabase.SupabaseClient
import io.github.jan.supabase.createSupabaseClient
import io.github.jan.supabase.gotrue.Auth
import io.github.jan.supabase.gotrue.FlowType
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
    
    private const val SUPABASE_URL = "https://gjqrxdtapqdhholpxtfq.supabase.co"
    private const val SUPABASE_ANON_KEY = "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9.eyJpc3MiOiJzdXBhYmFzZSIsInJlZiI6ImdqcXJ4ZHRhcHFkaGhvbHB4dGZxIiwicm9sZSI6ImFub24iLCJpYXQiOjE3NjQ5NDIxNjYsImV4cCI6MjA4MDUxODE2Nn0.Oc0qS50086UbHy0K5h_EccykOYc-GyCFRo9hy-Sat90"
    
    private lateinit var _client: SupabaseClient
    
    /**
     * Initialize Supabase with Context for session persistence
     */
    fun initialize(context: Context) {
        _client = createSupabaseClient(
            supabaseUrl = SUPABASE_URL,
            supabaseKey = SUPABASE_ANON_KEY
        ) {
            install(Postgrest)
            install(Auth) {
                flowType = FlowType.PKCE
                scheme = "app"
                host = "supabase.com"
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
