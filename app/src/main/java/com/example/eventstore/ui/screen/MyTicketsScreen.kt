package com.example.eventstore.ui.screen

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.offset
import androidx.compose.ui.window.Dialog
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.asPaddingValues
import coil.compose.AsyncImage
import com.example.eventstore.domain.model.PurchasedProduct
import com.example.eventstore.ui.viewmodel.PurchasesViewModel
import com.example.eventstore.utils.QRCodeGenerator
import org.koin.androidx.compose.koinViewModel
import kotlin.math.absoluteValue

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PurchasesScreen(
    userId: String,
    viewModel: PurchasesViewModel = koinViewModel()
) {
    val tickets by viewModel.tickets.collectAsState()
    val products by viewModel.purchasedProducts.collectAsState()
    val isLoading by viewModel.isLoading.collectAsState()
    
    var selectedTabIndex by remember { mutableStateOf(0) }
    var selectedTicket by remember { mutableStateOf<com.example.eventstore.domain.model.Ticket?>(null) }
    
    // Verileri her açılışta yenile
    LaunchedEffect(Unit) {
        viewModel.loadData(userId)
    }

    Column(modifier = Modifier.fillMaxSize()) {
        CenterAlignedTopAppBar(
            title = { Text("Siparişler") },
            modifier = Modifier.shadow(4.dp),
            windowInsets = WindowInsets.statusBars,
            colors = TopAppBarDefaults.centerAlignedTopAppBarColors(
                containerColor = Color(0xFFFEFEFE)
            ),
            actions = {
                IconButton(onClick = { /* TODO: Search action */ }) {
                    Icon(
                        imageVector = Icons.Default.Search,
                        contentDescription = "Ara"
                    )
                }
            }
        )
        
        Column(
            modifier = Modifier
                .fillMaxSize()
                .weight(1f)
        ) {
            
            Column {
                TabRow(
                    selectedTabIndex = selectedTabIndex,
                    containerColor = Color.White,
                    divider = {},
                    indicator = {}
                ) {
                    Tab(
                        selected = selectedTabIndex == 0,
                        onClick = { selectedTabIndex = 0 },
                        modifier = Modifier.weight(1f),
                        text = { 
                            Text(
                                "Ürünler",
                                color = if (selectedTabIndex == 0) Color(0xFF08A250) else Color.Gray
                            )
                        }
                    )
                    Tab(
                        selected = selectedTabIndex == 1,
                        onClick = { selectedTabIndex = 1 },
                        modifier = Modifier.weight(1f),
                        text = { 
                            Text(
                                "Biletler",
                                color = if (selectedTabIndex == 1) Color(0xFF08A250) else Color.Gray
                            )
                        }
                    )
                }
                Row(modifier = Modifier.fillMaxWidth()) {
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .height(3.dp)
                            .background(if (selectedTabIndex == 0) Color(0xFF08A250) else Color.LightGray)
                    )
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .height(3.dp)
                            .background(if (selectedTabIndex == 1) Color(0xFF08A250) else Color.LightGray)
                    )
                }
            }
            
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .weight(1f),
                contentAlignment = Alignment.Center
            ) {
                if (isLoading) {
                    CircularProgressIndicator(color = Color(0xFF08A250))
                } else {
                    when (selectedTabIndex) {
                        0 -> {
                            // Products Lists
                             if (products.isEmpty()) {
                                Text("Henüz satın alınmış ürün yok.")
                            } else {
                                LazyColumn(
                                    modifier = Modifier.fillMaxSize(),
                                    contentPadding = PaddingValues(16.dp),
                                    verticalArrangement = Arrangement.spacedBy(16.dp)
                                ) {
                                    items(products) { product ->
                                        PurchasedProductItem(product)
                                    }
                                }
                            }
                        }
                        1 -> {
                            // Tickets List
                             if (tickets.isEmpty()) {
                                Text("Henüz biletiniz yok.")
                            } else {
                                LazyColumn(
                                    modifier = Modifier.fillMaxSize(),
                                    contentPadding = PaddingValues(16.dp),
                                    verticalArrangement = Arrangement.spacedBy(16.dp)
                                ) {
                                    items(tickets) { ticket ->
                                        TicketItem(ticket = ticket, onClick = { selectedTicket = ticket })
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
    
    if (selectedTicket != null) {
        QRCodeDialog(ticket = selectedTicket!!, onDismiss = { selectedTicket = null })
    }
}

@Composable
fun PurchasedProductItem(product: PurchasedProduct) {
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
            if (product.imageUrl != null) {
                AsyncImage(
                    model = product.imageUrl,
                    contentDescription = product.name,
                    modifier = Modifier
                        .size(60.dp)
                        .clip(RoundedCornerShape(8.dp)),
                    contentScale = ContentScale.Crop
                )
            } else {
                Box(
                    modifier = Modifier
                        .size(60.dp)
                        .clip(RoundedCornerShape(8.dp))
                        .background(Color.LightGray),
                    contentAlignment = Alignment.Center
                ) {
                   // Placeholder if needed
                }
            }
            
            Spacer(modifier = Modifier.width(16.dp))
            
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = product.name,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = "${product.quantity} Adet • ${product.price} ₺",
                    style = MaterialTheme.typography.bodyMedium
                )
                 product.purchaseDate?.let {
                    Text(
                        text = "Tarih: $it", // Date formatting could be improved
                        style = MaterialTheme.typography.bodySmall,
                        color = Color.Gray
                    ) 
                 }
            }
            
            // Hazırlanıyor etiketi
            Surface(
                shape = RoundedCornerShape(4.dp),
                color = Color(0xFFFF9800),
                shadowElevation = 2.dp
            ) {
                Text(
                    text = "Hazırlanıyor",
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                    style = MaterialTheme.typography.labelSmall,
                    color = Color.White,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}
// Existing TicketItem and QRCodeDialog from previous MyTicketsScreen can be reused or kept here.
// Since MyTicketsScreen.kt gets overwritten, I will include them here again.

@Composable
fun TicketItem(ticket: com.example.eventstore.domain.model.Ticket, onClick: () -> Unit) {
    // Random saat oluştur (her kart için aynı kalması için ticket.id'ye göre seed kullanılıyor)
    val randomHour = remember(ticket.id) { (ticket.id.hashCode().absoluteValue % 12 + 10) }
    val randomMinute = remember(ticket.id) { (ticket.id.hashCode().absoluteValue % 60) }
    val timeString = String.format("%02d:%02d", randomHour, randomMinute)
    
    // Tarih formatını dönüştür (ISO format varsayarak)
    val formattedDate = remember(ticket.eventDate) {
        try {
            ticket.eventDate?.let { dateStr ->
                // "2025-03-20T14:00:00+00:00" formatından "DD/MM/YYYY" formatına
                val parts = dateStr.substringBefore("T").split("-")
                if (parts.size == 3) {
                    "${parts[2]}/${parts[1]}/${parts[0]}"
                } else {
                    dateStr
                }
            } ?: "Tarih Yok"
        } catch (e: Exception) {
            ticket.eventDate ?: "Tarih Yok"
        }
    }
    
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        shape = RoundedCornerShape(12.dp)
    ) {
        Column(
            modifier = Modifier.fillMaxWidth()
        ) {
            // Event Image at top
            if (ticket.eventImageUrl != null) {
                AsyncImage(
                    model = ticket.eventImageUrl,
                    contentDescription = ticket.eventTitle,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(180.dp)
                        .clip(RoundedCornerShape(topStart = 12.dp, topEnd = 12.dp)),
                    contentScale = ContentScale.Crop
                )
            }
            
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.Top
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = ticket.eventTitle ?: "Etkinlik Adı Yok",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = Color.Black
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = ticket.eventClubName ?: "",
                            style = MaterialTheme.typography.bodySmall,
                            color = Color.Gray
                        )
                    }
                    
                    Box(
                        modifier = Modifier
                            .background(
                                color = if (ticket.isUsed) Color(0xFFFFEBEE) else Color(0xFF08A250).copy(alpha = 0.1f),
                                shape = RoundedCornerShape(8.dp)
                            )
                            .padding(horizontal = 12.dp, vertical = 6.dp)
                    ) {
                        Text(
                            text = if (ticket.isUsed) "Kullanıldı" else "Aktif",
                            color = if (ticket.isUsed) Color(0xFFD32F2F) else Color(0xFF08A250),
                            fontWeight = FontWeight.Bold,
                            style = MaterialTheme.typography.labelMedium
                        )
                    }
                }
                
                Spacer(modifier = Modifier.height(12.dp))
                
                Divider(color = Color(0xFFEEEEEE), thickness = 1.dp)
                
                Spacer(modifier = Modifier.height(12.dp))
                
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column {
                        Text(
                            text = "$formattedDate  •  $timeString",
                            style = MaterialTheme.typography.bodyMedium,
                            color = Color.Black,
                            fontWeight = FontWeight.Medium
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = ticket.eventLocation ?: "Konum Yok",
                            style = MaterialTheme.typography.bodySmall,
                            color = Color.Gray
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun QRCodeDialog(ticket: com.example.eventstore.domain.model.Ticket, onDismiss: () -> Unit) {
    val qrBitmap = remember(ticket.id) {
        QRCodeGenerator.generateQRCode(ticket.id)
    }
    val primaryGreen = Color(0xFF08A250)
    
    Dialog(onDismissRequest = onDismiss) {
        Card(
            shape = RoundedCornerShape(24.dp),
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
                .shadow(8.dp, RoundedCornerShape(24.dp)),
            colors = CardDefaults.cardColors(containerColor = Color.White),
            elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
        ) {
            Column(
                modifier = Modifier.padding(28.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                // Title with accent color
                Text(
                    text = "Bilet QR Kodu",
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold,
                    color = primaryGreen
                )
                Spacer(modifier = Modifier.height(8.dp))
                
                // Decorative line under title
                Box(
                    modifier = Modifier
                        .width(60.dp)
                        .height(3.dp)
                        .background(primaryGreen, RoundedCornerShape(2.dp))
                )
                
                Spacer(modifier = Modifier.height(28.dp))
                
                // QR Code with border
                if (qrBitmap != null) {
                    Card(
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier
                            .size(320.dp)
                            .padding(4.dp),
                        colors = CardDefaults.cardColors(containerColor = Color.White),
                        border = BorderStroke(2.dp, primaryGreen.copy(alpha = 0.2f))
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(4.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Image(
                                bitmap = qrBitmap.asImageBitmap(),
                                contentDescription = "QR Code",
                                modifier = Modifier.fillMaxSize()
                            )
                        }
                    }
                } else {
                    Card(
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier
                            .size(320.dp)
                            .padding(4.dp),
                        colors = CardDefaults.cardColors(containerColor = Color(0xFFFFEBEE)),
                        border = BorderStroke(2.dp, Color(0xFFD32F2F).copy(alpha = 0.3f))
                    ) {
                        Box(
                            modifier = Modifier.fillMaxSize(),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                "QR Kod oluşturulamadı",
                                color = Color(0xFFD32F2F),
                                style = MaterialTheme.typography.bodyMedium,
                                fontWeight = FontWeight.Medium
                            )
                        }
                    }
                }
                
                Spacer(modifier = Modifier.height(20.dp))
                
                // Ticket ID with improved styling
                Card(
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = primaryGreen.copy(alpha = 0.08f)),
                    border = BorderStroke(1.dp, primaryGreen.copy(alpha = 0.15f))
                ) {
                    Text(
                        text = ticket.id,
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
                        style = MaterialTheme.typography.bodySmall,
                        color = primaryGreen.copy(alpha = 0.8f),
                        fontWeight = FontWeight.Medium,
                        maxLines = 1
                    )
                }
                
                Spacer(modifier = Modifier.height(28.dp))
                
                // Close button with theme color
                Button(
                    onClick = onDismiss,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = primaryGreen,
                        contentColor = Color.White
                    ),
                    shape = RoundedCornerShape(12.dp),
                    elevation = ButtonDefaults.buttonElevation(
                        defaultElevation = 4.dp,
                        pressedElevation = 2.dp
                    )
                ) {
                    Text(
                        text = "Kapat",
                        style = MaterialTheme.typography.bodyLarge,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }
        }
    }
}
