package com.example.sampleuserapp.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.paging.LoadState
import androidx.paging.compose.collectAsLazyPagingItems
import com.example.sampleuserapp.domain.OrderSortOrder

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun OrderListView(
    viewModel: OrderListViewModel,
    onAddOrderClick: () -> Unit,
    onOrderClick: (Int) -> Unit
) {
    val pagingItems = viewModel.orders.collectAsLazyPagingItems()
    val currentSortOrder by viewModel.sortOrder.collectAsState()
    val searchQuery by viewModel.searchQuery.collectAsState()
    val isOnline by viewModel.isOnline.collectAsState()

    Scaffold(
        topBar = {
            TopAppBar(title = { Text("Clover Sport Orders") })
        },
        floatingActionButton = {
            FloatingActionButton(onClick = onAddOrderClick) {
                Text("+")
            }
        }
    ) { padding ->
        Column(modifier = Modifier.padding(padding).padding(16.dp)) {
            // Offline banner
            if (!isOnline) {
                Text(
                    text = "Offline Mode - Data is cached",
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(Color.Red.copy(alpha = 0.7f))
                        .padding(8.dp),
                    color = Color.White,
                    style = MaterialTheme.typography.labelSmall
                )
                Spacer(modifier = Modifier.height(8.dp))
            }

            // Search Bar
            OutlinedTextField(
                value = searchQuery,
                onValueChange = { viewModel.onSearchQueryChanged(it) },
                label = { Text("Search by customer or #") },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true
            )
            
            Spacer(modifier = Modifier.height(8.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("Orders", style = MaterialTheme.typography.titleMedium)
                
                Row {
                    FilterChip(
                        selected = currentSortOrder == OrderSortOrder.ORDER_NUMBER_ASC || currentSortOrder == OrderSortOrder.ORDER_NUMBER_DESC,
                        onClick = { viewModel.toggleNumberSort() },
                        label = { 
                            val icon = if (currentSortOrder == OrderSortOrder.ORDER_NUMBER_DESC) "↓" else "↑"
                            Text("Num $icon") 
                        }
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    FilterChip(
                        selected = currentSortOrder == OrderSortOrder.CUSTOMER_NAME_ASC || currentSortOrder == OrderSortOrder.CUSTOMER_NAME_DESC,
                        onClick = { viewModel.toggleNameSort() },
                        label = { 
                            val icon = if (currentSortOrder == OrderSortOrder.CUSTOMER_NAME_DESC) "↓" else "↑"
                            Text("Name $icon") 
                        }
                    )
                }
            }
            
            Spacer(modifier = Modifier.height(16.dp))
            
            // Handle Initial Loading
            if (pagingItems.loadState.refresh is LoadState.Loading && pagingItems.itemCount == 0) {
                Box(modifier = Modifier.fillMaxWidth().height(200.dp), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator()
                }
            } 

            // Always show the list if we have cached data
            LazyColumn(modifier = Modifier.fillMaxSize()) {
                items(pagingItems.itemCount) { index ->
                    val order = pagingItems[index]
                    if (order != null) {
                        ListItem(
                            headlineContent = { 
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Text("Order #${order.orderNumber} - ${order.customerName}")
                                    if (order.isSyncPending) {
                                        Spacer(modifier = Modifier.width(8.dp))
                                        Text("(Pending)", style = MaterialTheme.typography.labelSmall, color = Color(0xFFFFA500))
                                    }
                                }
                            },
                            supportingContent = { 
                                Column {
                                    Text("Status: ${order.status}")
                                    Text("Total: $${order.total}")
                                }
                            },
                            modifier = Modifier.clickable { onOrderClick(order.orderNumber) }
                        )
                        HorizontalDivider()
                    }
                }
                
                if (pagingItems.loadState.append is LoadState.Loading) {
                    item {
                        Box(modifier = Modifier.fillMaxWidth().padding(16.dp), contentAlignment = Alignment.Center) {
                            CircularProgressIndicator()
                        }
                    }
                }
            }
        }
    }
}
