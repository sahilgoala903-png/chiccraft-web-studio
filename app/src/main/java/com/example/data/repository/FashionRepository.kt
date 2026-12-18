package com.example.data.repository

import android.content.Context
import com.example.data.catalog.FashionCatalog
import com.example.data.local.BagItemEntity
import com.example.data.local.FashionDao
import com.example.data.local.OrderEntity
import com.example.data.local.OrderItemEntity
import com.example.data.local.WishlistEntity
import com.example.data.model.BagLineItem
import com.example.data.model.CustomerOrder
import com.example.data.model.CustomerOrderItem
import com.example.data.model.FashionProduct
import com.example.data.model.FirestoreProduct
import com.example.data.model.LookbookStory
import com.example.data.model.StoreAppConfig
import com.example.data.model.parsePriceInr
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.map

class FashionRepository(
    context: Context,
    private val dao: FashionDao
) {
    private val prefs = context.applicationContext
        .getSharedPreferences("zenvy_admin_prefs", Context.MODE_PRIVATE)

    private val _deletedSampleIds = MutableStateFlow(
        prefs.getStringSet(KEY_DELETED_SAMPLE_IDS, emptySet())?.toSet() ?: emptySet()
    )
    val deletedSampleIds: StateFlow<Set<String>> = _deletedSampleIds.asStateFlow()

    private val _locallySeenOrderIds = MutableStateFlow(
        prefs.getStringSet(KEY_SEEN_ORDER_IDS, emptySet())?.toSet() ?: emptySet()
    )
    val locallySeenOrderIds: StateFlow<Set<String>> = _locallySeenOrderIds.asStateFlow()

    val allProducts: List<FashionProduct> = FashionCatalog.products

    val lookbookStories: List<LookbookStory> = FashionCatalog.lookbookStories

    val wishlistIds: Flow<Set<String>> = dao.observeWishlist()
        .map { list -> list.map { it.productId }.toSet() }

    val bagItems: Flow<List<BagLineItem>> = dao.observeBag()
        .map { entities ->
            entities.mapNotNull { entity ->
                val sample = FashionCatalog.findProduct(entity.productId)
                if (sample != null) {
                    BagLineItem(
                        entityId = entity.id,
                        productId = sample.id,
                        title = sample.title,
                        priceInr = sample.priceInr,
                        imageRes = sample.imageRes,
                        imageBase64 = null,
                        size = entity.size,
                        colorName = entity.colorName,
                        quantity = entity.quantity,
                        sampleProduct = sample
                    )
                } else if (!entity.customTitle.isNullOrBlank()) {
                    BagLineItem(
                        entityId = entity.id,
                        productId = entity.productId,
                        title = entity.customTitle,
                        priceInr = entity.customPriceInr ?: 0,
                        imageRes = null,
                        imageBase64 = entity.customImageBase64,
                        size = entity.size,
                        colorName = entity.colorName,
                        quantity = entity.quantity,
                        sampleProduct = null
                    )
                } else {
                    null
                }
            }
        }

    val orders: Flow<List<CustomerOrder>> = dao.observeOrders()
        .map { list ->
            list.map { relation ->
                CustomerOrder(
                    orderNumber = relation.order.orderNumber,
                    customerName = relation.order.customerName,
                    itemCount = relation.order.itemCount,
                    totalPayableInr = relation.order.totalPayableInr,
                    deliveryLabel = relation.order.deliveryLabel,
                    paymentMethodTitle = relation.order.paymentMethodTitle,
                    status = relation.order.status,
                    orderedAtMillis = relation.order.orderedAtMillis,
                    items = relation.items.map { item ->
                        val resolvedImageRes = FashionCatalog.findProduct(item.productId)?.imageRes ?: item.imageRes
                        CustomerOrderItem(
                            productId = item.productId,
                            title = item.title,
                            priceInr = item.priceInr,
                            imageRes = resolvedImageRes,
                            imageBase64 = item.imageBase64,
                            size = item.size,
                            colorName = item.colorName,
                            quantity = item.quantity
                        )
                    }
                )
            }
        }

    fun deleteSampleProduct(productId: String) {
        val updated = _deletedSampleIds.value + productId
        _deletedSampleIds.value = updated
        prefs.edit().putStringSet(KEY_DELETED_SAMPLE_IDS, updated).apply()
    }

    fun markOrderSeenLocally(orderId: String) {
        if (_locallySeenOrderIds.value.contains(orderId)) return
        val updated = _locallySeenOrderIds.value + orderId
        _locallySeenOrderIds.value = updated
        prefs.edit().putStringSet(KEY_SEEN_ORDER_IDS, updated).apply()
    }

    fun markAllOrdersSeenLocally(orderIds: List<String>) {
        if (orderIds.isEmpty()) return
        val updated = _locallySeenOrderIds.value + orderIds
        _locallySeenOrderIds.value = updated
        prefs.edit().putStringSet(KEY_SEEN_ORDER_IDS, updated).apply()
    }

    fun cacheBrandAndWelcome(config: StoreAppConfig) {
        prefs.edit()
            .putString(KEY_CACHED_APP_NAME, config.appName)
            .putString(KEY_CACHED_LOGO_BASE64, config.logoImageBase64)
            .putBoolean(KEY_CACHED_WELCOME_ENABLED, config.welcomeEnabled)
            .apply()
    }

    fun readCachedAppName(): String =
        prefs.getString(KEY_CACHED_APP_NAME, "ZENVY") ?: "ZENVY"

    fun readCachedLogoBase64(): String =
        prefs.getString(KEY_CACHED_LOGO_BASE64, "") ?: ""

    fun readCachedWelcomeEnabled(): Boolean =
        prefs.getBoolean(KEY_CACHED_WELCOME_ENABLED, true)

    suspend fun toggleWishlist(productId: String, currentlySaved: Boolean) {
        if (currentlySaved) {
            dao.deleteWishlistById(productId)
        } else {
            dao.insertWishlist(WishlistEntity(productId = productId))
        }
    }

    suspend fun addToBag(productId: String, size: String, colorName: String, quantity: Int = 1) {
        val qty = quantity.coerceAtLeast(1)
        val existing = dao.findBagItem(productId, size, colorName)
        if (existing != null) {
            dao.updateBagItem(existing.copy(quantity = existing.quantity + qty))
        } else {
            dao.insertBagItem(
                BagItemEntity(
                    productId = productId,
                    size = size,
                    colorName = colorName,
                    quantity = qty
                )
            )
        }
    }

    suspend fun addFirestoreProductToBag(
        product: FirestoreProduct,
        size: String = product.size.ifBlank { "M" },
        colorName: String = "Boutique Edition",
        quantity: Int = 1
    ) {
        val qty = quantity.coerceAtLeast(1)
        val cartProductId = "firestore_${product.id}"
        val resolvedSize = size.ifBlank { "M" }
        val parsedPrice = parsePriceInr(product.price)
        val existing = dao.findBagItem(cartProductId, resolvedSize, colorName)
        if (existing != null) {
            dao.updateBagItem(
                existing.copy(
                    quantity = existing.quantity + qty,
                    customTitle = product.name,
                    customPriceInr = parsedPrice,
                    customImageBase64 = product.image
                )
            )
        } else {
            dao.insertBagItem(
                BagItemEntity(
                    productId = cartProductId,
                    size = resolvedSize,
                    colorName = colorName,
                    quantity = qty,
                    customTitle = product.name,
                    customPriceInr = parsedPrice,
                    customImageBase64 = product.image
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
                    productId = item.productId,
                    size = item.size,
                    colorName = item.colorName,
                    quantity = newQuantity,
                    customTitle = if (item.sampleProduct == null) item.title else null,
                    customPriceInr = if (item.sampleProduct == null) item.priceInr else null,
                    customImageBase64 = if (item.sampleProduct == null) item.imageBase64 else null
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

    suspend fun saveOrder(
        orderNumber: String,
        customerName: String,
        itemCount: Int,
        totalPayableInr: Int,
        deliveryLabel: String,
        paymentMethodTitle: String,
        status: String,
        orderedAtMillis: Long,
        bagItems: List<BagLineItem>
    ) {
        val orderEntity = OrderEntity(
            orderNumber = orderNumber,
            customerName = customerName,
            itemCount = itemCount,
            totalPayableInr = totalPayableInr,
            deliveryLabel = deliveryLabel,
            paymentMethodTitle = paymentMethodTitle,
            status = status,
            orderedAtMillis = orderedAtMillis
        )
        val itemEntities = bagItems.map { item ->
            OrderItemEntity(
                orderNumber = orderNumber,
                productId = item.productId,
                title = item.title,
                priceInr = item.priceInr,
                imageRes = item.imageRes,
                imageBase64 = item.imageBase64,
                size = item.size,
                colorName = item.colorName,
                quantity = item.quantity
            )
        }
        dao.insertOrderWithItems(orderEntity, itemEntities)
    }

    companion object {
        private const val KEY_DELETED_SAMPLE_IDS = "deleted_sample_ids"
        private const val KEY_SEEN_ORDER_IDS = "seen_admin_order_ids"
        private const val KEY_CACHED_APP_NAME = "cached_brand_app_name"
        private const val KEY_CACHED_LOGO_BASE64 = "cached_brand_logo_base64"
        private const val KEY_CACHED_WELCOME_ENABLED = "cached_welcome_enabled"
    }
}
