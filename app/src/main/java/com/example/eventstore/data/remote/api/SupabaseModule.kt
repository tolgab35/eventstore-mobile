package com.example.eventstore.data.remote.api

import io.github.jan.supabase.SupabaseClient
import io.github.jan.supabase.createSupabaseClient
import io.github.jan.supabase.gotrue.Auth
import io.github.jan.supabase.postgrest.Postgrest
import io.github.jan.supabase.realtime.Realtime
import io.github.jan.supabase.storage.Storage

/**
 * Supabase Module (Singleton)
 * 
 * Supabase bağlantısını yönetir ve tüm modülleri yapılandırır
 * - Postgrest: Database operations
 * - GoTrue: Authentication
 * - Storage: File storage
 * - Realtime: Real-time subscriptions
 */
object SupabaseModule {
    
    private const val SUPABASE_URL = "https://gjqrxdtapqdhholpxtfq.supabase.co"
    private const val SUPABASE_ANON_KEY = "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9.eyJpc3MiOiJzdXBhYmFzZSIsInJlZiI6ImdqcXJ4ZHRhcHFkaGhvbHB4dGZxIiwicm9sZSI6ImFub24iLCJpYXQiOjE3NjQ5NDIxNjYsImV4cCI6MjA4MDUxODE2Nn0.Oc0qS50086UbHy0K5h_EccykOYc-GyCFRo9hy-Sat90"
    
    /**
     * Supabase Client Instance
     */
    val client: SupabaseClient = createSupabaseClient(
        supabaseUrl = SUPABASE_URL,
        supabaseKey = SUPABASE_ANON_KEY
    ) {
        install(Postgrest)
        install(Auth)
        install(Storage)
        install(Realtime)
    }
    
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
