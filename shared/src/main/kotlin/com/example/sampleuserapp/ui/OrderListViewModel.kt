package com.example.sampleuserapp.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.paging.PagingData
import androidx.paging.cachedIn
import com.example.sampleuserapp.domain.Order
import com.example.sampleuserapp.domain.OrderRepository
import com.example.sampleuserapp.domain.OrderSortOrder
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

class OrderListViewModel(private val repository: OrderRepository) : ViewModel() {

    private val _sortOrder = MutableStateFlow(OrderSortOrder.ORDER_NUMBER_DESC)
    val sortOrder: StateFlow<OrderSortOrder> = _sortOrder

    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery

    val isOnline: StateFlow<Boolean> = repository.isOnline
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), true)

    @OptIn(ExperimentalCoroutinesApi::class)
    val orders: Flow<PagingData<Order>> = combine(_sortOrder, _searchQuery) { order, query ->
        Pair(order, query)
    }.flatMapLatest { (order, query) ->
        repository.getOrders(order, query)
    }.cachedIn(viewModelScope)

    init {
        var wasOffline = false
        viewModelScope.launch {
            isOnline.collect { online ->
                if (online && wasOffline) {
                    repository.syncPendingOrders()
                }
                wasOffline = !online
            }
        }
    }

    fun onSearchQueryChanged(query: String) {
        _searchQuery.value = query
    }

    fun toggleNumberSort() {
        _sortOrder.value = if (_sortOrder.value == OrderSortOrder.ORDER_NUMBER_ASC) {
            OrderSortOrder.ORDER_NUMBER_DESC
        } else {
            OrderSortOrder.ORDER_NUMBER_ASC
        }
    }

    fun toggleNameSort() {
        _sortOrder.value = if (_sortOrder.value == OrderSortOrder.CUSTOMER_NAME_ASC) {
            OrderSortOrder.CUSTOMER_NAME_DESC
        } else {
            OrderSortOrder.CUSTOMER_NAME_ASC
        }
    }
}
