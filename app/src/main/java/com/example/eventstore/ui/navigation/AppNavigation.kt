package com.example.eventstore.ui.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.eventstore.ui.screen.LoginScreen
import com.example.eventstore.ui.screen.MainScreen
import com.example.eventstore.ui.screen.RegisterScreen
import com.example.eventstore.ui.screen.SplashScreen
import com.example.eventstore.ui.screen.ClubDetailScreen
import com.example.eventstore.ui.viewmodel.AuthViewModel
import kotlinx.coroutines.delay
import org.koin.androidx.compose.koinViewModel

/**
 * App Navigation
 * 
 * Uygulama navigasyonunu yönetir
 * Authentication durumuna göre ekranlar arası geçiş yapar
 * 
 * Giriş başarılı olduğunda:
 * - Tüm kullanıcılar MainScreen'e yönlendirilir
 * - MainScreen bottom navigation ile Home ve Profile ekranlarını içerir
 * - Profile ekranında kullanıcı rolünü değiştirebilir
 */
@Composable
fun AppNavigation(
    navController: NavHostController = rememberNavController(),
    authViewModel: AuthViewModel = koinViewModel()
) {
    val authState by authViewModel.authState.collectAsState()
    
    NavHost(
        navController = navController,
        startDestination = Screen.Splash.route
    ) {
        // Splash Screen
        composable(Screen.Splash.route) {
            SplashScreen()
            
            // Session kontrolü yap ve yönlendir
            LaunchedEffect(authState.isAuthenticated, authState.userId, authState.userRole) {
                // Kısa bir delay - splash screen görünsün
                delay(1500)
                
                android.util.Log.d("AppNavigation", "🔄 Splash: Checking auth state")
                android.util.Log.d("AppNavigation", "   isAuthenticated: ${authState.isAuthenticated}")
                android.util.Log.d("AppNavigation", "   userId: ${authState.userId}")
                android.util.Log.d("AppNavigation", "   userRole: ${authState.userRole}")
                
                if (authState.isAuthenticated && authState.userId != null) {
                    android.util.Log.d("AppNavigation", "✅ User authenticated, checking role: ${authState.userRole}")
                    
                    if (authState.userRole == com.example.eventstore.domain.model.UserRole.CLUB_ADMIN) {
                        navController.navigate(Screen.ClubAdmin.route) {
                           popUpTo(Screen.Splash.route) { inclusive = true }
                        }
                    } else if (authState.userRole == com.example.eventstore.domain.model.UserRole.ADMIN) {
                        navController.navigate(Screen.Admin.route) {
                           popUpTo(Screen.Splash.route) { inclusive = true }
                        }
                    } else {
                        navController.navigate(Screen.Main.route) {
                            popUpTo(Screen.Splash.route) { inclusive = true }
                        }
                    }
                } else {
                    android.util.Log.d("AppNavigation", "⚠️ User not authenticated, navigating to LOGIN")
                    navController.navigate(Screen.Login.route) {
                        popUpTo(Screen.Splash.route) { inclusive = true }
                    }
                }
            }
        }
        
        // Login Screen
        composable(Screen.Login.route) {
            LoginScreen(
                viewModel = authViewModel,
                onNavigateToRegister = {
                    navController.navigate(Screen.Register.route) {
                        popUpTo(Screen.Login.route) { inclusive = true }
                    }
                },
                onLoginSuccess = {
                    android.util.Log.d("AppNavigation", "🎯 onLoginSuccess callback triggered")
                    android.util.Log.d("AppNavigation", "   userRole: ${authState.userRole}")
                    if (authState.userRole == com.example.eventstore.domain.model.UserRole.CLUB_ADMIN) {
                        android.util.Log.d("AppNavigation", "   Navigating to: CLUB_ADMIN")
                        navController.navigate(Screen.ClubAdmin.route) {
                            popUpTo(0) { inclusive = true }
                        }
                    } else if (authState.userRole == com.example.eventstore.domain.model.UserRole.ADMIN) {
                        android.util.Log.d("AppNavigation", "   Navigating to: ADMIN")
                        navController.navigate(Screen.Admin.route) {
                            popUpTo(0) { inclusive = true }
                        }
                    } else {
                        android.util.Log.d("AppNavigation", "   Navigating to: MAIN")
                        navController.navigate(Screen.Main.route) {
                            popUpTo(0) { inclusive = true }
                        }
                    }
                }
            )
        }
        
        // Register Screen
        composable(Screen.Register.route) {
            RegisterScreen(
                viewModel = authViewModel,
                onNavigateToLogin = {
                    navController.navigate(Screen.Login.route) {
                        popUpTo(Screen.Register.route) { inclusive = true }
                    }
                },
                onRegisterSuccess = {
                    android.util.Log.d("AppNavigation", "🎯 onRegisterSuccess callback triggered")
                    android.util.Log.d("AppNavigation", "   userRole: ${authState.userRole}")
                    if (authState.userRole == com.example.eventstore.domain.model.UserRole.CLUB_ADMIN) {
                        android.util.Log.d("AppNavigation", "   Navigating to: CLUB_ADMIN")
                        navController.navigate(Screen.ClubAdmin.route) {
                            popUpTo(0) { inclusive = true }
                        }
                    } else if (authState.userRole == com.example.eventstore.domain.model.UserRole.ADMIN) {
                        android.util.Log.d("AppNavigation", "   Navigating to: ADMIN")
                        navController.navigate(Screen.Admin.route) {
                            popUpTo(0) { inclusive = true }
                        }
                    } else {
                        android.util.Log.d("AppNavigation", "   Navigating to: MAIN")
                        navController.navigate(Screen.Main.route) {
                            popUpTo(0) { inclusive = true }
                        }
                    }
                }
            )
        }
        
        // Main Screen (Bottom Navigation ile Home ve Profile)
        composable(Screen.Main.route) {
            MainScreen(
                authViewModel = authViewModel,
                onLogout = {
                    navController.navigate(Screen.Login.route) {
                        // Tüm back stack'i temizle
                        popUpTo(0) { inclusive = true }
                    }
                },
                onNavigateToClubAdmin = {
                    android.util.Log.d("AppNavigation", "🎯 Role changed to CLUB_ADMIN, navigating to ClubAdmin screen")
                    navController.navigate(Screen.ClubAdmin.route) {
                        popUpTo(Screen.Main.route) { inclusive = true }
                    }
                }
            )
        }

        
        // Club Admin Screen
        composable(Screen.ClubAdmin.route) {
            com.example.eventstore.ui.screen.ClubAdminScreen(
                authViewModel = authViewModel, 
                onLogout = {
                    navController.navigate(Screen.Login.route) {
                        popUpTo(0) { inclusive = true }
                    }
                },
                onNavigateBackToMain = {
                    android.util.Log.d("AppNavigation", "🎯 Role changed back to STUDENT, navigating to Main screen")
                    navController.navigate(Screen.Main.route) {
                        popUpTo(Screen.ClubAdmin.route) { inclusive = true }
                    }
                }
            )
        }
        
        // Admin Screen
        composable(Screen.Admin.route) {
            com.example.eventstore.ui.screen.AdminScreen(
                authViewModel = authViewModel,
                onLogout = {
                    navController.navigate(Screen.Login.route) {
                        popUpTo(0) { inclusive = true }
                    }
                }
            )
        }
        
        // Club Detail Screen (Global route for Admin and Main screens)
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
    }
}

