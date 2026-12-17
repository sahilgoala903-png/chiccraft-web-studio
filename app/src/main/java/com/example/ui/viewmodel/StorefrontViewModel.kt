package com.example.ui.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.local.FashionDatabase
import com.example.data.model.BagLineItem
import com.example.data.model.FashionCategory
import com.example.data.model.FashionProduct
import com.example.data.model.LookbookStory
import com.example.data.model.SortOption
import com.example.data.repository.FashionRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

enum class DeliveryTier(val title: String, val eta: String, val feeInr: Int) {
    COMPLIMENTARY("Atelier Standard", "3–5 business days", 0),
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
    val products: List<FashionProduct> = emptyList(),
    val filteredProducts: List<FashionProduct> = emptyList(),
    val featuredProducts: List<FashionProduct> = emptyList(),
    val lookbookStories: List<LookbookStory> = emptyList(),
    val wishlistIds: Set<String> = emptySet(),
    val savedProducts: List<FashionProduct> = emptyList(),
    val bagItems: List<BagLineItem> = emptyList(),
    val bagItemCount: Int = 0,
    val subtotalInr: Int = 0,
    val promoCodeInput: String = "",
    val promoApplied: Boolean = false,
    val discountInr: Int = 0,
    val deliveryTier: DeliveryTier = DeliveryTier.COMPLIMENTARY,
    val paymentMethod: PaymentMethod = PaymentMethod.CASH_ON_DELIVERY,
    val shippingFeeInr: Int = 0,
    val standardShippingFeeInr: Int = 499,
    val totalInr: Int = 0,
    val freeShippingThresholdInr: Int = 15000,
    val selectedCategory: FashionCategory = FashionCategory.ALL,
    val searchQuery: String = "",
    val sortOption: SortOption = SortOption.FEATURED,
    val lastOrderConfirmation: OrderConfirmation? = null
)

class StorefrontViewModel(application: Application) : AndroidViewModel(application) {

    private val repository: FashionRepository = FashionRepository(
        FashionDatabase.getInstance(application).fashionDao()
    )

    private val selectedCategory = MutableStateFlow(FashionCategory.ALL)
    private val searchQuery = MutableStateFlow("")
    private val sortOption = MutableStateFlow(SortOption.FEATURED)
    private val promoCodeInput = MutableStateFlow("")
    private val promoApplied = MutableStateFlow(false)
    private val deliveryTier = MutableStateFlow(DeliveryTier.COMPLIMENTARY)
    private val paymentMethod = MutableStateFlow(PaymentMethod.CASH_ON_DELIVERY)
    private val lastOrder = MutableStateFlow<OrderConfirmation?>(null)

    private data class FilterState(
        val category: FashionCategory,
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

    private val filterFlow = combine(selectedCategory, searchQuery, sortOption) { cat, q, sort ->
        FilterState(cat, q, sort)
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

    val uiState: StateFlow<StorefrontUiState> = combine(
        repository.wishlistIds,
        repository.bagItems,
        filterFlow,
        checkoutFlow
    ) { wishlist, bag, filter, checkout ->
        val all = repository.allProducts
        val queryTrimmed = filter.query.trim().lowercase()
        val filtered = all
            .filter { product ->
                val matchesCat = filter.category == FashionCategory.ALL || product.category == filter.category
                val matchesQuery = queryTrimmed.isEmpty() ||
                    product.title.lowercase().contains(queryTrimmed) ||
                    product.subtitle.lowercase().contains(queryTrimmed) ||
                    product.category.label.lowercase().contains(queryTrimmed) ||
                    product.fabricComposition.lowercase().contains(queryTrimmed)
                matchesCat && matchesQuery
            }
            .let { list ->
                when (filter.sort) {
                    SortOption.FEATURED -> list.sortedByDescending { it.isFeatured }
                    SortOption.PRICE_LOW_HIGH -> list.sortedBy { it.priceInr }
                    SortOption.PRICE_HIGH_LOW -> list.sortedByDescending { it.priceInr }
                }
            }

        val subtotal = bag.sumOf { it.lineTotalInr }
        val discount = if (checkout.promoApplied) (subtotal * 0.15).toInt() else 0
        val effectiveShipping = when {
            bag.isEmpty() -> 0
            checkout.deliveryTier == DeliveryTier.EXPRESS -> DeliveryTier.EXPRESS.feeInr
            subtotal >= 15000 -> 0
            else -> 499
        }
        val total = (subtotal - discount + effectiveShipping).coerceAtLeast(0)

        StorefrontUiState(
            products = all,
            filteredProducts = filtered,
            featuredProducts = all.filter { it.isFeatured },
            lookbookStories = repository.lookbookStories,
            wishlistIds = wishlist,
            savedProducts = all.filter { wishlist.contains(it.id) },
            bagItems = bag,
            bagItemCount = bag.sumOf { it.quantity },
            subtotalInr = subtotal,
            promoCodeInput = checkout.promoInput,
            promoApplied = checkout.promoApplied,
            discountInr = discount,
            deliveryTier = checkout.deliveryTier,
            paymentMethod = checkout.paymentMethod,
            shippingFeeInr = effectiveShipping,
            totalInr = total,
            selectedCategory = filter.category,
            searchQuery = filter.query,
            sortOption = filter.sort,
            lastOrderConfirmation = checkout.lastOrder
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = StorefrontUiState(
            products = repository.allProducts,
            filteredProducts = repository.allProducts,
            featuredProducts = repository.allProducts.filter { it.isFeatured },
            lookbookStories = repository.lookbookStories
        )
    )

    fun selectCategory(category: FashionCategory) {
        selectedCategory.value = category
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

    fun addToBag(productId: String, size: String, colorName: String) {
        viewModelScope.launch {
            repository.addToBag(productId, size, colorName)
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

    fun placeOrder(customerName: String) {
        val current = uiState.value
        if (current.bagItems.isEmpty()) return
        val orderNum = "ZV-${(10420..98999).random()}"
        val confirmation = OrderConfirmation(
            orderNumber = orderNum,
            customerName = customerName.ifBlank { "Valued Guest" },
            itemCount = current.bagItemCount,
            totalPayableInr = current.totalInr,
            deliveryLabel = "${current.deliveryTier.title} (${current.deliveryTier.eta})",
            paymentMethod = current.paymentMethod
        )
        viewModelScope.launch {
            repository.clearBag()
            promoApplied.value = false
            promoCodeInput.value = ""
            lastOrder.value = confirmation
        }
    }

    fun dismissOrderConfirmation() {
        lastOrder.value = null
    }

    fun findProduct(productId: String): FashionProduct? =
        repository.allProducts.find { it.id == productId }
}
