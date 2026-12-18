package com.example.ui.viewmodel

import android.app.Application
import android.net.Uri
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.local.FashionDatabase
import com.example.data.model.BagLineItem
import com.example.data.model.CustomerOrder
import com.example.data.model.FashionCategory
import com.example.data.model.FashionProduct
import com.example.data.model.FirestoreOrder
import com.example.data.model.FirestoreOrderItem
import com.example.data.model.FirestoreProduct
import com.example.data.model.LookbookStory
import com.example.data.model.SortOption
import com.example.data.model.StoreAppConfig
import com.example.data.model.StoreCategoryConfig
import com.example.data.model.parsePriceInr
import com.example.data.remote.ZenvyFirebaseProductsSource
import com.example.data.repository.FashionRepository
import com.example.util.ImageCompressionUtil
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.flow.onStart
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.UUID

enum class DeliveryTier(val title: String, val eta: String, val feeInr: Int) {
    COMPLIMENTARY("Standard Delivery", "3–5 business days", 0),
    EXPRESS("Express Priority Courier", "1–2 business days", 999)
}

enum class PaymentMethod(val title: String, val subtitle: String) {
    CASH_ON_DELIVERY("Cash on Delivery", "Pay cash or UPI on doorstep arrival"),
    ONLINE_UPI_CARD("UPI / Card Online", "Instant payment via UPI, Visa, or RuPay")
}

data class OrderConfirmation(
    val orderNumber: String,
    val customerName: String,
    val itemCount: Int,
    val totalPayableInr: Int,
    val deliveryLabel: String,
    val paymentMethod: PaymentMethod
)

data class StorefrontUiState(
    val storeConfig: StoreAppConfig = StoreAppConfig(),
    val products: List<FashionProduct> = emptyList(),
    val filteredProducts: List<FashionProduct> = emptyList(),
    val featuredProducts: List<FashionProduct> = emptyList(),
    val firestoreProducts: List<FirestoreProduct> = emptyList(),
    val filteredFirestoreProducts: List<FirestoreProduct> = emptyList(),
    val lookbookStories: List<LookbookStory> = emptyList(),
    val wishlistIds: Set<String> = emptySet(),
    val savedProducts: List<FashionProduct> = emptyList(),
    val bagItems: List<BagLineItem> = emptyList(),
    val orders: List<CustomerOrder> = emptyList(),
    val bagItemCount: Int = 0,
    val subtotalInr: Int = 0,
    val promoCodeInput: String = "",
    val promoApplied: Boolean = false,
    val discountInr: Int = 0,
    val deliveryTier: DeliveryTier = DeliveryTier.COMPLIMENTARY,
    val paymentMethod: PaymentMethod = PaymentMethod.CASH_ON_DELIVERY,
    val shippingFeeInr: Int = 0,
    val standardShippingFeeInr: Int = 0,
    val standardDeliveryEta: String = "3–5 business days",
    val totalInr: Int = 0,
    val freeShippingThresholdInr: Int = 0,
    val selectedCategory: FashionCategory = FashionCategory.ALL,
    val selectedCategoryName: String = "All",
    val searchQuery: String = "",
    val sortOption: SortOption = SortOption.FEATURED,
    val lastOrderConfirmation: OrderConfirmation? = null,
    val isAdminLoggedIn: Boolean = false,
    val showAdminPanel: Boolean = false,
    val isSubmittingAdminProduct: Boolean = false,
    val adminOrders: List<FirestoreOrder> = emptyList(),
    val unseenAdminOrdersCount: Int = 0
)

@OptIn(ExperimentalCoroutinesApi::class)
class StorefrontViewModel(application: Application) : AndroidViewModel(application) {

    private val repository: FashionRepository = FashionRepository(
        context = application,
        dao = FashionDatabase.getInstance(application).fashionDao()
    )

    private val firebaseSource = ZenvyFirebaseProductsSource(application)

    private val selectedCategoryName = MutableStateFlow("All")
    private val searchQuery = MutableStateFlow("")
    private val sortOption = MutableStateFlow(SortOption.FEATURED)
    private val promoCodeInput = MutableStateFlow("")
    private val promoApplied = MutableStateFlow(false)
    private val deliveryTier = MutableStateFlow(DeliveryTier.COMPLIMENTARY)
    private val paymentMethod = MutableStateFlow(PaymentMethod.CASH_ON_DELIVERY)
    private val lastOrder = MutableStateFlow<OrderConfirmation?>(null)
    private val isAdminLoggedIn = MutableStateFlow(false)
    private val showAdminPanel = MutableStateFlow(false)
    private val isSubmittingAdminProduct = MutableStateFlow(false)

