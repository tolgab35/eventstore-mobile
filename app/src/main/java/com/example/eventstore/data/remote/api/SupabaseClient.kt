package com.example.eventstore.data.remote.api

import io.github.jan.supabase.createSupabaseClient
import io.github.jan.supabase.gotrue.Auth
import io.github.jan.supabase.postgrest.Postgrest
import io.github.jan.supabase.storage.Storage

/**
 * Supabase Client Configuration
 * 
 * TODO: Supabase URL ve ANON KEY'i buraya ekleyin
 * Supabase Dashboard -> Settings -> API'den alabilirsiniz
 */
object SupabaseClient {
    
    private const val SUPABASE_URL = "https://gjqrxdtapqdhholpxtfq.supabase.co"
    private const val SUPABASE_ANON_KEY = "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9.eyJpc3MiOiJzdXBhYmFzZSIsInJlZiI6ImdqcXJ4ZHRhcHFkaGhvbHB4dGZxIiwicm9sZSI6ImFub24iLCJpYXQiOjE3NjQ5NDIxNjYsImV4cCI6MjA4MDUxODE2Nn0.Oc0qS50086UbHy0K5h_EccykOYc-GyCFRo9hy-Sat90"
    
    val client = createSupabaseClient(
        supabaseUrl = SUPABASE_URL,
        supabaseKey = SUPABASE_ANON_KEY
    ) {
        install(Auth)
        install(Postgrest)
        install(Storage)
    }
}
