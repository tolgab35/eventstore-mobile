package com.example.eventstore.ui.navigation

import androidx.compose.runtime.Composable
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable

/**
 * Navigation Graph (Legacy - Not Currently Used)
 * 
 * This file is kept for reference but is not currently being used.
 * The main navigation is handled by AppNavigation.kt
 * 
 * @see AppNavigation
 */
@Composable
fun NavGraph(
    navController: NavHostController,
    startDestination: String = Screen.StudentHome.route
) {
    NavHost(
        navController = navController,
        startDestination = startDestination
    ) {
        composable(Screen.StudentHome.route) {
            // TODO: Home Screen Composable
        }
        
        composable(Screen.EventDetail.route) {
            // TODO: Event Detail Screen Composable
        }
        
        composable(Screen.Events.route) {
            // TODO: Events List Screen Composable
        }
    }
}
