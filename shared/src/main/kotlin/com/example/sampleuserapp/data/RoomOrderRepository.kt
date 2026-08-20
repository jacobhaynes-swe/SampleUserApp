package com.example.sampleuserapp.data

import androidx.paging.*
import com.example.sampleuserapp.data.remote.RemoteOrderSource
import com.example.sampleuserapp.domain.OrderRepository
import com.example.sampleuserapp.domain.OrderSortOrder
import com.example.sampleuserapp.domain.ConnectivityObserver
import com.example.sampleuserapp.domain.Order
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map

class RoomOrderRepository(
    private val database: AppDatabase,
    private val remoteSource: RemoteOrderSource,
    private val connectivityObserver: ConnectivityObserver
) : OrderRepository {
    
    private val orderDao = database.getOrderDao()

    override val isOnline: Flow<Boolean> = connectivityObserver.isOnline

    @OptIn(ExperimentalPagingApi::class)
    override fun getOrders(sortOrder: OrderSortOrder, searchQuery: String): Flow<PagingData<Order>> {
        return Pager(
            config = PagingConfig(
                pageSize = 20,
                prefetchDistance = 5,
                enablePlaceholders = false
            ),
            remoteMediator = OrderRemoteMediator(database, remoteSource, sortOrder, searchQuery),
            pagingSourceFactory = {
                when (sortOrder) {
                    OrderSortOrder.ORDER_NUMBER_ASC -> orderDao.getOrdersSortedByNumberAsc(searchQuery)
                    OrderSortOrder.ORDER_NUMBER_DESC -> orderDao.getOrdersSortedByNumberDesc(searchQuery)
                    OrderSortOrder.CUSTOMER_NAME_ASC -> orderDao.getOrdersSortedByNameAsc(searchQuery)
                    OrderSortOrder.CUSTOMER_NAME_DESC -> orderDao.getOrdersSortedByNameDesc(searchQuery)
                }
            }
        ).flow.map { pagingData ->
            pagingData.map { it.toDomain() }
        }
    }

    override fun getOrderById(orderNumber: Int): Flow<Order?> {
        return orderDao.getOrderById(orderNumber).map { it?.toDomain() }
    }

    override suspend fun addOrder(order: Order) {
        val currentlyOnline = connectivityObserver.isOnline.first()
        
        if (currentlyOnline) {
            try {
                val remoteOrder = remoteSource.addOrder(order)
                orderDao.deleteBySyncId(order.syncId)
                val orderId = orderDao.insertOrder(remoteOrder.toEntity().copy(isSyncPending = false))
                orderDao.insertItems(remoteOrder.items.map { it.toEntity(orderId.toInt()) })
            } catch (e: Exception) {
                val orderId = orderDao.insertOrder(order.toEntity().copy(isSyncPending = true))
                orderDao.insertItems(order.items.map { it.toEntity(orderId.toInt()) })
            }
        } else {
            val orderId = orderDao.insertOrder(order.toEntity().copy(isSyncPending = true))
            orderDao.insertItems(order.items.map { it.toEntity(orderId.toInt()) })
        }
    }

    override suspend fun voidOrder(orderNumber: Int) {
        val currentlyOnline = connectivityObserver.isOnline.first()
        if (!currentlyOnline) {
            throw IllegalStateException("Cannot void orders while offline")
        }
        
        remoteSource.voidOrder(orderNumber)
        // Refresh local data by deleting and letting mediator refetch or just update status
        // For simplicity in this mock, we'll just update the local status if we had a direct update method
        // But the requirement says "must call POST /orders/{order_number}/void" and it's disabled offline.
        // We'll just assume the remote source success means we can update locally or it will be updated on next sync.
        // Let's add a quick update status to DAO or just delete local to force refresh.
        orderDao.delete(orderNumber) 
    }

    override suspend fun syncPendingOrders() {
        val pendingOrders = orderDao.getPendingOrders()
        if (pendingOrders.isEmpty()) return

        pendingOrders.forEach { localWithItems ->
            try {
                val remoteOrder = remoteSource.addOrder(localWithItems.toDomain())
                orderDao.deleteBySyncId(localWithItems.order.syncId)
                val orderId = orderDao.insertOrder(remoteOrder.toEntity().copy(isSyncPending = false))
                orderDao.insertItems(remoteOrder.items.map { it.toEntity(orderId.toInt()) })
            } catch (e: Exception) {
                // Keep pending
            }
        }
    }
}
