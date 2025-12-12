package com.example.eventstore.ui.screen

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.ShoppingCart
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.asPaddingValues
import coil.compose.AsyncImage
import com.example.eventstore.domain.model.Event
import com.example.eventstore.domain.model.Product
import com.example.eventstore.ui.viewmodel.ClubDetailViewModel
import org.koin.androidx.compose.koinViewModel

/**
 * Club Detail Screen
 * 
 * Kulüp detay sayfası - Ürünler ve Etkinlikler sekmeli görünüm
 */
import androidx.compose.ui.platform.LocalContext
import android.widget.Toast
import com.example.eventstore.ui.viewmodel.OrderViewModel
import com.example.eventstore.ui.viewmodel.OrderEvent
import com.example.eventstore.data.remote.dto.OrderItemDto
import com.example.eventstore.ui.viewmodel.AuthViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ClubDetailScreen(
    clubId: String,
    onBackPressed: () -> Unit,
    onNavigateToPayment: (String, String, String, Double) -> Unit, // itemId, itemType, itemName, price
    onNavigateToSuccess: () -> Unit = {},
    viewModel: ClubDetailViewModel = koinViewModel(),
    authViewModel: AuthViewModel = koinViewModel(),
    orderViewModel: OrderViewModel = koinViewModel()
) {
    val club by viewModel.club.collectAsState()
    val products by viewModel.products.collectAsState()
    val events by viewModel.events.collectAsState()
    val isLoading by viewModel.isLoading.collectAsState()
    val errorMessage by viewModel.errorMessage.collectAsState()
    
    val authState by authViewModel.authState.collectAsState()
    
    var selectedTabIndex by remember { mutableStateOf(0) }
    
    // Kulüp detayını yükle
    LaunchedEffect(clubId) {
        viewModel.loadClubDetails(clubId)
    }

    // Listen for free event order completion
    LaunchedEffect(Unit) {
        orderViewModel.orderEvent.collect { event ->
            when (event) {
                is OrderEvent.Success -> {
                    onNavigateToSuccess()
                }
                else -> {}
            }
        }
    }

    // Helper to buy product
    fun buyProduct(product: Product) {
        if (product.price == 0.0 && authState.userId != null) {
            // Free product, directly place order
            val item = OrderItemDto(
                orderId = "",
                productId = product.id,
                eventId = null,
                quantity = 1,
                price = 0.0
            )
            orderViewModel.placeOrder(authState.userId!!, listOf(item), 0.0)
        } else {
            onNavigateToPayment(product.id, "product", product.name, product.price)
        }
    }

    // Helper to buy ticket
    fun buyTicket(event: Event) {
        if (event.ticketPrice == 0.0 && authState.userId != null) {
            // Free event, directly place order
            val item = OrderItemDto(
                orderId = "",
                productId = null,
                eventId = event.id,
                quantity = 1,
                price = 0.0
            )
            orderViewModel.placeOrder(authState.userId!!, listOf(item), 0.0)
        } else {
            onNavigateToPayment(event.id, "event", event.title, event.ticketPrice)
        }
    }
    
    Column(modifier = Modifier.fillMaxSize()) {
        CenterAlignedTopAppBar(
            title = { Text(club?.name ?: "Kulüp Detayı") },
            navigationIcon = {
                IconButton(onClick = onBackPressed) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = "Geri"
                    )
                }
            },
            modifier = Modifier.shadow(4.dp),
            windowInsets = WindowInsets.statusBars,
            colors = TopAppBarDefaults.centerAlignedTopAppBarColors(
                containerColor = Color(0xFFFEFEFE),
                titleContentColor = MaterialTheme.colorScheme.onPrimaryContainer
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
        
        Box(
            modifier = Modifier
                .fillMaxSize()
                .weight(1f)
        ) {
            when {
                isLoading -> {
                    CircularProgressIndicator(
                        modifier = Modifier.align(Alignment.Center),
                        color = Color(0xFF08A250)
                    )
                }
                
                errorMessage != null -> {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        Text(
                            text = errorMessage ?: "Bir hata oluştu",
                            style = MaterialTheme.typography.bodyLarge,
                            color = MaterialTheme.colorScheme.error
                        )
                        Spacer(modifier = Modifier.height(16.dp))
                        Button(onClick = { viewModel.loadClubDetails(clubId) }) {
                            Text("Tekrar Dene")
                        }
                    }
                }
                
                club == null -> {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        Text(
                            text = "Kulüp bulunamadı",
                            style = MaterialTheme.typography.bodyLarge
                        )
                        Spacer(modifier = Modifier.height(16.dp))
                        Button(onClick = onBackPressed) {
                            Text("Geri Dön")
                        }
                    }
                }
                
                else -> {
                    Column(modifier = Modifier.fillMaxSize()) {
                        // Tab Row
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
                                            "Etkinlikler",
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
                        
                        // Tab Content
                        when (selectedTabIndex) {
                            0 -> ProductsTab(products = products, onBuy = ::buyProduct)
                            1 -> EventsTab(events = events, onBuy = ::buyTicket)
                        }
                    }
                }
            }
        }
    }
}

/**
 * Products Tab
 * Ürünler sekmesi
 */
