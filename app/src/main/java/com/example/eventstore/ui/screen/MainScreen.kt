package com.example.eventstore.ui.screen

import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.Alignment
import androidx.compose.ui.unit.dp
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.statusBars
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.eventstore.ui.viewmodel.AuthViewModel
import org.koin.androidx.compose.koinViewModel
import androidx.compose.material.icons.filled.Receipt
import androidx.navigation.NavType
import androidx.navigation.navArgument

/**
 * Main Screen with Bottom Navigation
 * 
 * Ana ekran - Bottom navigation bar ile Home ve Profile ekranları arasında geçiş
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MainScreen(
    onLogout: () -> Unit,
    onNavigateToClubAdmin: () -> Unit = {},
    authViewModel: AuthViewModel = koinViewModel()
) {
    val navController = rememberNavController()
    
    val authState by authViewModel.authState.collectAsState()
    
    // Kullanıcının rolü CLUB_ADMIN'e değiştiğinde ClubAdmin ekranına yönlendir
    LaunchedEffect(authState.userRole, authState.managedClubId) {
        if (authState.userRole == com.example.eventstore.domain.model.UserRole.CLUB_ADMIN && 
            authState.managedClubId != null) {
            onNavigateToClubAdmin()
        }
    }

    Scaffold(
        bottomBar = {
            // ClubSelection ekranında bottom bar gösterme
            val navBackStackEntry by navController.currentBackStackEntryAsState()
            val currentRoute = navBackStackEntry?.destination?.route
            
            if (currentRoute != "club_selection" && currentRoute?.startsWith("payment") != true) {
                BottomNavigationBar(navController = navController)
            }
        },
        contentWindowInsets = WindowInsets(0.dp)
    ) { paddingValues ->
        NavHost(
            navController = navController,
            startDestination = BottomNavItem.Home.route,
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
        ) {
            composable(BottomNavItem.Home.route) {
                StudentHomeScreen(
                    onNavigateToClubDetail = { clubId ->
                        navController.navigate("club_detail/$clubId")
                    }
                )
            }
            
            composable(BottomNavItem.Announcements.route) {
                com.example.eventstore.ui.screen.AnnouncementsScreen()
            }
            
            composable(BottomNavItem.Tickets.route) {
                if (authState.userId != null) {
                    com.example.eventstore.ui.screen.PurchasesScreen(userId = authState.userId!!)
                } else {
                    // Fallback ekran - userId yüklenirken
                    Box(
                        modifier = Modifier.fillMaxSize(),
                        contentAlignment = Alignment.Center
                    ) {
                        CircularProgressIndicator(color = Color(0xFF08A250))
                    }
                }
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
                    },
                    onNavigateToPayment = { itemId, itemType, itemName, price ->
                        navController.navigate("payment/$itemId/$itemType/$itemName/$price")
                    },
                    onNavigateToSuccess = {
                        navController.navigate("payment_success") {
                            popUpTo("club_detail/{clubId}") { inclusive = false }
                        }
                    }
                )
            }
            
            composable(
                route = "payment/{itemId}/{itemType}/{itemName}/{price}",
                arguments = listOf(
                    navArgument("itemId") { type = NavType.StringType },
                    navArgument("itemType") { type = NavType.StringType },
                    navArgument("itemName") { type = NavType.StringType },
                    navArgument("price") { type = NavType.FloatType } // Passing as Float for simplicity in URL
                )
            ) { backStackEntry ->
                val itemId = backStackEntry.arguments?.getString("itemId") ?: ""
                val itemType = backStackEntry.arguments?.getString("itemType") ?: ""
                val itemName = backStackEntry.arguments?.getString("itemName") ?: ""
                val price = backStackEntry.arguments?.getFloat("price")?.toDouble() ?: 0.0
                
                if (authState.userId != null) {
                    PaymentScreen(
                        itemId = itemId,
                        itemType = itemType,
                        itemName = itemName,
                        price = price,
                        userId = authState.userId!!,
                        onPaymentSuccess = {
                            navController.navigate("payment_success") {
                                popUpTo("club_detail/{clubId}") { inclusive = false } // Keep club detail in stack or clear all?
                                // Better: Clear payment screen from stack
                                popUpTo("payment") { inclusive = true }
                            }
                        },
                        onBackPressed = {
                            navController.popBackStack()
                        }
                    )
                }
            }
            
            composable("payment_success") {
                PaymentSuccessScreen(
                    onNavigateToPurchases = {
                        navController.navigate(BottomNavItem.Tickets.route) {
                             popUpTo(navController.graph.findStartDestination().id) {
                                saveState = true
                            }
                            launchSingleTop = true
                            restoreState = true
                        }
                    },
                    onNavigateToHome = {
                        navController.navigate(BottomNavItem.Home.route) {
                            popUpTo(navController.graph.findStartDestination().id) {
                                inclusive = false 
                            }
                            launchSingleTop = true
                        }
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
        BottomNavItem.Announcements,
        BottomNavItem.Tickets,
        BottomNavItem.Profile
    )
    
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentDestination = navBackStackEntry?.destination
    val currentRoute = currentDestination?.route
    
    NavigationBar(
        containerColor = Color(0xFFFEFEFE),
        modifier = Modifier.shadow(4.dp),
        windowInsets = WindowInsets.navigationBars
    ) {
        items.forEach { item ->
            // Kulüp detay ekranı home grubuna ait, o yüzden home seçili olmalı
            val isSelected = when (item.route) {
                "home" -> {
                    currentDestination?.hierarchy?.any { it.route == item.route } == true ||
                    currentRoute?.startsWith("club_detail") == true
                }
                else -> {
                    currentDestination?.hierarchy?.any { it.route == item.route } == true
                }
            }
            
            NavigationBarItem(
                icon = { 
                    Icon(
                        item.icon, 
                        contentDescription = item.title,
                        modifier = Modifier.size(24.dp)
                    ) 
                },
                label = { 
                    Text(
                        item.title,
                        modifier = Modifier.offset(y = (-4).dp)
                    ) 
                },
                selected = isSelected,
                onClick = {
                    navController.navigate(item.route) {
                        popUpTo(navController.graph.findStartDestination().id) {
                            saveState = true
                        }
                        launchSingleTop = true
                        restoreState = true
                    }
                },
                colors = NavigationBarItemDefaults.colors(
                    selectedIconColor = Color(0xFF08A045),
                    selectedTextColor = Color(0xFF08A045),
                    indicatorColor = Color.Transparent,
                    unselectedIconColor = Color.Gray,
                    unselectedTextColor = Color.Gray
                )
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
    data object Home : BottomNavItem("home", "Kulüpler", Icons.Default.Groups)
    data object Announcements : BottomNavItem("announcements", "Duyurular", Icons.Default.Notifications)
    data object Tickets : BottomNavItem("my_tickets", "Siparişler", Icons.Default.Receipt)
    data object Profile : BottomNavItem("profile", "Profil", Icons.Default.Person)
}
