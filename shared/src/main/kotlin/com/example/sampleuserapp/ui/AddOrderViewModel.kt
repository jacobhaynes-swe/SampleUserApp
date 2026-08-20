package com.example.sampleuserapp.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.sampleuserapp.domain.Order
import com.example.sampleuserapp.domain.OrderRepository
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class AddOrderViewModel(private val repository: OrderRepository) : ViewModel() {

    val isOnline: StateFlow<Boolean> = repository.isOnline
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), true)

    fun addOrder(customerName: String, onComplete: () -> Unit) {
        viewModelScope.launch {
            repository.addOrder(Order(
                customerName = customerName,
                items = emptyList(),
                total = 0.0,
                status = "NEW"
            ))
            onComplete()
        }
    }
}
