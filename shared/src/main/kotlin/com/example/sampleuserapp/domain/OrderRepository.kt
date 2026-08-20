package com.example.sampleuserapp.domain

import androidx.paging.PagingData
import kotlinx.coroutines.flow.Flow

interface OrderRepository {
    val isOnline: Flow<Boolean>
    fun getOrders(sortOrder: OrderSortOrder, searchQuery: String = ""): Flow<PagingData<Order>>
    fun getOrderById(orderNumber: Int): Flow<Order?>
    suspend fun addOrder(order: Order)
    suspend fun voidOrder(orderNumber: Int)
    suspend fun syncPendingOrders()
}
