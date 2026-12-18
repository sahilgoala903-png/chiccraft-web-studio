package com.example.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface FashionDao {
    @Query("SELECT * FROM wishlist_items ORDER BY addedAt DESC")
    fun observeWishlist(): Flow<List<WishlistEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertWishlist(item: WishlistEntity)

    @Query("DELETE FROM wishlist_items WHERE productId = :productId")
    suspend fun deleteWishlistById(productId: String)

    @Query("SELECT * FROM bag_items ORDER BY id DESC")
    fun observeBag(): Flow<List<BagItemEntity>>

    @Query("SELECT * FROM bag_items WHERE productId = :productId AND size = :size AND colorName = :colorName LIMIT 1")
    suspend fun findBagItem(productId: String, size: String, colorName: String): BagItemEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertBagItem(item: BagItemEntity)

    @Update
    suspend fun updateBagItem(item: BagItemEntity)

    @Query("DELETE FROM bag_items WHERE id = :id")
    suspend fun deleteBagItemById(id: Long)

    @Query("DELETE FROM bag_items")
    suspend fun clearBag()

    @Transaction
    @Query("SELECT * FROM orders ORDER BY orderedAtMillis DESC")
    fun observeOrders(): Flow<List<OrderWithItems>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertOrder(order: OrderEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertOrderItems(items: List<OrderItemEntity>)

    @Query(
        "UPDATE orders SET status = :status, requestType = :requestType, requestReason = :requestReason, exchangeSize = :exchangeSize WHERE orderNumber = :orderNumber"
    )
    suspend fun updateOrderRequest(
        orderNumber: String,
        status: String,
        requestType: String,
        requestReason: String,
        exchangeSize: String
    )

    @Transaction
    suspend fun insertOrderWithItems(order: OrderEntity, items: List<OrderItemEntity>) {
        insertOrder(order)
        insertOrderItems(items)
    }
}