    private data class FilterState(
        val categoryName: String,
        val query: String,
        val sort: SortOption
    )

    private data class CheckoutPrefs(
        val promoInput: String,
        val promoApplied: Boolean,
        val deliveryTier: DeliveryTier,
        val paymentMethod: PaymentMethod,
        val lastOrder: OrderConfirmation?
    )

    private data class AdminState(
        val loggedIn: Boolean,
        val panelVisible: Boolean,
        val submitting: Boolean
    )

    private data class RemoteSnapshot(
        val storeConfig: StoreAppConfig,
        val remoteProducts: List<FirestoreProduct>,
        val adminOrders: List<FirestoreOrder>
    )

    private val filterFlow = combine(selectedCategoryName, searchQuery, sortOption) { catName, q, sort ->
        FilterState(catName, q, sort)
    }

    private val checkoutFlow = combine(
        promoCodeInput,
        promoApplied,
        deliveryTier,
        paymentMethod,
        lastOrder
    ) { input, applied, tier, payment, order ->
        CheckoutPrefs(input, applied, tier, payment, order)
    }

    private val adminFlow = combine(
        isAdminLoggedIn,
        showAdminPanel,
        isSubmittingAdminProduct
    ) { loggedIn, panelVisible, submitting ->
        AdminState(loggedIn, panelVisible, submitting)
    }

    private val cachedProductsFlow = MutableStateFlow<List<FirestoreProduct>>(emptyList())
    private val cachedConfigFlow = MutableStateFlow<StoreAppConfig?>(null)
    private val hasLiveProductsEmission = MutableStateFlow(false)
    private val hasLiveConfigEmission = MutableStateFlow(false)

    init {
        viewModelScope.launch(Dispatchers.IO) {
            val savedConfig = repository.loadCachedStoreConfig()
            if (savedConfig != null) {
                cachedConfigFlow.value = savedConfig
                if (savedConfig.logoImageBase64.isNotBlank()) {
                    ImageCompressionUtil.getOrDecodeBase64Bitmap(savedConfig.logoImageBase64, 220)
                }
                if (savedConfig.bannerImageBase64.isNotBlank()) {
                    ImageCompressionUtil.getOrDecodeBase64Bitmap(savedConfig.bannerImageBase64, 600)
                }
                if (savedConfig.welcomePandaImageBase64.isNotBlank()) {
                    ImageCompressionUtil.getOrDecodeBase64Bitmap(savedConfig.welcomePandaImageBase64, 240)
                }
                savedConfig.categories.forEach { cat ->
                    if (cat.imageBase64.isNotBlank()) {
                        ImageCompressionUtil.getOrDecodeBase64Bitmap(cat.imageBase64, 120)
                    }
                }
            } else {
                ImageCompressionUtil.getOrDecodeDrawableBitmap(getApplication(), com.example.R.drawable.banner, 600)
                ImageCompressionUtil.getOrDecodeDrawableBitmap(getApplication(), com.example.R.drawable.img_zenvy_panda_logo_1797581451031, 220)
            }

            val savedProducts = repository.loadCachedProducts()
            if (savedProducts.isNotEmpty()) {
                cachedProductsFlow.value = savedProducts
                savedProducts.take(6).forEach { prod ->
                    if (prod.image.isNotBlank()) {
                        ImageCompressionUtil.getOrDecodeBase64Bitmap(prod.image, 420)
                    }
                }
            }

            repository.allProducts.take(4).forEach { sample ->
                ImageCompressionUtil.getOrDecodeDrawableBitmap(getApplication(), sample.imageRes, 420)
            }
        }
    }

    private val liveStoreConfig = firebaseSource.observeStoreConfig()
        .onEach { config ->
            hasLiveConfigEmission.value = true
            cachedConfigFlow.value = config
            viewModelScope.launch {
                repository.cacheBrandAndWelcome(config)
                repository.saveCachedStoreConfig(config)
            }
        }
        .catch { emit(cachedConfigFlow.value ?: StoreAppConfig()) }
        .onStart { emit(cachedConfigFlow.value ?: StoreAppConfig()) }

    private val liveFirestoreProducts = firebaseSource.observeProducts()
        .onEach { items ->
            hasLiveProductsEmission.value = true
            cachedProductsFlow.value = items
            viewModelScope.launch {
                repository.saveCachedProducts(items)
            }
        }
        .catch { emit(cachedProductsFlow.value) }
        .onStart { emit(cachedProductsFlow.value) }

