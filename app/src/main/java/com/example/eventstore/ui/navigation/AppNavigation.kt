package com.example.eventstore.ui.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.eventstore.domain.model.UserRole
import com.example.eventstore.ui.screen.ClubAdminScreen
import com.example.eventstore.ui.screen.LoginScreen
import com.example.eventstore.ui.screen.RegisterScreen
import com.example.eventstore.ui.screen.SplashScreen
import com.example.eventstore.ui.screen.StudentHomeScreen
import com.example.eventstore.ui.viewmodel.AuthViewModel
import kotlinx.coroutines.delay
import org.koin.androidx.compose.koinViewModel

/**
 * App Navigation
 * 
 * Uygulama navigasyonunu yönetir
 * Authentication durumuna göre ve kullanıcı rolüne göre ekranlar arası geçiş yapar
 * 
 * Rol bazlı yönlendirme:
 * - STUDENT -> StudentHomeScreen
 * - CLUB_ADMIN -> ClubAdminScreen
 * - ADMIN -> ClubAdminScreen (şimdilik, ileride ayrı admin ekranı eklenebilir)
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
            
            // Session kontrolü yap ve rol bazlı yönlendirme yap
            LaunchedEffect(authState.isAuthenticated, authState.userId, authState.userRole) {
                // Kısa bir delay - splash screen görünsün
                delay(1500)
                
                android.util.Log.d("AppNavigation", "🔄 Splash: Checking auth state")
                android.util.Log.d("AppNavigation", "   isAuthenticated: ${authState.isAuthenticated}")
                android.util.Log.d("AppNavigation", "   userId: ${authState.userId}")
                android.util.Log.d("AppNavigation", "   userRole: ${authState.userRole}")
                
                if (authState.isAuthenticated && authState.userId != null) {
                    // Kullanıcı rolüne göre yönlendir
                    val destination = when (authState.userRole) {
                        UserRole.STUDENT -> Screen.StudentHome.route
                        UserRole.CLUB_ADMIN -> Screen.ClubAdmin.route
                        UserRole.ADMIN -> Screen.ClubAdmin.route // Şimdilik club admin ekranına yönlendir
                        null -> Screen.Login.route // Rol bilgisi yoksa login'e gönder
                    }
                    
                    android.util.Log.d("AppNavigation", "✅ User authenticated, navigating to: $destination")
                    navController.navigate(destination) {
                        popUpTo(Screen.Splash.route) { inclusive = true }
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
                    
                    // Kullanıcı rolüne göre yönlendir
                    val destination = when (authState.userRole) {
                        UserRole.STUDENT -> Screen.StudentHome.route
                        UserRole.CLUB_ADMIN -> Screen.ClubAdmin.route
                        UserRole.ADMIN -> Screen.ClubAdmin.route
                        null -> {
                            android.util.Log.w("AppNavigation", "⚠️ User role is null after login!")
                            Screen.StudentHome.route // Fallback
                        }
                    }
                    
                    android.util.Log.d("AppNavigation", "   Navigating to: $destination")
                    navController.navigate(destination) {
                        popUpTo(0) { inclusive = true }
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
                    
                    // Kullanıcı rolüne göre yönlendir
                    val destination = when (authState.userRole) {
                        UserRole.STUDENT -> Screen.StudentHome.route
                        UserRole.CLUB_ADMIN -> Screen.ClubAdmin.route
                        UserRole.ADMIN -> Screen.ClubAdmin.route
                        null -> {
                            android.util.Log.w("AppNavigation", "⚠️ User role is null after registration!")
                            Screen.StudentHome.route // Fallback
                        }
                    }
                    
                    android.util.Log.d("AppNavigation", "   Navigating to: $destination")
                    navController.navigate(destination) {
                        popUpTo(0) { inclusive = true }
                    }
                }
            )
        }
        
        // Student Home Screen
        composable(Screen.StudentHome.route) {
            StudentHomeScreen(
                authViewModel = authViewModel,
                onLogout = {
                    navController.navigate(Screen.Login.route) {
                        // Tüm back stack'i temizle
                        popUpTo(0) { inclusive = true }
                    }
                }
            )
        }
        
        // Club Admin Screen
        composable(Screen.ClubAdmin.route) {
            ClubAdminScreen(
                authViewModel = authViewModel,
                onLogout = {
                    navController.navigate(Screen.Login.route) {
                        // Tüm back stack'i temizle
                        popUpTo(0) { inclusive = true }
                    }
                }
            )
        }
    }
}

