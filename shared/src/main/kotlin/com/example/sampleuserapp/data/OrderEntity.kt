package com.example.sampleuserapp.data

import androidx.room.Embedded
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.PrimaryKey
import androidx.room.Relation
import com.example.sampleuserapp.domain.Order
import com.example.sampleuserapp.domain.OrderItem

@Entity(tableName = "orders")
data class OrderEntity(
    @PrimaryKey(autoGenerate = true)
    val orderNumber: Int = 0,
    val syncId: String,
    val customerName: String,
    val total: Double,
    val status: String,
    val isSyncPending: Boolean = false
)

@Entity(
    tableName = "order_items",
    foreignKeys = [
        ForeignKey(
            entity = OrderEntity::class,
            parentColumns = ["orderNumber"],
            childColumns = ["orderNumber"],
            onDelete = ForeignKey.CASCADE
        )
    ]
)
data class OrderItemEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,
    val orderNumber: Int,
    val productName: String,
    val quantity: Int,
    val price: Double
)

data class OrderWithItems(
    @Embedded val order: OrderEntity,
    @Relation(
        parentColumn = "orderNumber",
        entityColumn = "orderNumber"
    )
    val items: List<OrderItemEntity>
)

fun OrderWithItems.toDomain(): Order {
    return Order(
        orderNumber = order.orderNumber,
        syncId = order.syncId,
        customerName = order.customerName,
        total = order.total,
        status = order.status,
        isSyncPending = order.isSyncPending,
        items = items.map { it.toDomain() }
    )
}

fun OrderItemEntity.toDomain(): OrderItem {
    return OrderItem(
        id = id,
        productName = productName,
        quantity = quantity,
        price = price
    )
}

fun Order.toEntity(): OrderEntity {
    return OrderEntity(
        orderNumber = orderNumber,
        syncId = syncId,
        customerName = customerName,
        total = total,
        status = status,
        isSyncPending = isSyncPending
    )
}

fun OrderItem.toEntity(orderNumber: Int): OrderItemEntity {
    return OrderItemEntity(
        id = id,
        orderNumber = orderNumber,
        productName = productName,
        quantity = quantity,
        price = price
    )
}
