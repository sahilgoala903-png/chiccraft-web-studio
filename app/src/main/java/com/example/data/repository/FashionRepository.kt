package com.example.data.repository

import com.example.data.catalog.FashionCatalog
import com.example.data.local.BagItemEntity
import com.example.data.local.FashionDao
import com.example.data.local.WishlistEntity
import com.example.data.model.BagLineItem
import com.example.data.model.FashionProduct
import com.example.data.model.LookbookStory
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class FashionRepository(private val dao: FashionDao) {

    val allProducts: List<FashionProduct> = FashionCatalog.products

    val lookbookStories: List<LookbookStory> = FashionCatalog.lookbookStories

    val wishlistIds: Flow<Set<String>> = dao.observeWishlist()
        .map { list -> list.map { it.productId }.toSet() }

    val bagItems: Flow<List<BagLineItem>> = dao.observeBag()
        .map { entities ->
            entities.mapNotNull { entity ->
                val product = FashionCatalog.findProduct(entity.productId) ?: return@mapNotNull null
                BagLineItem(
                    entityId = entity.id,
                    product = product,
                    size = entity.size,
                    colorName = entity.colorName,
                    quantity = entity.quantity
                )
            }
        }

    suspend fun toggleWishlist(productId: String, currentlySaved: Boolean) {
        if (currentlySaved) {
            dao.deleteWishlistById(productId)
        } else {
            dao.insertWishlist(WishlistEntity(productId = productId))
        }
    }

    suspend fun addToBag(productId: String, size: String, colorName: String) {
        val existing = dao.findBagItem(productId, size, colorName)
        if (existing != null) {
            dao.updateBagItem(existing.copy(quantity = existing.quantity + 1))
        } else {
            dao.insertBagItem(
                BagItemEntity(
                    productId = productId,
                    size = size,
                    colorName = colorName,
                    quantity = 1
                )
            )
        }
    }

    suspend fun setBagItemQuantity(item: BagLineItem, newQuantity: Int) {
        if (newQuantity <= 0) {
            dao.deleteBagItemById(item.entityId)
        } else {
            dao.updateBagItem(
                BagItemEntity(
                    id = item.entityId,
                    productId = item.product.id,
                    size = item.size,
                    colorName = item.colorName,
                    quantity = newQuantity
                )
            )
        }
    }

    suspend fun removeBagItem(entityId: Long) {
        dao.deleteBagItemById(entityId)
    }

    suspend fun clearBag() {
        dao.clearBag()
    }
}
