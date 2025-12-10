package com.example.eventstore.ui.component

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.eventstore.domain.model.Event

/**
 * Event Card Component
 * Event listesinde kullanılacak card componenti
 */
@Composable
fun EventCard(
    event: Event,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        onClick = onClick,
        modifier = modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(16.dp)
        ) {
            // Event Title
            Text(
                text = event.title,
                style = MaterialTheme.typography.titleLarge
            )
            
            Spacer(modifier = Modifier.height(8.dp))
            
            // Event Description
            Text(
                text = event.description,
                style = MaterialTheme.typography.bodyMedium,
                maxLines = 2
            )
            
            Spacer(modifier = Modifier.height(12.dp))
            
            // Event Details
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column {
                    Text(
                        text = "Tarih: ${event.date}",
                        style = MaterialTheme.typography.bodySmall
                    )
                    Text(
                        text = "Konum: ${event.location}",
                        style = MaterialTheme.typography.bodySmall
                    )
                }
                
                // Ticket Price
                Text(
                    text = if (event.ticketPrice == 0.0) "Ücretsiz" else "${event.ticketPrice} ₺",
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.primary
                )
            }
        }
    }
}

