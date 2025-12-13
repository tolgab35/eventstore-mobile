package com.example.eventstore.ui.screen

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.asPaddingValues
import coil.compose.AsyncImage
import com.example.eventstore.domain.model.Club
import com.example.eventstore.ui.viewmodel.ClubViewModel
import org.koin.androidx.compose.koinViewModel

/**
 * Club Selection Screen
 * 
 * Kulüp seçim ekranı - Kullanıcı hangi kulüp için yetkili olmak istediğini seçer
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ClubSelectionScreen(
    onClubSelected: (Club) -> Unit,
    onBackPressed: () -> Unit,
    clubViewModel: ClubViewModel = koinViewModel()
) {
    val clubs by clubViewModel.clubs.collectAsState()
    val isLoading by clubViewModel.isLoading.collectAsState()
    val errorMessage by clubViewModel.errorMessage.collectAsState()
    
    // Ekran açıldığında kulüpleri yükle
    LaunchedEffect(Unit) {
        clubViewModel.loadClubs()
    }
    
    Column(modifier = Modifier.fillMaxSize()) {
        CenterAlignedTopAppBar(
            title = { 
                Text(
                    "Kulüp Seçin",
                    fontWeight = FontWeight.Bold,
                    fontSize = 20.sp
                ) 
            },
            navigationIcon = {
                IconButton(onClick = onBackPressed) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = "Geri",
                        tint = Color(0xFF08A250)
                    )
                }
            },
            modifier = Modifier.shadow(4.dp),
            windowInsets = WindowInsets.statusBars,
            colors = TopAppBarDefaults.centerAlignedTopAppBarColors(
                containerColor = Color.White,
                titleContentColor = Color(0xFF1A1A1A)
            )
        )
        
        Box(
            modifier = Modifier
                .fillMaxSize()
                .weight(1f)
        ) {
            when {
                isLoading -> {
                    // Loading state
                    CircularProgressIndicator(
                        modifier = Modifier.align(Alignment.Center),
                        color = Color(0xFF08A250)
                    )
                }
                
                errorMessage != null -> {
                    // Error state
                    Column(
                        modifier = Modifier
                            .align(Alignment.Center)
                            .padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = "❌",
                            fontSize = 64.sp
                        )
                        Spacer(modifier = Modifier.height(16.dp))
                        Text(
                            text = "Hata",
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.error
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = errorMessage ?: "Bilinmeyen hata",
                            style = MaterialTheme.typography.bodyMedium,
                            color = Color(0xFF6B6B6B),
                            textAlign = TextAlign.Center
                        )
                        Spacer(modifier = Modifier.height(16.dp))
                        Button(
                            onClick = { clubViewModel.loadClubs() },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = Color(0xFF08A250)
                            )
                        ) {
                            Text("Tekrar Dene")
                        }
                    }
                }
                
                clubs.isEmpty() -> {
                    // Empty state
                    Column(
                        modifier = Modifier
                            .align(Alignment.Center)
                            .padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = "😕",
                            fontSize = 64.sp
                        )
                        Spacer(modifier = Modifier.height(16.dp))
                        Text(
                            text = "Kulüp Bulunamadı",
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFF1A1A1A)
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = "Henüz kayıtlı kulüp bulunmamaktadır.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = Color(0xFF6B6B6B),
                            textAlign = TextAlign.Center
                        )
                    }
                }
                
                else -> {
                    // Success state - Show clubs
                    LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = PaddingValues(20.dp),
                        verticalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        item {
                            Column(modifier = Modifier.padding(bottom = 8.dp)) {
                                Text(
                                    text = "Hangi kulüp için yetkili olmak istiyorsunuz?",
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = Color(0xFF1A1A1A),
                                    lineHeight = 24.sp
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = "Kulüp yöneticisi olarak devam etmek için bir kulüp seçin.",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = Color(0xFF6B6B6B)
                                )
                            }
                        }
                        
                        items(clubs) { club ->
                            ClubItem(
                                club = club,
                                onClick = { onClubSelected(club) }
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ClubItem(
    club: Club,
    onClick: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = Color.White
        )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(20.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Club logo or fallback icon
            if (!club.logoUrl.isNullOrEmpty()) {
                AsyncImage(
                    model = club.logoUrl,
                    contentDescription = "${club.name} logo",
                    modifier = Modifier
                        .size(60.dp)
                        .clip(CircleShape),
                    contentScale = ContentScale.Crop
                )
            } else {
                // Fallback: Club icon with gradient background
                Box(
                    modifier = Modifier
                        .size(60.dp)
                        .clip(CircleShape)
                        .background(
                            brush = Brush.linearGradient(
                                colors = listOf(
                                    Color(0xFF08A250),
                                    Color(0xFF0ACF65)
                                )
                            )
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = club.name.first().toString().uppercase(),
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                }
            }
            
            Spacer(modifier = Modifier.width(16.dp))
            
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = club.name,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    fontSize = 18.sp,
                    color = Color(0xFF1A1A1A)
                )
                if (club.description.isNotEmpty()) {
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = club.description,
                        style = MaterialTheme.typography.bodyMedium,
                        color = Color(0xFF6B6B6B),
                        maxLines = 2,
                        lineHeight = 20.sp
                    )
                }
            }
        }
    }
}
