package com.example.eventstore.ui.screen

import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.eventstore.ui.viewmodel.AuthViewModel
import org.koin.androidx.compose.koinViewModel

/**
 * Main Screen with Bottom Navigation
 * 
 * Ana ekran - Bottom navigation bar ile Home ve Profile ekranları arasında geçiş
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MainScreen(
    onLogout: () -> Unit,
    authViewModel: AuthViewModel = koinViewModel()
) {
    val navController = rememberNavController()
    
    Scaffold(
        bottomBar = {
            // ClubSelection ekranında bottom bar gösterme
            val navBackStackEntry by navController.currentBackStackEntryAsState()
            val currentRoute = navBackStackEntry?.destination?.route
            
            if (currentRoute != "club_selection") {
                BottomNavigationBar(navController = navController)
            }
        }
    ) { paddingValues ->
        NavHost(
            navController = navController,
            startDestination = BottomNavItem.Home.route,
            modifier = Modifier.padding(paddingValues)
        ) {
            composable(BottomNavItem.Home.route) {
                StudentHomeScreen(
                    onNavigateToClubDetail = { clubId ->
                        navController.navigate("club_detail/$clubId")
                    }
                )
            }
            
            composable(BottomNavItem.Profile.route) {
                ProfileScreen(
                    authViewModel = authViewModel,
                    onLogout = onLogout,
                    onNavigateToClubSelection = {
                        navController.navigate("club_selection")
                    }
                )
            }
            
            composable("club_selection") {
                ClubSelectionScreen(
                    onClubSelected = { club ->
                        // Kulüp seçildi, rol güncelle ve geri dön
                        authViewModel.updateUserRole(
                            newRole = com.example.eventstore.domain.model.UserRole.CLUB_ADMIN,
                            managedClubId = club.id
                        ) { success ->
                            if (success) {
                                navController.popBackStack()
                            }
                        }
                    },
                    onBackPressed = {
                        navController.popBackStack()
                    }
                )
            }
            
            composable("club_detail/{clubId}") { backStackEntry ->
                val clubId = backStackEntry.arguments?.getString("clubId") ?: ""
                ClubDetailScreen(
                    clubId = clubId,
                    onBackPressed = {
                        navController.popBackStack()
                    }
                )
            }
        }
    }
}

/**
 * Bottom Navigation Bar
 */
@Composable
fun BottomNavigationBar(navController: NavHostController) {
    val items = listOf(
        BottomNavItem.Home,
        BottomNavItem.Profile
    )
    
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentDestination = navBackStackEntry?.destination
    
    NavigationBar {
        items.forEach { item ->
            NavigationBarItem(
                icon = { Icon(item.icon, contentDescription = item.title) },
                label = { Text(item.title) },
                selected = currentDestination?.hierarchy?.any { it.route == item.route } == true,
                onClick = {
                    navController.navigate(item.route) {
                        // Pop up to the start destination of the graph to
                        // avoid building up a large stack of destinations
                        popUpTo(navController.graph.findStartDestination().id) {
                            saveState = true
                        }
                        // Avoid multiple copies of the same destination when
                        // reselecting the same item
                        launchSingleTop = true
                        // Restore state when reselecting a previously selected item
                        restoreState = true
                    }
                }
            )
        }
    }
}

/**
 * Bottom Navigation Items
 */
sealed class BottomNavItem(
    val route: String,
    val title: String,
    val icon: androidx.compose.ui.graphics.vector.ImageVector
) {
    data object Home : BottomNavItem("home", "Ana Sayfa", Icons.Default.Home)
    data object Profile : BottomNavItem("profile", "Profil", Icons.Default.Person)
}
