package com.example.data.local

import androidx.room.Embedded
import androidx.room.Entity
import androidx.room.PrimaryKey
import androidx.room.Relation

@Entity(tableName = "wishlist_items")
data class WishlistEntity(
    @PrimaryKey val productId: String,
    val addedAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "bag_items")
data class BagItemEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val productId: String,
    val size: String,
    val colorName: String,
    val quantity: Int,
    val customTitle: String? = null,
    val customPriceInr: Int? = null,
    val customImageBase64: String? = null
)

@Entity(tableName = "orders")
data class OrderEntity(
    @PrimaryKey val orderNumber: String,
    val firestoreDocId: String = "",
    val customerName: String,
    val phone: String = "",
    val address: String = "",
    val city: String = "",
    val state: String = "",
    val pinCode: String = "",
    val itemCount: Int,
    val totalPayableInr: Int,
    val deliveryLabel: String,
    val paymentMethodTitle: String,
    val paymentMethod: String = "COD",
    val paymentStatus: String = "Pay on Delivery",
    val status: String,
    val orderedAtMillis: Long,
    val deliveredAtMillis: Long = 0L,
    val requestType: String = "",
    val requestReason: String = "",
    val exchangeSize: String = ""
)

@Entity(tableName = "order_items")
data class OrderItemEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val orderNumber: String,
    val productId: String,
    val title: String,
    val priceInr: Int,
    val imageRes: Int? = null,
    val imageBase64: String? = null,
    val size: String,
    val colorName: String,
    val quantity: Int
)

data class OrderWithItems(
    @Embedded val order: OrderEntity,
    @Relation(
        parentColumn = "orderNumber",
        entityColumn = "orderNumber"
    )
    val items: List<OrderItemEntity>
)
