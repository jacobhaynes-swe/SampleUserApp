package com.example.sampleuserapp.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.sampleuserapp.domain.Order
import com.example.sampleuserapp.domain.OrderRepository
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class OrderDetailViewModel(
    private val orderNumber: Int,
    private val repository: OrderRepository
) : ViewModel() {

    val order: StateFlow<Order?> = repository.getOrderById(orderNumber)
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = null
        )

    val isOnline: StateFlow<Boolean> = repository.isOnline
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), true)

    fun voidOrder(onComplete: () -> Unit) {
        viewModelScope.launch {
            try {
                repository.voidOrder(orderNumber)
                onComplete()
            } catch (e: Exception) {
                // Handle error
            }
        }
    }
}
