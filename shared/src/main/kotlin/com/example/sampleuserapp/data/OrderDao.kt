package com.example.sampleuserapp.data

import androidx.paging.PagingSource
import androidx.room.*
import kotlinx.coroutines.flow.Flow

@Dao
interface OrderDao {
    @Transaction
    @Query("SELECT * FROM orders WHERE customerName LIKE '%' || :query || '%' OR CAST(orderNumber AS TEXT) LIKE '%' || :query || '%' ORDER BY orderNumber ASC")
    fun getOrdersSortedByNumberAsc(query: String): PagingSource<Int, OrderWithItems>

    @Transaction
    @Query("SELECT * FROM orders WHERE customerName LIKE '%' || :query || '%' OR CAST(orderNumber AS TEXT) LIKE '%' || :query || '%' ORDER BY orderNumber DESC")
    fun getOrdersSortedByNumberDesc(query: String): PagingSource<Int, OrderWithItems>

    @Transaction
    @Query("SELECT * FROM orders WHERE customerName LIKE '%' || :query || '%' OR CAST(orderNumber AS TEXT) LIKE '%' || :query || '%' ORDER BY customerName COLLATE NOCASE ASC")
    fun getOrdersSortedByNameAsc(query: String): PagingSource<Int, OrderWithItems>

    @Transaction
    @Query("SELECT * FROM orders WHERE customerName LIKE '%' || :query || '%' OR CAST(orderNumber AS TEXT) LIKE '%' || :query || '%' ORDER BY customerName COLLATE NOCASE DESC")
    fun getOrdersSortedByNameDesc(query: String): PagingSource<Int, OrderWithItems>

    @Transaction
    @Query("SELECT * FROM orders WHERE orderNumber = :orderNumber")
    fun getOrderById(orderNumber: Int): Flow<OrderWithItems?>

    @Query("SELECT * FROM orders WHERE syncId = :syncId")
    suspend fun getOrderBySyncId(syncId: String): OrderEntity?

    @Transaction
    @Query("SELECT * FROM orders WHERE isSyncPending = 1")
    suspend fun getPendingOrders(): List<OrderWithItems>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertOrder(order: OrderEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertItems(items: List<OrderItemEntity>)

    @Query("DELETE FROM orders WHERE orderNumber = :orderNumber")
    suspend fun delete(orderNumber: Int)

    @Query("DELETE FROM orders WHERE syncId = :syncId")
    suspend fun deleteBySyncId(syncId: String)

    @Query("DELETE FROM orders WHERE isSyncPending = 0")
    suspend fun clearSyncedOrders()

    @Query("DELETE FROM orders")
    suspend fun clearAll()
}
