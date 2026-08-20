package com.example.sampleuserapp.ui

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun OrderDetailView(
    viewModel: OrderDetailViewModel,
    onBack: () -> Unit
) {
    val order by viewModel.order.collectAsState()
    val isOnline by viewModel.isOnline.collectAsState()

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Order Details") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Text("<")
                    }
                }
            )
        }
    ) { padding ->
        Column(modifier = Modifier.padding(padding).padding(16.dp)) {
            order?.let { o ->
                Text("Order #${o.orderNumber}", style = MaterialTheme.typography.headlineMedium)
                Text("Customer: ${o.customerName}", style = MaterialTheme.typography.bodyLarge)
                Text("Status: ${o.status}", style = MaterialTheme.typography.bodyMedium)
                
                Spacer(modifier = Modifier.height(16.dp))
                
                Text("Items:", style = MaterialTheme.typography.titleLarge)
                LazyColumn(modifier = Modifier.weight(1f)) {
                    items(o.items) { item ->
                        ListItem(
                            headlineContent = { Text(item.productName) },
                            supportingContent = { Text("Qty: ${item.quantity} x $${item.price}") },
                            trailingContent = { Text("$${item.quantity * item.price}") }
                        )
                    }
                }
                
                HorizontalDivider()
                Spacer(modifier = Modifier.height(8.dp))
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text("Total:", style = MaterialTheme.typography.headlineSmall)
                    Text("$${o.total}", style = MaterialTheme.typography.headlineSmall)
                }

                Spacer(modifier = Modifier.height(32.dp))
                
                if (!isOnline) {
                    Text(
                        text = "Voiding is disabled while offline.",
                        color = MaterialTheme.colorScheme.error,
                        style = MaterialTheme.typography.bodySmall
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                }

                Button(
                    onClick = {
                        viewModel.voidOrder {
                            onBack()
                        }
                    },
                    enabled = isOnline && o.status != "VOIDED",
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.error,
                        disabledContainerColor = MaterialTheme.colorScheme.error.copy(alpha = 0.3f)
                    ),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(if (o.status == "VOIDED") "Order Voided" else "Void Order")
                }
            } ?: run {
                Text("Loading or Order not found...")
            }
        }
    }
}
