package com.example.eventstore

import android.app.Application
import com.example.eventstore.data.remote.api.SupabaseModule
import com.example.eventstore.di.appModule
import org.koin.android.ext.koin.androidContext
import org.koin.android.ext.koin.androidLogger
import org.koin.core.context.startKoin
import org.koin.core.logger.Level

/**
 * EventStore Application
 * 
 * Uygulama başlangıcında Supabase ve Koin dependency injection'ı başlatır
 */
class EventStoreApplication : Application() {
    
    override fun onCreate() {
        super.onCreate()
        
        // Supabase'i başlat (session persistence için)
        SupabaseModule.initialize(this)
        
        // Koin'i başlat
        startKoin {
            // Android context'i ekle
            androidContext(this@EventStoreApplication)
            
            // Logger seviyesi (production'da NONE yapılabilir)
            androidLogger(Level.ERROR)
            
            // Modülleri yükle
            modules(appModule)
        }
    }
}