    private val liveAdminOrders = combine(
        isAdminLoggedIn.flatMapLatest { loggedIn ->
            if (loggedIn) {
                firebaseSource.observeOrders().catch { emit(emptyList()) }
            } else {
                flowOf(emptyList())
            }
        },
        repository.locallySeenOrderIds
    ) { orders, locallySeenIds ->
        orders.map { order ->
            if (order.seenByAdmin || locallySeenIds.contains(order.id)) {
                order.copy(seenByAdmin = true)
            } else {
                order
            }
        }
    }

    private val remoteFlow = combine(
        liveStoreConfig,
        cachedConfigFlow,
        liveFirestoreProducts,
        cachedProductsFlow,
        liveAdminOrders
    ) { liveCfg, cachedCfg, liveProds, cachedProds, ordersList ->
        val effectiveConfig = if (!hasLiveConfigEmission.value && cachedCfg != null) cachedCfg else liveCfg
        val effectiveProds = if (!hasLiveProductsEmission.value) cachedProds else liveProds
        RemoteSnapshot(effectiveConfig, effectiveProds, ordersList)
    }

    private val coreStateFlow = combine(
        repository.wishlistIds,
        repository.bagItems,
        repository.orders,
        filterFlow,
        checkoutFlow
    ) { wishlist, bag, orders, filter, checkout ->
        StorefrontCoreSnapshot(wishlist, bag, orders, filter, checkout)
    }

    private data class StorefrontCoreSnapshot(
        val wishlist: Set<String>,
        val bag: List<BagLineItem>,
        val orders: List<CustomerOrder>,
        val filter: FilterState,
        val checkout: CheckoutPrefs
    )

