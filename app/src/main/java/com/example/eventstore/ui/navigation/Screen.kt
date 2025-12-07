package com.example.eventstore.ui.navigation

/**
 * Navigation Screen Routes
 * 
 * Sealed class yapısında tanımlanmış ekran rotaları
 * Type-safe navigation için kullanılır
 */
sealed class Screen(val route: String) {
    /**
     * Splash Screen - Uygulama açılış ekranı
     */
    data object Splash : Screen("splash")
    
    /**
     * Login Screen - Giriş ekranı
     */
    data object Login : Screen("login")
    
    /**
     * Register Screen - Kayıt ekranı
     */
    data object Register : Screen("register")
    
    /**
     * Main Screen - Ana ekran (Bottom Navigation ile Home ve Profile)
     */
    data object Main : Screen("main")
    
    /**
     * Student Home Screen - Öğrenci ana ekranı
     */
    data object StudentHome : Screen("student_home")
    
    /**
     * Club Admin Screen - Kulüp yöneticisi ekranı
     */
    data object ClubAdmin : Screen("club_admin")
    
    /**
     * Admin Screen - Sistem yöneticisi ekranı
     */
    data object Admin : Screen("admin")
    
    /**
     * Events Screen - Etkinlikler listesi
     */
    data object Events : Screen("events")
    
    /**
     * Event Detail Screen - Etkinlik detay ekranı
     * @param eventId Etkinlik ID'si
     */
    data class EventDetail(val eventId: String) : Screen("event_detail/{eventId}") {
        companion object {
            const val route = "event_detail/{eventId}"
            fun createRoute(eventId: String) = "event_detail/$eventId"
        }
    }
}
