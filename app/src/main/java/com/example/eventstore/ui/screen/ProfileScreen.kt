package com.example.eventstore.ui.screen

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ExitToApp
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.eventstore.domain.model.UserRole
import com.example.eventstore.ui.viewmodel.AuthViewModel
import org.koin.androidx.compose.koinViewModel

/**
 * Profile Screen
 * 
 * Kullanıcı profil ekranı - Kullanıcı bilgileri ve rol değiştirme
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProfileScreen(
    onLogout: () -> Unit,
    onNavigateToClubSelection: () -> Unit,
    authViewModel: AuthViewModel = koinViewModel()
) {
    val authState by authViewModel.authState.collectAsState()
    var showRoleDialog by remember { mutableStateOf(false) }
    var isUpdatingRole by remember { mutableStateOf(false) }
    
    // Çıkış yapıldığında LOGIN'e yönlendir
    LaunchedEffect(authState.isAuthenticated) {
        if (!authState.isAuthenticated) {
            android.util.Log.d("ProfileScreen", "⚠️ User logged out, triggering onLogout callback")
            onLogout()
        }
    }
    
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Profil") },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primaryContainer,
                    titleContentColor = MaterialTheme.colorScheme.onPrimaryContainer
                ),
                actions = {
                    IconButton(onClick = {
                        authViewModel.signOut()
                        onLogout()
                    }) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ExitToApp,
                            contentDescription = "Çıkış Yap"
                        )
                    }
                }
            )
        }
    ) { paddingValues ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Kullanıcı Bilgileri
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.secondaryContainer
                    )
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp)
                    ) {
                        Text(
                            text = "Kullanıcı Bilgileri",
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold
                        )
                        
                        Spacer(modifier = Modifier.height(16.dp))
                        
                        InfoRow(label = "Email", value = authState.userEmail ?: "N/A")
                        Spacer(modifier = Modifier.height(8.dp))
                        InfoRow(label = "Kullanıcı ID", value = authState.userId?.take(8) ?: "N/A")
                        Spacer(modifier = Modifier.height(8.dp))
                        InfoRow(
                            label = "Rol", 
                            value = when (authState.userRole) {
                                UserRole.STUDENT -> "Öğrenci"
                                UserRole.CLUB_ADMIN -> "Kulüp Yöneticisi"
                                UserRole.ADMIN -> "Sistem Yöneticisi"
                                null -> "N/A"
                            }
                        )
                    }
                }
            }
            
            // Rol Değiştirme
            item {
                Card(
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp)
                    ) {
                        Text(
                            text = "Rol Yönetimi",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.SemiBold
                        )
                        
                        Spacer(modifier = Modifier.height(8.dp))
                        
                        Text(
                            text = "Kulüp temsilcisi olmak için rolünüzü değiştirebilirsiniz.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        
                        Spacer(modifier = Modifier.height(16.dp))
                        
                        Button(
                            onClick = { showRoleDialog = true },
                            modifier = Modifier.fillMaxWidth(),
                            enabled = !isUpdatingRole
                        ) {
                            if (isUpdatingRole) {
                                CircularProgressIndicator(
                                    modifier = Modifier.size(20.dp),
                                    color = MaterialTheme.colorScheme.onPrimary
                                )
                            } else {
                                Text("Rol Değiştir")
                            }
                        }
                    }
                }
            }
            
            // Özellikler (Rol bazlı)
            item {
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
                            text = "Yetkileriniz",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.SemiBold
                        )
                        
                        Spacer(modifier = Modifier.height(12.dp))
                        
                        when (authState.userRole) {
                            UserRole.STUDENT -> {
                                FeatureItem("• Etkinlikleri görüntüle")
                                FeatureItem("• Bilet satın al")
                                FeatureItem("• QR kod ile giriş yap")
                            }
                            UserRole.CLUB_ADMIN -> {
                                FeatureItem("• Etkinlik oluştur ve düzenle")
                                FeatureItem("• Bilet satışlarını yönet")
                                FeatureItem("• QR kod ile katılımcı kontrolü")
                                FeatureItem("• Kulüp bilgilerini güncelle")
                            }
                            UserRole.ADMIN -> {
                                FeatureItem("• Tüm sistem yetkilerine sahip")
                                FeatureItem("• Kulüpleri yönet")
                                FeatureItem("• Kullanıcıları yönet")
                            }
                            null -> {
                                Text("Yetki bilgisi yükleniyor...")
                            }
                        }
                    }
                }
            }
        }
    }
    
    // Rol Değiştirme Dialog
    if (showRoleDialog) {
        RoleSelectionDialog(
            currentRole = authState.userRole,
            onDismiss = { showRoleDialog = false },
            onRoleSelected = { newRole ->
                showRoleDialog = false
                
                when (newRole) {
                    UserRole.CLUB_ADMIN -> {
                        // Kulüp seçim ekranına yönlendir
                        onNavigateToClubSelection()
                    }
                    UserRole.STUDENT -> {
                        // Öğrenci rolüne geç (managed_club_id null olacak)
                        isUpdatingRole = true
                        authViewModel.updateUserRole(newRole, managedClubId = null) { success ->
                            isUpdatingRole = false
                        }
                    }
                    else -> {
                        // Diğer roller için direkt güncelle
                        isUpdatingRole = true
                        authViewModel.updateUserRole(newRole) { success ->
                            isUpdatingRole = false
                        }
                    }
                }
            }
        )
    }
}

@Composable
private fun InfoRow(label: String, value: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodyMedium,
            fontWeight = FontWeight.Medium
        )
        Text(
            text = value,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSecondaryContainer.copy(alpha = 0.7f)
        )
    }
}

@Composable
private fun FeatureItem(text: String) {
    Text(
        text = text,
        style = MaterialTheme.typography.bodyMedium,
        modifier = Modifier.padding(vertical = 2.dp)
    )
}

@Composable
private fun RoleSelectionDialog(
    currentRole: UserRole?,
    onDismiss: () -> Unit,
    onRoleSelected: (UserRole) -> Unit
) {
    val roles = listOf(
        UserRole.STUDENT to "Öğrenci",
        UserRole.CLUB_ADMIN to "Kulüp Yöneticisi"
    )
    
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Rol Seçin") },
        text = {
            Column {
                Text(
                    text = "Yeni rolünüzü seçin:",
                    style = MaterialTheme.typography.bodyMedium
                )
                Spacer(modifier = Modifier.height(16.dp))
                
                roles.forEach { (role, displayName) ->
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 4.dp),
                        colors = if (role == currentRole) {
                            CardDefaults.cardColors(
                                containerColor = MaterialTheme.colorScheme.primaryContainer
                            )
                        } else {
                            CardDefaults.cardColors()
                        }
                    ) {
                        TextButton(
                            onClick = { onRoleSelected(role) },
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = displayName,
                                modifier = Modifier.padding(8.dp)
                            )
                        }
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) {
                Text("İptal")
            }
        }
    )
}
