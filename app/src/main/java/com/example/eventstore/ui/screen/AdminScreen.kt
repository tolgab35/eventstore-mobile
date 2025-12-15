package com.example.eventstore.ui.screen

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.result.PickVisualMediaRequest
import androidx.compose.ui.platform.LocalContext
import androidx.compose.foundation.border

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.List
import androidx.compose.material.icons.filled.AccountCircle
import androidx.compose.material.icons.automirrored.filled.ExitToApp
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.background
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.draw.shadow
import androidx.lifecycle.viewModelScope
import com.example.eventstore.domain.model.Club
import com.example.eventstore.domain.model.UserProfile
import com.example.eventstore.domain.model.UserRole
import com.example.eventstore.ui.viewmodel.AdminViewModel
import com.example.eventstore.ui.viewmodel.AuthViewModel
import kotlinx.coroutines.launch
import org.koin.androidx.compose.koinViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AdminScreen(
    onLogout: () -> Unit,
    authViewModel: AuthViewModel = koinViewModel(),
    adminViewModel: AdminViewModel = koinViewModel()
) {
    val authState by authViewModel.authState.collectAsState()
    val clubs by adminViewModel.clubs.collectAsState()
    val users by adminViewModel.users.collectAsState()
    val message by adminViewModel.message.collectAsState()
    val isLoading by adminViewModel.isLoading.collectAsState()

    var selectedTab by remember { mutableIntStateOf(0) }
    val tabs = listOf("Kulüpler", "Kulüp Ekle", "Üyeler")
    
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(message) {
        message?.let {
            snackbarHostState.showSnackbar(it)
            // Başarılı ekleme sonrası tab değiştir
            if (it.contains("başarıyla", ignoreCase = true) && selectedTab == 1) {
                selectedTab = 0
            }
            adminViewModel.clearMessage()
        }
    }

    LaunchedEffect(authState.isAuthenticated) {
        if (!authState.isAuthenticated) {
            onLogout()
        }
    }

    Box(modifier = Modifier.fillMaxSize()) {
        Column(modifier = Modifier.fillMaxSize()) {
            CenterAlignedTopAppBar(
                title = { 
                    Text(
                        when (selectedTab) {
                            0 -> "Kulüpler"
                            1 -> "Kulüp Ekle"
                            2 -> "Üyeler"
                            else -> "Sistem Yönetimi"
                        }
                    ) 
                },
                modifier = Modifier.shadow(4.dp),
                windowInsets = WindowInsets.statusBars,
                colors = TopAppBarDefaults.centerAlignedTopAppBarColors(
                    containerColor = Color(0xFFFEFEFE),
                    titleContentColor = MaterialTheme.colorScheme.onPrimaryContainer
                ),
                actions = {
                    IconButton(onClick = { 
                        authViewModel.viewModelScope.launch {
                            authViewModel.signOut()
                            onLogout()
                        }
                    }) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ExitToApp,
                            contentDescription = "Çıkış Yap",
                            tint = MaterialTheme.colorScheme.error
                        )
                    }
                }
            )
            
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .weight(1f)
            ) {
                when (selectedTab) {
                    0 -> ClubsListTab(
                        clubs = clubs,
                        onDeleteClick = { adminViewModel.deleteClub(it) }
                    )
                    1 -> AddClubTab(
                        onAddClub = { name, desc, imageBytes ->
                            adminViewModel.addClub(name, desc, imageBytes)
                        },
                        message = message
                    )
                    2 -> UsersListTab(users = users, clubs = clubs)
                }

                if (isLoading) {
                    CircularProgressIndicator(
                        modifier = Modifier.align(Alignment.Center),
                        color = Color(0xFF08A250)
                    )
                }
            }
            
        NavigationBar(
            containerColor = Color(0xFFFEFEFE),
            modifier = Modifier.shadow(4.dp),
            windowInsets = WindowInsets.navigationBars
        ) {
                tabs.forEachIndexed { index, title ->
                    NavigationBarItem(
                        selected = selectedTab == index,
                        onClick = { selectedTab = index },
                        label = { 
                            Text(
                                title,
                                modifier = Modifier.offset(y = (-4).dp)
                            ) 
                        },
                        icon = {
                            val icon = when (index) {
                                0 -> Icons.Filled.Home
                                1 -> Icons.Filled.Add
                                2 -> Icons.Filled.Person
                                else -> Icons.Filled.Home
                            }
                            Icon(
                                icon, 
                                contentDescription = title,
                                modifier = Modifier.size(24.dp)
                            )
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
        
        SnackbarHost(
            hostState = snackbarHostState,
            modifier = Modifier.align(Alignment.BottomCenter)
        )
    }
}

@Composable
fun ClubsListTab(
    clubs: List<Club>,
    onDeleteClick: (String) -> Unit
) {
    LazyColumn(
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        items(clubs) { club ->
            Card(
                modifier = Modifier.fillMaxWidth(),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    // Club Logo
                    if (club.logoUrl != null) {
                        AsyncImage(
                            model = club.logoUrl,
                            contentDescription = "${club.name} logo",
                            modifier = Modifier
                                .size(64.dp)
                                .clip(CircleShape),
                            contentScale = ContentScale.Crop
                        )
                    } else {
                        Icon(
                            imageVector = Icons.Default.AccountCircle,
                            contentDescription = "${club.name} logo",
                            modifier = Modifier.size(64.dp),
                            tint = MaterialTheme.colorScheme.primary
                        )
                    }
                    
                    Spacer(modifier = Modifier.width(16.dp))
                    
                    // Club Info
                    Column(
                        modifier = Modifier.weight(1f)
                    ) {
                        Text(
                            text = club.name,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        
                        Spacer(modifier = Modifier.height(4.dp))
                        
                        Text(
                            text = club.description ?: "",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    
                    // Delete Button
                    IconButton(
                        onClick = { onDeleteClick(club.id) },
                        modifier = Modifier.size(48.dp)
                    ) {
                        Icon(
                            Icons.Filled.Delete,
                            contentDescription = "Sil",
                            tint = Color.Red,
                            modifier = Modifier.size(24.dp)
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun AddClubTab(
    onAddClub: (String, String, ByteArray?) -> Unit,
    message: String? = null
) {
    var name by remember { mutableStateOf("") }
    var description by remember { mutableStateOf("") }
    var imageUri by remember { mutableStateOf<Uri?>(null) }
    var imageBytes by remember { mutableStateOf<ByteArray?>(null) }
    
    val primaryColor = Color(0xFF08A250)
    val context = LocalContext.current
    
    val launcher = rememberLauncherForActivityResult(contract = ActivityResultContracts.PickVisualMedia()) { uri: Uri? ->
        imageUri = uri
        if (uri != null) {
            context.contentResolver.openInputStream(uri)?.use { inputStream ->
                imageBytes = inputStream.readBytes()
            }
        } else {
            imageBytes = null
        }
    }
    
    // Başarılı ekleme sonrası formu temizle
    var lastMessage by remember { mutableStateOf<String?>(null) }
    LaunchedEffect(message) {
        if (message != null && message != lastMessage) {
            lastMessage = message
            if (message.contains("başarıyla", ignoreCase = true)) {
                // Başarılı ekleme, formu temizle
                name = ""
                description = ""
                imageUri = null
                imageBytes = null
            }
        }
    }
    
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = "Yeni Kulüp Ekle",
            style = MaterialTheme.typography.headlineMedium,
            fontWeight = FontWeight.Bold,
            color = Color(0xFF1A1A1A)
        )
        Spacer(modifier = Modifier.height(32.dp))
        
        // Image Picker
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(200.dp)
                .clip(RoundedCornerShape(12.dp))
                .border(2.dp, Color(0xFFE0E0E0), RoundedCornerShape(12.dp))
                .clickable {
                    launcher.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
                },
            contentAlignment = Alignment.Center
        ) {
            if (imageUri != null) {
                AsyncImage(
                    model = imageUri,
                    contentDescription = "Seçilen Logo",
                    modifier = Modifier.fillMaxSize(),
                    contentScale = ContentScale.Crop
                )
            } else {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Icon(
                        imageVector = Icons.Filled.Add,
                        contentDescription = "Logo Seç",
                        modifier = Modifier.size(48.dp),
                        tint = primaryColor
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        "Logo Seç (Opsiyonel)",
                        style = MaterialTheme.typography.bodyMedium,
                        color = Color(0xFF6B6B6B)
                    )
                }
            }
        }
        
        Spacer(modifier = Modifier.height(32.dp))
        
        OutlinedTextField(
            value = name,
            onValueChange = { name = it },
            label = { 
                Text(
                    "Kulüp Adı",
                    color = Color(0xFF6B6B6B)
                ) 
            },
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(12.dp),
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = primaryColor,
                unfocusedBorderColor = Color(0xFFE0E0E0),
                focusedLabelColor = primaryColor,
                unfocusedLabelColor = Color(0xFF6B6B6B),
                cursorColor = primaryColor
            ),
            singleLine = true
        )
        Spacer(modifier = Modifier.height(20.dp))
        
        OutlinedTextField(
            value = description,
            onValueChange = { description = it },
            label = { 
                Text(
                    "Açıklama",
                    color = Color(0xFF6B6B6B)
                ) 
            },
            modifier = Modifier.fillMaxWidth(),
            minLines = 3,
            shape = RoundedCornerShape(12.dp),
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = primaryColor,
                unfocusedBorderColor = Color(0xFFE0E0E0),
                focusedLabelColor = primaryColor,
                unfocusedLabelColor = Color(0xFF6B6B6B),
                cursorColor = primaryColor
            )
        )
        
        Spacer(modifier = Modifier.height(32.dp))
        
        Button(
            onClick = {
                if (name.isNotBlank()) {
                    onAddClub(name, description, imageBytes)
                }
            },
            modifier = Modifier
                .fillMaxWidth()
                .height(56.dp),
            shape = RoundedCornerShape(12.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = primaryColor,
                contentColor = Color.White
            )
        ) {
            Text(
                text = "Kulübü Oluştur",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
        }
    }
}

@Composable
fun UsersListTab(users: List<UserProfile>, clubs: List<Club>) {
    LazyColumn(
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        items(users) { user ->
            // Find club name by managedClubId
            val managedClubName = user.managedClubId?.let { clubId ->
                clubs.find { it.id == clubId }?.name
            }
            
            Card(
                modifier = Modifier.fillMaxWidth(),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    // User Avatar
                    Box(
                        modifier = Modifier
                            .size(64.dp)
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
                            text = user.fullName.take(1).uppercase(),
                            style = MaterialTheme.typography.headlineSmall,
                            fontWeight = FontWeight.Bold,
                            color = Color.White
                        )
                    }
                    
                    Spacer(modifier = Modifier.width(16.dp))
                    
                    // User Info
                    Column(
                        modifier = Modifier.weight(1f)
                    ) {
                        Text(
                            text = user.fullName,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            color = Color(0xFF1A1A1A)
                        )
                        
                        Spacer(modifier = Modifier.height(6.dp))
                        
                        // Role Badge
                        Row(
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            val roleText = when (user.role) {
                                UserRole.ADMIN -> "Admin"
                                UserRole.CLUB_ADMIN -> "Kulüp Yöneticisi"
                                UserRole.STUDENT -> "Öğrenci"
                            }
                            Text(
                                text = roleText,
                                style = MaterialTheme.typography.bodyMedium,
                                color = Color(0xFF6B6B6B)
                            )
                        }
                        
                        // Managed Club Info (if applicable)
                        if (user.managedClubId != null) {
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = if (managedClubName != null) {
                                    "Kulüp: $managedClubName"
                                } else {
                                    "Kulüp ID: ${user.managedClubId.take(8)}..."
                                },
                                style = MaterialTheme.typography.bodySmall,
                                color = Color(0xFF6B6B6B)
                            )
                        }
                    }
                }
            }
        }
    }
}
