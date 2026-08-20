package com.example.sampleuserapp.data

import androidx.paging.ExperimentalPagingApi
import androidx.paging.LoadType
import androidx.paging.PagingState
import androidx.paging.RemoteMediator
import com.example.sampleuserapp.data.remote.RemoteOrderSource
import com.example.sampleuserapp.domain.OrderSortOrder

@OptIn(ExperimentalPagingApi::class)
class OrderRemoteMediator(
    private val database: AppDatabase,
    private val remoteSource: RemoteOrderSource,
    private val sortOrder: OrderSortOrder,
    private val searchQuery: String = ""
) : RemoteMediator<Int, OrderWithItems>() {

    override suspend fun load(
        loadType: LoadType,
        state: PagingState<Int, OrderWithItems>
    ): MediatorResult {
        return try {
            val page = when (loadType) {
                LoadType.REFRESH -> 1
                LoadType.PREPEND -> return MediatorResult.Success(endOfPaginationReached = true)
                LoadType.APPEND -> {
                    val remoteKey = database.getRemoteKeyDao().getRemoteKey("order_list")
                    remoteKey?.nextKey ?: return MediatorResult.Success(endOfPaginationReached = true)
                }
            }

            val limit = state.config.pageSize
            val sortParam = when (sortOrder) {
                OrderSortOrder.ORDER_NUMBER_ASC -> "number_asc"
                OrderSortOrder.ORDER_NUMBER_DESC -> "number_desc"
                OrderSortOrder.CUSTOMER_NAME_ASC -> "name_asc"
                OrderSortOrder.CUSTOMER_NAME_DESC -> "name_desc"
            }
            
            val orders = remoteSource.getOrders(page = page, limit = limit, sort = sortParam, query = searchQuery)

            if (loadType == LoadType.REFRESH) {
                database.getOrderDao().clearSyncedOrders()
                database.getRemoteKeyDao().deleteRemoteKey("order_list")
            }
            
            val nextKey = if (orders.isEmpty()) null else page + 1
            database.getRemoteKeyDao().insert(RemoteKey("order_list", nextKey))
            
            orders.forEach { serverOrder ->
                val localOrder = database.getOrderDao().getOrderBySyncId(serverOrder.syncId)
                if (localOrder != null && localOrder.orderNumber != serverOrder.orderNumber) {
                    database.getOrderDao().delete(localOrder.orderNumber)
                }
                
                val orderId = database.getOrderDao().insertOrder(serverOrder.toEntity().copy(isSyncPending = false))
                database.getOrderDao().insertItems(serverOrder.items.map { it.toEntity(orderId.toInt()) })
            }

            MediatorResult.Success(endOfPaginationReached = orders.isEmpty())
        } catch (e: Exception) {
            println("OrderRemoteMediator Error: ${e.message}")
            MediatorResult.Error(e)
        }
    }
}