    val uiState: StateFlow<StorefrontUiState> = combine(
        coreStateFlow,
        remoteFlow,
        adminFlow,
        repository.deletedSampleIds
    ) { core, remote, admin, localDeletedSamples ->
        val config = remote.storeConfig
        val allHiddenSamples = localDeletedSamples + config.hiddenSampleIds
        val activeSamples = repository.allProducts.filterNot { allHiddenSamples.contains(it.id) }

        val queryTrimmed = core.filter.query.trim().lowercase()
        val catFilterName = core.filter.categoryName.trim()
        val isAllCategories = catFilterName.equals("All", ignoreCase = true)

        val filteredSamples = activeSamples
            .filter { product ->
                val matchesCat = isAllCategories || product.category.label.equals(catFilterName, ignoreCase = true)
                val matchesQuery = queryTrimmed.isEmpty() ||
                    product.title.lowercase().contains(queryTrimmed) ||
                    product.subtitle.lowercase().contains(queryTrimmed) ||
                    product.category.label.lowercase().contains(queryTrimmed) ||
                    product.fabricComposition.lowercase().contains(queryTrimmed)
                matchesCat && matchesQuery
            }
            .let { list ->
                when (core.filter.sort) {
                    SortOption.FEATURED -> list.sortedByDescending { it.isFeatured }
                    SortOption.PRICE_LOW_HIGH -> list.sortedBy { it.priceInr }
                    SortOption.PRICE_HIGH_LOW -> list.sortedByDescending { it.priceInr }
                }
            }

        val filteredRemote = remote.remoteProducts
            .filter { item ->
                val matchesCat = isAllCategories ||
                    item.category.equals(catFilterName, ignoreCase = true) ||
                    (item.category.equals("New Arrivals", ignoreCase = true) && isAllCategories)
                val matchesQuery = queryTrimmed.isEmpty() ||
                    item.name.lowercase().contains(queryTrimmed) ||
                    item.category.lowercase().contains(queryTrimmed) ||
                    item.description.lowercase().contains(queryTrimmed)
                matchesCat && matchesQuery
            }
            .let { list ->
                when (core.filter.sort) {
                    SortOption.FEATURED -> list
                    SortOption.PRICE_LOW_HIGH -> list.sortedBy { parsePriceInr(it.price) }
                    SortOption.PRICE_HIGH_LOW -> list.sortedByDescending { parsePriceInr(it.price) }
                }
            }

        val standardDeliveryCharge = if (config.deliveryIsFree) 0 else config.deliveryChargeInr.coerceAtLeast(0)
        val subtotal = core.bag.sumOf { it.lineTotalInr }
        val discount = if (core.checkout.promoApplied) (subtotal * 0.15).toInt() else 0
        val effectiveShipping = when {
            core.bag.isEmpty() -> 0
            core.checkout.deliveryTier == DeliveryTier.EXPRESS -> DeliveryTier.EXPRESS.feeInr
            else -> standardDeliveryCharge
        }
        val total = (subtotal - discount + effectiveShipping).coerceAtLeast(0)

        val matchedEnumCat = FashionCategory.entries.find {
            it.label.equals(catFilterName, ignoreCase = true)
        } ?: FashionCategory.ALL

        StorefrontUiState(
            storeConfig = config,
            products = activeSamples,
            filteredProducts = filteredSamples,
            featuredProducts = activeSamples.filter { it.isFeatured },
            firestoreProducts = remote.remoteProducts,
            filteredFirestoreProducts = filteredRemote,
            lookbookStories = repository.lookbookStories,
            wishlistIds = core.wishlist,
            savedProducts = activeSamples.filter { core.wishlist.contains(it.id) },
            bagItems = core.bag,
            orders = core.orders,
            bagItemCount = core.bag.sumOf { it.quantity },
            subtotalInr = subtotal,
            promoCodeInput = core.checkout.promoInput,
            promoApplied = core.checkout.promoApplied,
            discountInr = discount,
            deliveryTier = core.checkout.deliveryTier,
            paymentMethod = core.checkout.paymentMethod,
            shippingFeeInr = effectiveShipping,
            standardShippingFeeInr = standardDeliveryCharge,
            standardDeliveryEta = config.deliveryDaysText,
            totalInr = total,
            selectedCategory = matchedEnumCat,
            selectedCategoryName = catFilterName.ifBlank { "All" },
            searchQuery = core.filter.query,
            sortOption = core.filter.sort,
            lastOrderConfirmation = core.checkout.lastOrder,
            isAdminLoggedIn = admin.loggedIn,
            showAdminPanel = admin.panelVisible,
            isSubmittingAdminProduct = admin.submitting,
            adminOrders = if (admin.loggedIn) remote.adminOrders else emptyList(),
            unseenAdminOrdersCount = if (admin.loggedIn) remote.adminOrders.count { !it.seenByAdmin } else 0
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = StorefrontUiState(
            products = repository.allProducts.filterNot { repository.deletedSampleIds.value.contains(it.id) },
            filteredProducts = repository.allProducts.filterNot { repository.deletedSampleIds.value.contains(it.id) },
            featuredProducts = repository.allProducts.filterNot { repository.deletedSampleIds.value.contains(it.id) }.filter { it.isFeatured },
            lookbookStories = repository.lookbookStories
        )
    )

    fun verifyAdminPin(pin: String): Boolean {
        val valid = pin.trim() == "7951"
        if (valid) {
            isAdminLoggedIn.value = true
            showAdminPanel.value = true
        }
        return valid
    }

    fun closeAdminPanel() {
        showAdminPanel.value = false
    }

    fun logoutAdmin() {
        isAdminLoggedIn.value = false
        showAdminPanel.value = false
    }

    fun saveProductFromAdmin(
        editingFirestoreId: String?,
        promotingSampleProduct: FashionProduct?,
        existingImageBase64: String,
        photoUri: Uri?,
        name: String,
        price: String,
        oldPrice: String,
        description: String,
        category: String,
        sizes: List<String>,
        inStock: Boolean,
        onSuccess: (String) -> Unit,
        onError: (String) -> Unit
    ) {
        if (name.isBlank() || price.isBlank()) {
            onError("Please enter product name and price.")
            return
        }
        viewModelScope.launch {
            isSubmittingAdminProduct.value = true
            val resolvedImage = when {
                photoUri != null -> ImageCompressionUtil.compressUriToJpegDataUrl(
                    context = getApplication(),
                    uri = photoUri,
                    maxWidthPx = 480,
                    qualityPercent = 65,
                    targetMaxBytes = 58_000
                ).getOrElse {
                    isSubmittingAdminProduct.value = false
                    onError("Unable to process selected photo.")
                    return@launch
                }
                existingImageBase64.isNotBlank() -> existingImageBase64
                promotingSampleProduct != null -> ImageCompressionUtil.compressDrawableToJpegDataUrl(
                    context = getApplication(),
                    drawableResId = promotingSampleProduct.imageRes,
                    maxWidthPx = 480,
                    qualityPercent = 65
                ).orEmpty()
                else -> ""
            }
            if (resolvedImage.isBlank()) {
                isSubmittingAdminProduct.value = false
                onError("Please choose a product image.")
                return@launch
            }

            val result = if (editingFirestoreId != null) {
                firebaseSource.updateProduct(
                    documentId = editingFirestoreId,
                    name = name,
                    price = price,
                    oldPrice = oldPrice,
                    description = description,
                    category = category,
                    sizes = sizes,
                    inStock = inStock,
                    imageDataUrl = resolvedImage
                )
            } else {
                firebaseSource.addProduct(
                    name = name,
                    price = price,
                    oldPrice = oldPrice,
                    description = description,
                    category = category,
                    sizes = sizes,
                    inStock = inStock,
                    imageDataUrl = resolvedImage
                )
            }

            val hiddenSyncError = if (result.isSuccess && promotingSampleProduct != null) {
                val updatedHidden = (uiState.value.storeConfig.hiddenSampleIds + promotingSampleProduct.id).toList()
                val hideResult = firebaseSource.saveStoreConfigFields(mapOf("hiddenSampleIds" to updatedHidden))
                if (hideResult.isSuccess) {
                    repository.deleteSampleProduct(promotingSampleProduct.id)
                    null
                } else {
                    hideResult.exceptionOrNull()?.localizedMessage ?: "Failed to update catalog visibility in Firebase."
                }
            } else {
                null
            }

            isSubmittingAdminProduct.value = false
            when {
                result.isFailure -> {
                    onError(result.exceptionOrNull()?.localizedMessage ?: "Failed to save product in Firebase.")
                }
                hiddenSyncError != null -> {
                    onError(hiddenSyncError)
                }
                else -> {
                    onSuccess("Saved in Firebase")
                }
            }
        }
    }

    fun deleteFirestoreProduct(
        documentId: String,
        onSuccess: (String) -> Unit,
        onError: (String) -> Unit
    ) {
        viewModelScope.launch {
            isSubmittingAdminProduct.value = true
            val result = firebaseSource.deleteProduct(documentId)
            isSubmittingAdminProduct.value = false
            result.onSuccess {
                onSuccess("Saved in Firebase")
            }.onFailure { err ->
                onError(err.localizedMessage ?: "Failed to delete product in Firebase.")
            }
        }
    }

    fun deleteSampleProduct(
        productId: String,
        onSuccess: (String) -> Unit,
        onError: (String) -> Unit
    ) {
        viewModelScope.launch {
            isSubmittingAdminProduct.value = true
            val updatedHidden = (uiState.value.storeConfig.hiddenSampleIds + productId).toList()
            val result = firebaseSource.saveStoreConfigFields(mapOf("hiddenSampleIds" to updatedHidden))
            isSubmittingAdminProduct.value = false
            result.onSuccess {
                repository.deleteSampleProduct(productId)
                onSuccess("Saved in Firebase")
            }.onFailure { err ->
                onError(err.localizedMessage ?: "Failed to delete product in Firebase.")
            }
        }
    }

    fun saveBannerConfig(
        photoUri: Uri?,
        existingBannerBase64: String,
        heading: String,
        subtext: String,
        buttonText: String,
        onSuccess: (String) -> Unit,
        onError: (String) -> Unit
    ) {
        if (heading.isBlank() || buttonText.isBlank()) {
            onError("Please enter banner heading and button text.")
            return
        }
        viewModelScope.launch {
            isSubmittingAdminProduct.value = true
            val resolvedImage = if (photoUri != null) {
                ImageCompressionUtil.compressUriToJpegDataUrl(
                    context = getApplication(),
                    uri = photoUri,
                    maxWidthPx = 640,
                    qualityPercent = 68,
                    targetMaxBytes = 82_000
                ).getOrElse {
                    isSubmittingAdminProduct.value = false
                    onError("Unable to process selected banner photo.")
                    return@launch
                }
            } else {
                existingBannerBase64
            }

            val result = firebaseSource.saveStoreConfigFields(
                mapOf(
                    "bannerImageBase64" to resolvedImage,
                    "bannerHeading" to heading.trim(),
                    "bannerSubtext" to subtext.trim(),
                    "bannerButtonText" to buttonText.trim()
                )
            )
            isSubmittingAdminProduct.value = false
            result.onSuccess { onSuccess("Saved in Firebase") }
                .onFailure { onError(it.localizedMessage ?: "Failed to save banner settings.") }
        }
    }

    fun saveLogoAndNameConfig(
        photoUri: Uri?,
        existingLogoBase64: String,
        appName: String,
        onSuccess: (String) -> Unit,
        onError: (String) -> Unit
    ) {
        if (appName.isBlank()) {
            onError("Please enter an app name.")
            return
        }
        viewModelScope.launch {
            isSubmittingAdminProduct.value = true
            val resolvedLogo = if (photoUri != null) {
                ImageCompressionUtil.compressUriToJpegDataUrl(
                    context = getApplication(),
                    uri = photoUri,
                    maxWidthPx = 280,
                    qualityPercent = 70,
                    targetMaxBytes = 32_000
                ).getOrElse {
                    isSubmittingAdminProduct.value = false
                    onError("Unable to process selected logo image.")
                    return@launch
                }
            } else {
                existingLogoBase64
            }

            val result = firebaseSource.saveStoreConfigFields(
                mapOf(
                    "appName" to appName.trim(),
                    "logoImageBase64" to resolvedLogo
                )
            )
            isSubmittingAdminProduct.value = false
            result.onSuccess { onSuccess("Saved in Firebase") }
                .onFailure { onError(it.localizedMessage ?: "Failed to save logo and app name.") }
        }
    }

    fun saveWelcomePopupConfig(
        photoUri: Uri?,
        existingPandaBase64: String,
        enabled: Boolean,
        heading: String,
        text: String,
        onSuccess: (String) -> Unit,
        onError: (String) -> Unit
    ) {
        if (heading.isBlank() || text.isBlank()) {
            onError("Please enter welcome popup heading and text.")
            return
        }
        viewModelScope.launch {
            isSubmittingAdminProduct.value = true
            val resolvedPanda = if (photoUri != null) {
                ImageCompressionUtil.compressUriToJpegDataUrl(
                    context = getApplication(),
                    uri = photoUri,
                    maxWidthPx = 280,
                    qualityPercent = 70,
                    targetMaxBytes = 32_000
                ).getOrElse {
                    isSubmittingAdminProduct.value = false
                    onError("Unable to process selected panda image.")
                    return@launch
                }
            } else {
                existingPandaBase64
            }

            val result = firebaseSource.saveStoreConfigFields(
                mapOf(
                    "welcomeEnabled" to enabled,
                    "welcomeHeading" to heading.trim(),
                    "welcomeText" to text.trim(),
                    "welcomePandaImageBase64" to resolvedPanda
                )
            )
            isSubmittingAdminProduct.value = false
            result.onSuccess { onSuccess("Saved in Firebase") }
                .onFailure { onError(it.localizedMessage ?: "Failed to save welcome popup settings.") }
        }
    }

    fun saveCategoryFromAdmin(
        editingCategoryId: String?,
        name: String,
        photoUri: Uri?,
        existingImageBase64: String,
        onSuccess: (String) -> Unit,
        onError: (String) -> Unit
    ) {
        if (name.isBlank()) {
            onError("Please enter category name.")
            return
        }
        viewModelScope.launch {
            isSubmittingAdminProduct.value = true
            val resolvedImage = if (photoUri != null) {
                ImageCompressionUtil.compressUriToJpegDataUrl(
                    context = getApplication(),
                    uri = photoUri,
                    maxWidthPx = 180,
                    qualityPercent = 65,
                    targetMaxBytes = 18_000
                ).getOrElse {
                    isSubmittingAdminProduct.value = false
                    onError("Unable to process category image.")
                    return@launch
                }
            } else {
                existingImageBase64
            }

            val currentList = uiState.value.storeConfig.categories.toMutableList()
            if (editingCategoryId != null) {
                val idx = currentList.indexOfFirst { it.id == editingCategoryId }
                val updatedItem = StoreCategoryConfig(
                    id = editingCategoryId,
                    name = name.trim(),
                    imageBase64 = resolvedImage
                )
                if (idx >= 0) currentList[idx] = updatedItem else currentList.add(updatedItem)
            } else {
                val newId = "cat_${UUID.randomUUID().toString().take(8)}"
                currentList.add(
                    StoreCategoryConfig(
                        id = newId,
                        name = name.trim(),
                        imageBase64 = resolvedImage
                    )
                )
            }

            val serialized = currentList.map { cat ->
                hashMapOf<String, Any>(
                    "id" to cat.id,
                    "name" to cat.name,
                    "imageBase64" to cat.imageBase64
                )
            }
            val result = firebaseSource.saveStoreConfigFields(mapOf("categories" to serialized))
            isSubmittingAdminProduct.value = false
            result.onSuccess { onSuccess("Saved in Firebase") }
                .onFailure { onError(it.localizedMessage ?: "Failed to save category.") }
        }
    }

    fun deleteCategoryFromAdmin(
        categoryId: String,
        onSuccess: (String) -> Unit,
        onError: (String) -> Unit
    ) {
        viewModelScope.launch {
            isSubmittingAdminProduct.value = true
            val updatedList = uiState.value.storeConfig.categories
                .filterNot { it.id == categoryId }
                .map { cat ->
                    hashMapOf<String, Any>(
                        "id" to cat.id,
                        "name" to cat.name,
                        "imageBase64" to cat.imageBase64
                    )
                }
            val result = firebaseSource.saveStoreConfigFields(mapOf("categories" to updatedList))
            isSubmittingAdminProduct.value = false
            result.onSuccess { onSuccess("Saved in Firebase") }
                .onFailure { onError(it.localizedMessage ?: "Failed to delete category.") }
        }
    }

    fun saveDeliveryConfig(
        isFree: Boolean,
        chargeText: String,
        daysText: String,
        onSuccess: (String) -> Unit,
        onError: (String) -> Unit
    ) {
        if (daysText.isBlank()) {
            onError("Please enter delivery days text.")
            return
        }
        val parsedCharge = if (isFree) 0 else (chargeText.trim().toIntOrNull() ?: 0).coerceAtLeast(0)
        viewModelScope.launch {
            isSubmittingAdminProduct.value = true
            val result = firebaseSource.saveStoreConfigFields(
                mapOf(
                    "deliveryIsFree" to isFree,
                    "deliveryChargeInr" to parsedCharge,
                    "deliveryDaysText" to daysText.trim()
                )
            )
            isSubmittingAdminProduct.value = false
            result.onSuccess { onSuccess("Saved in Firebase") }
                .onFailure { onError(it.localizedMessage ?: "Failed to save delivery settings.") }
        }
    }

    fun saveAnnouncementConfig(
        enabled: Boolean,
        text: String,
        onSuccess: (String) -> Unit,
        onError: (String) -> Unit
    ) {
        if (enabled && text.isBlank()) {
            onError("Please enter announcement text.")
            return
        }
        viewModelScope.launch {
            isSubmittingAdminProduct.value = true
            val result = firebaseSource.saveStoreConfigFields(
                mapOf(
                    "announcementEnabled" to enabled,
                    "announcementText" to text.trim()
                )
            )
            isSubmittingAdminProduct.value = false
            result.onSuccess { onSuccess("Saved in Firebase") }
                .onFailure { onError(it.localizedMessage ?: "Failed to save announcement bar.") }
        }
    }

    fun selectCategory(category: FashionCategory) {
        selectedCategoryName.value = category.label
    }

    fun selectCategoryName(categoryName: String) {
        selectedCategoryName.value = categoryName.ifBlank { "All" }
    }

    fun updateSearchQuery(query: String) {
        searchQuery.value = query
    }

    fun selectSortOption(option: SortOption) {
        sortOption.value = option
    }

    fun toggleWishlist(productId: String) {
        val currentlySaved = uiState.value.wishlistIds.contains(productId)
        viewModelScope.launch {
            repository.toggleWishlist(productId, currentlySaved)
        }
    }

    fun addToBag(productId: String, size: String, colorName: String, quantity: Int = 1) {
        viewModelScope.launch {
            repository.addToBag(productId, size, colorName, quantity)
        }
    }

    fun addFirestoreProductToBag(
        product: FirestoreProduct,
        size: String = product.sizes.firstOrNull() ?: "M",
        colorName: String = "Boutique Edition",
        quantity: Int = 1
    ) {
        if (!product.inStock) return
        viewModelScope.launch {
            repository.addFirestoreProductToBag(product, size, colorName, quantity)
        }
    }

    fun addDetailToBag(
        detail: com.example.data.model.ProductDetailModel,
        size: String,
        colorName: String,
        quantity: Int
    ) {
        if (!detail.inStock) return
        val sample = detail.sampleProduct
        val remote = detail.firestoreProduct
        if (sample != null) {
            addToBag(sample.id, size, colorName, quantity)
        } else if (remote != null) {
            addFirestoreProductToBag(remote, size, colorName, quantity)
        }
    }

    fun incrementBagItem(item: BagLineItem) {
        viewModelScope.launch {
            repository.setBagItemQuantity(item, item.quantity + 1)
        }
    }

    fun decrementBagItem(item: BagLineItem) {
        viewModelScope.launch {
            repository.setBagItemQuantity(item, item.quantity - 1)
        }
    }

    fun removeBagItem(entityId: Long) {
        viewModelScope.launch {
            repository.removeBagItem(entityId)
        }
    }

    fun updatePromoCodeInput(code: String) {
        promoCodeInput.value = code
    }

    fun applyPromoCode(): Boolean {
        val normalized = promoCodeInput.value.trim().uppercase()
        return if (normalized == "ZENVY15" || normalized == "ELISE15" || normalized == "ATELIER15") {
            promoApplied.value = true
            true
        } else {
            false
        }
    }

    fun clearPromoCode() {
        promoApplied.value = false
        promoCodeInput.value = ""
    }

    fun selectDeliveryTier(tier: DeliveryTier) {
        deliveryTier.value = tier
    }

    fun selectPaymentMethod(method: PaymentMethod) {
        paymentMethod.value = method
    }

    fun markAdminOrderSeen(orderId: String) {
        repository.markOrderSeenLocally(orderId)
        viewModelScope.launch {
            firebaseSource.markOrderSeen(orderId)
        }
    }

    fun markAllAdminOrdersSeen() {
        val unseenIds = uiState.value.adminOrders
            .filter { !it.seenByAdmin }
            .map { it.id }
        if (unseenIds.isEmpty()) return
        repository.markAllOrdersSeenLocally(unseenIds)
        viewModelScope.launch {
            firebaseSource.markAllOrdersSeen(unseenIds)
        }
    }

    fun placeOrder(customerName: String, phone: String, address: String) {
        val current = uiState.value
        if (current.bagItems.isEmpty()) return
        val orderNum = "ZV-${(10420..98999).random()}"
        val resolvedName = customerName.trim().ifBlank { "Valued Guest" }
        val resolvedPhone = phone.trim()
        val resolvedAddress = address.trim()
        val deliveryLabel = if (current.deliveryTier == DeliveryTier.COMPLIMENTARY) {
            "${current.deliveryTier.title} (${current.standardDeliveryEta})"
        } else {
            "${current.deliveryTier.title} (${current.deliveryTier.eta})"
        }
        val nowMillis = System.currentTimeMillis()
        val dateLabel = SimpleDateFormat("dd MMM yyyy, hh:mm a", Locale.ENGLISH).format(Date(nowMillis))
        val confirmation = OrderConfirmation(
            orderNumber = orderNum,
            customerName = resolvedName,
            itemCount = current.bagItemCount,
            totalPayableInr = current.totalInr,
            deliveryLabel = deliveryLabel,
            paymentMethod = current.paymentMethod
        )
        val snapshotItems = current.bagItems.toList()
        viewModelScope.launch {
            repository.saveOrder(
                orderNumber = orderNum,
                customerName = resolvedName,
                itemCount = current.bagItemCount,
                totalPayableInr = current.totalInr,
                deliveryLabel = deliveryLabel,
                paymentMethodTitle = current.paymentMethod.title,
                status = "Order Placed",
                orderedAtMillis = nowMillis,
                bagItems = snapshotItems
            )
            repository.clearBag()
            promoApplied.value = false
            promoCodeInput.value = ""
            lastOrder.value = confirmation

            val firebaseItems = snapshotItems.map { item ->
                val resolvedImage = when {
                    !item.imageBase64.isNullOrBlank() -> item.imageBase64
                    item.imageRes != null -> ImageCompressionUtil.compressDrawableToJpegDataUrl(
                        context = getApplication(),
                        drawableResId = item.imageRes,
                        maxWidthPx = 360,
                        qualityPercent = 68
                    ).orEmpty()
                    else -> ""
                }
                FirestoreOrderItem(
                    productId = item.productId,
                    productName = item.title,
                    image = resolvedImage,
                    size = item.size,
                    colorName = item.colorName,
                    quantity = item.quantity,
                    price = item.priceInr
                )
            }
            firebaseSource.placeOrder(
                orderNumber = orderNum,
                customerName = resolvedName,
                phone = resolvedPhone,
                address = resolvedAddress,
                dateLabel = dateLabel,
                orderedAtMillis = nowMillis,
                totalPayableInr = current.totalInr,
                items = firebaseItems
            )
        }
    }

    fun dismissOrderConfirmation() {
        lastOrder.value = null
    }

    fun findProduct(productId: String): FashionProduct? =
        repository.allProducts.find { it.id == productId }
}
