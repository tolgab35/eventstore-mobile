package com.example.eventstore.ui.navigation

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.eventstore.ui.screen.LoginScreen
import com.example.eventstore.ui.screen.RegisterScreen
import com.example.eventstore.ui.screen.SplashScreen
import com.example.eventstore.ui.viewmodel.AuthViewModel
import kotlinx.coroutines.delay
import org.koin.androidx.compose.koinViewModel

/**
 * App Navigation
 * 
 * Uygulama navigasyonunu yönetir
 * Authentication durumuna göre ekranlar arası geçiş yapar
 */
@Composable
fun AppNavigation(
    navController: NavHostController = rememberNavController(),
    authViewModel: AuthViewModel = koinViewModel()
) {
    val authState by authViewModel.authState.collectAsState()
    
    // Auth state değiştiğinde navigation'ı güncelle
    // LaunchedEffect logic moved to SplashScreen composable
    
    NavHost(
        navController = navController,
        startDestination = Routes.SPLASH // Changed startDestination to SPLASH
    ) {
        // Splash Screen
        composable(Routes.SPLASH) {
            SplashScreen()
            
            // Session kontrolü yap ve yönlendir
            LaunchedEffect(authState.isAuthenticated, authState.userId) {
                // Kısa bir delay - splash screen görünsün
                delay(1500)
                
                android.util.Log.d("AppNavigation", "🔄 Splash: Checking auth state")
                android.util.Log.d("AppNavigation", "   isAuthenticated: ${authState.isAuthenticated}")
                android.util.Log.d("AppNavigation", "   userId: ${authState.userId}")
                
                if (authState.isAuthenticated && authState.userId != null) {
                    android.util.Log.d("AppNavigation", "✅ User authenticated, navigating to HOME")
                    navController.navigate(Routes.HOME) {
                        popUpTo(Routes.SPLASH) { inclusive = true }
                    }
                } else {
                    android.util.Log.d("AppNavigation", "⚠️ User not authenticated, navigating to LOGIN")
                    navController.navigate(Routes.LOGIN) {
                        popUpTo(Routes.SPLASH) { inclusive = true }
                    }
                }
            }
        }
        // Login Screen
        composable(Routes.LOGIN) {
            LoginScreen(
                viewModel = authViewModel,
                onNavigateToRegister = {
                    navController.navigate(Routes.REGISTER) {
                        popUpTo(Routes.LOGIN) { inclusive = true }
                    }
                },
                onLoginSuccess = {
                    android.util.Log.d("AppNavigation", "🎯 onLoginSuccess callback triggered")
                    navController.navigate(Routes.HOME) {
                        popUpTo(0) { inclusive = true }
                    }
                }
            )
        }
        
        // Register Screen
        composable(Routes.REGISTER) {
            RegisterScreen(
                viewModel = authViewModel,
                onNavigateToLogin = {
                    navController.navigate(Routes.LOGIN) {
                        popUpTo(Routes.REGISTER) { inclusive = true }
                    }
                },
                onRegisterSuccess = {
                    android.util.Log.d("AppNavigation", "🎯 onRegisterSuccess callback triggered")
                    navController.navigate(Routes.HOME) {
                        popUpTo(0) { inclusive = true }
                    }
                }
            )
        }
        
        // Home Screen (Placeholder - implement your actual home screen)
        composable(Routes.HOME) {
            HomeScreenPlaceholder(
                authViewModel = authViewModel,
                onLogout = {
                    navController.navigate(Routes.LOGIN) {
                        // Tüm back stack'i temizle
                        popUpTo(0) { inclusive = true }
                    }
                }
            )
        }
    }
}

/**
 * Placeholder Home Screen
 * Gerçek home screen'inizi buraya implement edin
 */
@Composable
private fun HomeScreenPlaceholder(
    authViewModel: AuthViewModel,
    onLogout: () -> Unit
) {
    val authState by authViewModel.authState.collectAsState()
    
    // Çıkış yapıldığında LOGIN'e yönlendir
    LaunchedEffect(authState.isAuthenticated) {
        if (!authState.isAuthenticated) {
            android.util.Log.d("HomeScreen", "⚠️ User logged out, triggering onLogout callback")
            onLogout()
        }
    }
    
    Surface(
        modifier = Modifier.fillMaxSize()
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Text(
                text = "Hoş Geldiniz!",
                style = MaterialTheme.typography.headlineMedium
            )
            
            Spacer(modifier = Modifier.height(16.dp))
            
            Text(
                text = "Email: ${authState.userEmail ?: "N/A"}",
                style = MaterialTheme.typography.bodyLarge
            )
            
            Spacer(modifier = Modifier.height(8.dp))
            
            Text(
                text = "Rol: ${authState.userRole?.value ?: "N/A"}",
                style = MaterialTheme.typography.bodyLarge
            )
            
            Spacer(modifier = Modifier.height(32.dp))
            
            Button(
                onClick = {
                    authViewModel.signOut()
                    onLogout()
                }
            ) {
                Text("Çıkış Yap")
            }
        }
    }
}
