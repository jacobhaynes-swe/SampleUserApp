package com.example.sampleuserapp.ui

sealed class Screen {
    object OrdersList : Screen()
    object AddOrder : Screen()
    data class OrderDetail(val orderNumber: Int) : Screen()
}
