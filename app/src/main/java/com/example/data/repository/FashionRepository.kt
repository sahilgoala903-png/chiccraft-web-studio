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
import com.example.data.model.PaymentSettingsConfig
import com.example.data.model.ProductColorOption
import com.example.data.model.SavedCustomerDetails
import com.example.data.model.StoreAppConfig
import com.example.data.model.StoreCategoryConfig
import com.example.data.model.defaultStoreCategories
import com.example.data.model.parsePriceInr
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import java.io.File

class FashionRepository(
    context: Context,
    private val dao: FashionDao
) {
    private val appContext = context.applicationContext
    private val prefs = appContext
        .getSharedPreferences("zenvy_admin_prefs", Context.MODE_PRIVATE)
    private val customerAddressPrefs = appContext
        .getSharedPreferences("zenvy_customer_address_prefs", Context.MODE_PRIVATE)
    private val productsCacheFile = File(appContext.filesDir, "zenvy_cached_products.json")
    private val configCacheFile = File(appContext.filesDir, "zenvy_cached_config.json")

    private val _deletedSampleIds = MutableStateFlow(
        prefs.getStringSet(KEY_DELETED_SAMPLE_IDS, emptySet())?.toSet() ?: emptySet()
    )
    val deletedSampleIds: StateFlow<Set<String>> = _deletedSampleIds.asStateFlow()

    private val _locallySeenOrderIds = MutableStateFlow(
        prefs.getStringSet(KEY_SEEN_ORDER_IDS, emptySet())?.toSet() ?: emptySet()
    )
    val locallySeenOrderIds: StateFlow<Set<String>> = _locallySeenOrderIds.asStateFlow()

    private val _savedCustomerDetails = MutableStateFlow(loadSavedCustomerDetails())
    val savedCustomerDetails: StateFlow<SavedCustomerDetails> = _savedCustomerDetails.asStateFlow()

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
                val normalizedStatus = if (relation.order.status.equals("Order Placed", ignoreCase = true)) {
                    "Pending"
                } else {
                    relation.order.status
                }
                CustomerOrder(
                    orderNumber = relation.order.orderNumber,
                    firestoreDocId = relation.order.firestoreDocId,
                    customerName = relation.order.customerName,
                    phone = relation.order.phone,
                    address = relation.order.address,
                    city = relation.order.city,
                    state = relation.order.state,
                    pinCode = relation.order.pinCode,
                    itemCount = relation.order.itemCount,
                    totalPayableInr = relation.order.totalPayableInr,
                    deliveryLabel = relation.order.deliveryLabel,
                    paymentMethodTitle = relation.order.paymentMethodTitle,
                    paymentMethod = relation.order.paymentMethod,
                    paymentStatus = relation.order.paymentStatus,
                    status = normalizedStatus,
                    orderedAtMillis = relation.order.orderedAtMillis,
                    deliveredAtMillis = relation.order.deliveredAtMillis,
                    requestType = relation.order.requestType,
                    requestReason = relation.order.requestReason,
                    exchangeSize = relation.order.exchangeSize,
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

    fun saveCachedPaymentSettings(config: PaymentSettingsConfig) {
        prefs.edit()
            .putString(KEY_CACHED_UPI_ID, config.upiId)
            .putString(KEY_CACHED_MERCHANT_NAME, config.merchantName)
            .apply()
    }

    fun loadCachedPaymentSettings(): PaymentSettingsConfig = PaymentSettingsConfig(
        upiId = prefs.getString(KEY_CACHED_UPI_ID, "") ?: "",
        merchantName = (prefs.getString(KEY_CACHED_MERCHANT_NAME, "ZENVY") ?: "ZENVY").ifBlank { "ZENVY" }
    )

    fun saveCustomerDetails(details: SavedCustomerDetails) {
        val cleaned = SavedCustomerDetails(
            customerName = details.customerName.trim(),
            phone = details.phone.trim(),
            address = details.address.trim(),
            city = details.city.trim(),
            state = details.state.trim(),
            pinCode = details.pinCode.trim()
        )
        customerAddressPrefs.edit()
            .putString(KEY_LOCAL_CUSTOMER_NAME, cleaned.customerName)
            .putString(KEY_LOCAL_CUSTOMER_PHONE, cleaned.phone)
            .putString(KEY_LOCAL_CUSTOMER_ADDRESS, cleaned.address)
            .putString(KEY_LOCAL_CUSTOMER_CITY, cleaned.city)
            .putString(KEY_LOCAL_CUSTOMER_STATE, cleaned.state)
            .putString(KEY_LOCAL_CUSTOMER_PIN_CODE, cleaned.pinCode)
            .apply()
        _savedCustomerDetails.value = cleaned
    }

    private fun loadSavedCustomerDetails(): SavedCustomerDetails = SavedCustomerDetails(
        customerName = customerAddressPrefs.getString(KEY_LOCAL_CUSTOMER_NAME, "") ?: "",
        phone = customerAddressPrefs.getString(KEY_LOCAL_CUSTOMER_PHONE, "") ?: "",
        address = customerAddressPrefs.getString(KEY_LOCAL_CUSTOMER_ADDRESS, "") ?: "",
        city = customerAddressPrefs.getString(KEY_LOCAL_CUSTOMER_CITY, "") ?: "",
        state = customerAddressPrefs.getString(KEY_LOCAL_CUSTOMER_STATE, "") ?: "",
        pinCode = customerAddressPrefs.getString(KEY_LOCAL_CUSTOMER_PIN_CODE, "") ?: ""
    )

    suspend fun saveCachedProducts(products: List<FirestoreProduct>) = withContext(Dispatchers.IO) {
        try {
            val arr = JSONArray()
            products.forEach { p ->
                val obj = JSONObject().apply {
                    put("id", p.id)
                    put("name", p.name)
                    put("price", p.price)
                    put("oldPrice", p.oldPrice)
                    put("size", p.size)
                    put("sizes", JSONArray(p.sizes))
                    val colorsArr = JSONArray()
                    p.colors.forEach { c ->
                        colorsArr.put(
                            JSONObject().apply {
                                put("name", c.name)
                                put("colorCode", c.colorCode)
                            }
                        )
                    }
                    put("colors", colorsArr)
                    put("category", p.category)
                    put("description", p.description)
                    put("inStock", p.inStock)
                    put("image", p.image)
                    put("image2", p.image2)
                    put("image3", p.image3)
                }
                arr.put(obj)
            }
            productsCacheFile.writeText(arr.toString())
        } catch (_: Exception) {
        }
    }

    suspend fun loadCachedProducts(): List<FirestoreProduct> = withContext(Dispatchers.IO) {
        try {
            if (!productsCacheFile.exists()) return@withContext emptyList()
            val text = productsCacheFile.readText()
            if (text.isBlank()) return@withContext emptyList()
            val arr = JSONArray(text)
            val result = ArrayList<FirestoreProduct>(arr.length())
            for (i in 0 until arr.length()) {
                val obj = arr.optJSONObject(i) ?: continue
                val sizesArr = obj.optJSONArray("sizes")
                val sizes = if (sizesArr != null && sizesArr.length() > 0) {
                    (0 until sizesArr.length()).mapNotNull { idx ->
                        sizesArr.optString(idx).takeIf { it.isNotBlank() }
                    }
                } else {
                    listOf("M", "L", "XL")
                }
                val colorsArr = obj.optJSONArray("colors")
                val colors = if (colorsArr != null && colorsArr.length() > 0) {
                    (0 until colorsArr.length()).mapNotNull { idx ->
                        val cObj = colorsArr.optJSONObject(idx) ?: return@mapNotNull null
                        val cName = cObj.optString("name").trim()
                        if (cName.isBlank()) return@mapNotNull null
                        ProductColorOption(
                            name = cName,
                            colorCode = cObj.optString("colorCode", "#1A1A1A").ifBlank { "#1A1A1A" }
                        )
                    }
                } else {
                    emptyList()
                }
                result.add(
                    FirestoreProduct(
                        id = obj.optString("id"),
                        name = obj.optString("name"),
                        price = obj.optString("price"),
                        oldPrice = obj.optString("oldPrice"),
                        size = obj.optString("size"),
                        sizes = sizes,
                        colors = colors,
                        category = obj.optString("category", "Dresses"),
                        description = obj.optString("description"),
                        inStock = obj.optBoolean("inStock", true),
                        image = obj.optString("image"),
                        image2 = obj.optString("image2"),
                        image3 = obj.optString("image3")
                    )
                )
            }
            result
        } catch (_: Exception) {
            emptyList()
        }
    }

    suspend fun saveCachedStoreConfig(config: StoreAppConfig) = withContext(Dispatchers.IO) {
        try {
            val catArr = JSONArray()
            config.categories.forEach { cat ->
                catArr.put(
                    JSONObject().apply {
                        put("id", cat.id)
                        put("name", cat.name)
                        put("imageBase64", cat.imageBase64)
                    }
                )
            }
            val obj = JSONObject().apply {
                put("appName", config.appName)
                put("brandSubtitle", config.brandSubtitle)
                put("logoImageBase64", config.logoImageBase64)
                put("bannerImageBase64", config.bannerImageBase64)
                put("bannerHeading", config.bannerHeading)
                put("bannerSubtext", config.bannerSubtext)
                put("bannerButtonText", config.bannerButtonText)
                put("welcomeEnabled", config.welcomeEnabled)
                put("welcomeHeading", config.welcomeHeading)
                put("welcomeText", config.welcomeText)
                put("welcomePandaImageBase64", config.welcomePandaImageBase64)
                put("deliveryIsFree", config.deliveryIsFree)
                put("deliveryChargeInr", config.deliveryChargeInr)
                put("deliveryDaysText", config.deliveryDaysText)
                put("announcementEnabled", config.announcementEnabled)
                put("announcementText", config.announcementText)
                put("categories", catArr)
                put("hiddenSampleIds", JSONArray(config.hiddenSampleIds.toList()))
            }
            configCacheFile.writeText(obj.toString())
        } catch (_: Exception) {
        }
    }

    suspend fun loadCachedStoreConfig(): StoreAppConfig? = withContext(Dispatchers.IO) {
        try {
            if (!configCacheFile.exists()) return@withContext null
            val text = configCacheFile.readText()
            if (text.isBlank()) return@withContext null
            val obj = JSONObject(text)
            val defaults = StoreAppConfig()
            val catArr = obj.optJSONArray("categories")
            val cats = if (catArr != null) {
                (0 until catArr.length()).mapNotNull { i ->
                    val c = catArr.optJSONObject(i) ?: return@mapNotNull null
                    val name = c.optString("name").trim()
                    if (name.isBlank()) return@mapNotNull null
                    StoreCategoryConfig(
                        id = c.optString("id").ifBlank { name.lowercase().replace(Regex("[^a-z0-9]+"), "_") },
                        name = name,
                        imageBase64 = c.optString("imageBase64")
                    )
                }
            } else {
                defaultStoreCategories()
            }
            val hiddenArr = obj.optJSONArray("hiddenSampleIds")
            val hidden = if (hiddenArr != null) {
                (0 until hiddenArr.length()).mapNotNull { idx ->
                    hiddenArr.optString(idx).takeIf { it.isNotBlank() }
                }.toSet()
            } else {
                emptySet()
            }

            StoreAppConfig(
                appName = obj.optString("appName").ifBlank { defaults.appName },
                brandSubtitle = obj.optString("brandSubtitle", defaults.brandSubtitle),
                logoImageBase64 = obj.optString("logoImageBase64"),
                bannerImageBase64 = obj.optString("bannerImageBase64"),
                bannerHeading = obj.optString("bannerHeading").ifBlank { defaults.bannerHeading },
                bannerSubtext = obj.optString("bannerSubtext"),
                bannerButtonText = obj.optString("bannerButtonText").ifBlank { defaults.bannerButtonText },
                welcomeEnabled = obj.optBoolean("welcomeEnabled", defaults.welcomeEnabled),
                welcomeHeading = obj.optString("welcomeHeading").ifBlank { defaults.welcomeHeading },
                welcomeText = obj.optString("welcomeText").ifBlank { defaults.welcomeText },
                welcomePandaImageBase64 = obj.optString("welcomePandaImageBase64"),
                deliveryIsFree = obj.optBoolean("deliveryIsFree", defaults.deliveryIsFree),
                deliveryChargeInr = obj.optInt("deliveryChargeInr", defaults.deliveryChargeInr),
                deliveryDaysText = obj.optString("deliveryDaysText").ifBlank { defaults.deliveryDaysText },
                announcementEnabled = obj.optBoolean("announcementEnabled", defaults.announcementEnabled),
                announcementText = obj.optString("announcementText").ifBlank { defaults.announcementText },
                categories = cats,
                hiddenSampleIds = hidden
            )
        } catch (_: Exception) {
            null
        }
    }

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
        colorName: String = "",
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
        firestoreDocId: String,
        customerName: String,
        phone: String,
        address: String,
        city: String,
        state: String,
        pinCode: String,
        itemCount: Int,
        totalPayableInr: Int,
        deliveryLabel: String,
        paymentMethodTitle: String,
        paymentMethod: String,
        paymentStatus: String,
        status: String,
        orderedAtMillis: Long,
        bagItems: List<BagLineItem>
    ) {
        val orderEntity = OrderEntity(
            orderNumber = orderNumber,
            firestoreDocId = firestoreDocId,
            customerName = customerName,
            phone = phone,
            address = address,
            city = city,
            state = state,
            pinCode = pinCode,
            itemCount = itemCount,
            totalPayableInr = totalPayableInr,
            deliveryLabel = deliveryLabel,
            paymentMethodTitle = paymentMethodTitle,
            paymentMethod = paymentMethod,
            paymentStatus = paymentStatus,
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

    suspend fun updateLocalOrderStatusAndRequest(
        orderNumber: String,
        status: String,
        requestType: String,
        requestReason: String,
        exchangeSize: String
    ) {
        dao.updateOrderRequest(
            orderNumber = orderNumber,
            status = status,
            requestType = requestType,
            requestReason = requestReason,
            exchangeSize = exchangeSize
        )
    }

    companion object {
        private const val KEY_DELETED_SAMPLE_IDS = "deleted_sample_ids"
        private const val KEY_SEEN_ORDER_IDS = "seen_admin_order_ids"
        private const val KEY_CACHED_APP_NAME = "cached_brand_app_name"
        private const val KEY_CACHED_LOGO_BASE64 = "cached_brand_logo_base64"
        private const val KEY_CACHED_WELCOME_ENABLED = "cached_welcome_enabled"
        private const val KEY_CACHED_UPI_ID = "cached_upi_id"
        private const val KEY_CACHED_MERCHANT_NAME = "cached_merchant_name"
        private const val KEY_LOCAL_CUSTOMER_NAME = "local_customer_name"
        private const val KEY_LOCAL_CUSTOMER_PHONE = "local_customer_phone"
        private const val KEY_LOCAL_CUSTOMER_ADDRESS = "local_customer_address"
        private const val KEY_LOCAL_CUSTOMER_CITY = "local_customer_city"
        private const val KEY_LOCAL_CUSTOMER_STATE = "local_customer_state"
        private const val KEY_LOCAL_CUSTOMER_PIN_CODE = "local_customer_pin_code"
    }
}
