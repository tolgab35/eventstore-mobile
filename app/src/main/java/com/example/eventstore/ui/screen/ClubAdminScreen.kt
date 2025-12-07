package com.example.eventstore.ui.screen

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.eventstore.ui.viewmodel.AuthViewModel
import org.koin.androidx.compose.koinViewModel

/**
 * Club Admin Screen
 * 
 * Kulüp yöneticisi rolündeki kullanıcılar için ana ekran
 * Etkinlik oluşturma, yönetme, katılımcı kontrolü gibi işlemler yapılır
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ClubAdminScreen(
    onLogout: () -> Unit,
    authViewModel: AuthViewModel = koinViewModel()
) {
    val authState by authViewModel.authState.collectAsState()
    
    // Çıkış yapıldığında LOGIN'e yönlendir
    LaunchedEffect(authState.isAuthenticated) {
        if (!authState.isAuthenticated) {
            android.util.Log.d("ClubAdminScreen", "⚠️ User logged out, triggering onLogout callback")
            onLogout()
        }
    }
    
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Kulüp Yönetimi") },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primaryContainer,
                    titleContentColor = MaterialTheme.colorScheme.onPrimaryContainer
                )
            )
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Text(
                text = "Hoş Geldiniz, Kulüp Yöneticisi!",
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.Bold
            )
            
            Spacer(modifier = Modifier.height(16.dp))
            
            Text(
                text = "Email: ${authState.userEmail ?: "N/A"}",
                style = MaterialTheme.typography.bodyLarge
            )
            
            Spacer(modifier = Modifier.height(8.dp))
            
            Text(
                text = "Rol: ${authState.userRole?.toApiString() ?: "N/A"}",
                style = MaterialTheme.typography.bodyLarge
            )
            
            Spacer(modifier = Modifier.height(32.dp))
            
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.tertiaryContainer
                )
            ) {
                Column(
                    modifier = Modifier.padding(16.dp)
                ) {
                    Text(
                        text = "Kulüp Yöneticisi Özellikleri",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text("• Etkinlik oluştur ve düzenle")
                    Text("• Bilet satışlarını yönet")
                    Text("• QR kod ile katılımcı kontrolü")
                    Text("• Etkinlik istatistiklerini görüntüle")
                    Text("• Kulüp bilgilerini güncelle")
                }
            }
            
            Spacer(modifier = Modifier.height(32.dp))
            
            Button(
                onClick = {
                    authViewModel.signOut()
                    onLogout()
                },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Çıkış Yap")
            }
        }
    }
}
