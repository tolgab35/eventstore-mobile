package com.example.eventstore.ui.navigation

import androidx.compose.runtime.Composable
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable

/**
 * Navigation Graph
 * Uygulama navigasyonunu tanımlar
 */
@Composable
fun NavGraph(
    navController: NavHostController,
    startDestination: String = Screen.Home.route
) {
    NavHost(
        navController = navController,
        startDestination = startDestination
    ) {
        composable(Screen.Home.route) {
            // TODO: Home Screen Composable
        }
        
        composable(Screen.EventDetail.route) {
            // TODO: Event Detail Screen Composable
        }
        
        composable(Screen.QRScanner.route) {
            // TODO: QR Scanner Screen Composable
        }
        
        composable(Screen.Profile.route) {
            // TODO: Profile Screen Composable
        }
    }
}

/**
 * Screen Routes
 */
sealed class Screen(val route: String) {
    object Home : Screen("home")
    object EventDetail : Screen("event_detail/{eventId}") {
        fun createRoute(eventId: String) = "event_detail/$eventId"
    }
    object QRScanner : Screen("qr_scanner")
    object Profile : Screen("profile")
}
