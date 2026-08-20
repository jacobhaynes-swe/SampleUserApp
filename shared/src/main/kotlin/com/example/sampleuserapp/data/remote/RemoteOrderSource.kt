package com.example.sampleuserapp.data.remote

import com.example.sampleuserapp.domain.Order

interface RemoteOrderSource {
    suspend fun getOrders(page: Int? = null, limit: Int? = null, sort: String? = null, query: String? = null): List<Order>
    suspend fun addOrder(order: Order): Order
    suspend fun voidOrder(orderNumber: Int)
}