@Composable
fun ProductsTab(products: List<Product>, onBuy: (Product) -> Unit) {
    if (products.isEmpty()) {
        Box(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = "Henüz ürün bulunmuyor",
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    } else {
        LazyVerticalGrid(
            columns = GridCells.Fixed(2),
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            items(products) { product ->
                ProductCard(product = product, onBuy = { onBuy(product) })
            }
        }
    }
}

/**
 * Events Tab
 * Etkinlikler sekmesi
 */
@Composable
fun EventsTab(events: List<Event>, onBuy: (Event) -> Unit) {
    if (events.isEmpty()) {
        Box(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = "Henüz etkinlik bulunmuyor",
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    } else {
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            items(events) { event ->
                EventCard(event = event, onBuy = { onBuy(event) })
            }
        }
    }
}

/**
 * Product Card
 * Ürün kartı
 */
@Composable
fun ProductCard(product: Product, onBuy: () -> Unit) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .aspectRatio(0.75f),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(12.dp)
        ) {
            // Product Image
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
                    .clip(RoundedCornerShape(8.dp)),
                contentAlignment = Alignment.Center
            ) {
                if (product.imageUrl != null) {
                    AsyncImage(
                        model = product.imageUrl,
                        contentDescription = product.name,
                        modifier = Modifier.fillMaxSize(),
                        contentScale = ContentScale.Crop
                    )
                } else {
                    Icon(
                        imageVector = Icons.Default.ShoppingCart,
                        contentDescription = product.name,
                        modifier = Modifier.size(60.dp),
                        tint = Color.LightGray
                    )
                }
            }
            
            Spacer(modifier = Modifier.height(8.dp))
            
            // Product Name
            Text(
                text = product.name,
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
                color = Color.Black
            )
            
            Spacer(modifier = Modifier.height(4.dp))
            
            // Product Price
            Text(
                text = if (product.price == 0.0) "Ücretsiz" else "${product.price} ₺",
                style = MaterialTheme.typography.titleMedium,
                color = Color(0xFF08A250),
                fontWeight = FontWeight.Bold
            )
            
            Spacer(modifier = Modifier.height(8.dp))
            
            // Buy Button
            Button(
                onClick = onBuy,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(36.dp),
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF08A250)),
                contentPadding = PaddingValues(horizontal = 8.dp, vertical = 4.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.ShoppingCart,
                    contentDescription = if (product.price == 0.0) "Al" else "Satın Al",
                    modifier = Modifier.size(16.dp)
                )
                Spacer(modifier = Modifier.width(4.dp))
                Text(if (product.price == 0.0) "Al" else "Satın Al", style = MaterialTheme.typography.bodySmall)
            }
        }
    }
}

/**
 * Event Card
 * Etkinlik kartı
 */
@Composable
fun EventCard(event: Event, onBuy: () -> Unit) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
        ) {
            // Event Image
            if (event.imageUrl != null) {
                AsyncImage(
                    model = event.imageUrl,
                    contentDescription = event.title,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(180.dp)
                        .clip(RoundedCornerShape(8.dp)),
                    contentScale = ContentScale.Crop
                )
                Spacer(modifier = Modifier.height(12.dp))
            }
            
            // Event Title
            Text(
                text = event.title,
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                color = Color.Black
            )
            
            Spacer(modifier = Modifier.height(8.dp))
            
            // Event Description
            Text(
                text = event.description,
                style = MaterialTheme.typography.bodyMedium,
                color = Color.Gray,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
            
            Spacer(modifier = Modifier.height(12.dp))
            
            // Event Details
            Row(
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = Icons.Default.DateRange,
                    contentDescription = "Tarih",
                    tint = Color(0xFF08A250),
                    modifier = Modifier.size(16.dp)
                )
                Spacer(modifier = Modifier.width(4.dp))
                Text(
                    text = com.example.eventstore.utils.DateUtils.formatDate(event.date),
                    style = MaterialTheme.typography.bodySmall,
                    color = Color.Black
                )
            }
            
            Spacer(modifier = Modifier.height(4.dp))
            
            Row(
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = Icons.Default.LocationOn,
                    contentDescription = "Konum",
                    tint = Color(0xFF08A250),
                    modifier = Modifier.size(16.dp)
                )
                Spacer(modifier = Modifier.width(4.dp))
                Text(
                    text = event.location,
                    style = MaterialTheme.typography.bodySmall,
                    color = Color.Black
                )
            }
            
            Spacer(modifier = Modifier.height(12.dp))
            
            // Price and Button Row
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = if (event.ticketPrice == 0.0) "Ücretsiz" else "${event.ticketPrice} ₺",
                    style = MaterialTheme.typography.titleLarge,
                    color = Color(0xFF08A250),
                    fontWeight = FontWeight.Bold
                )
                
                Button(
                    onClick = onBuy,
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF08A250)),
                    modifier = Modifier.height(40.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.DateRange,
                        contentDescription = if (event.ticketPrice == 0.0) "Katıl" else "Bilet Al",
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(if (event.ticketPrice == 0.0) "Katıl" else "Bilet Al")
                }
            }
        }
    }
}

