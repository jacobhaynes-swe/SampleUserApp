package com.example.sampleuserapp.domain

import java.util.UUID

data class OrderItem(
    val id: Int = 0,
    val productName: String,
    val quantity: Int,
    val price: Double
)

data class Order(
    val orderNumber: Int = 0,
    val syncId: String = UUID.randomUUID().toString(),
    val customerName: String,
    val items: List<OrderItem>,
    val total: Double,
    val status: String,
    val isSyncPending: Boolean = false
)
