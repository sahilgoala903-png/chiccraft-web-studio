package com.example.data.model

import androidx.annotation.DrawableRes
import androidx.compose.ui.graphics.Color
import java.text.NumberFormat
import java.util.Locale

fun formatInr(amount: Int): String {
    val formatter = NumberFormat.getCurrencyInstance(Locale("en", "IN")).apply {
        maximumFractionDigits = 0
    }
    return formatter.format(amount)
}

fun parsePriceInr(raw: String): Int {
    val cleaned = raw.trim().replace(",", "")
    val match = Regex("""\d+""").find(cleaned)
    return match?.value?.toIntOrNull() ?: 0
}

enum class FashionCategory(val label: String) {
    ALL("All"),
    DRESSES("Dresses"),
    TOPS("Tops"),
    COORD_SETS("Co-ord Sets"),
    KURTIS("Kurtis")
}

enum class SortOption(val label: String) {
    FEATURED("Featured"),
    PRICE_LOW_HIGH("Price: Low to High"),
    PRICE_HIGH_LOW("Price: High to Low")
}

data class ColorSwatch(
    val name: String,
    val color: Color
)

data class FashionProduct(
    val id: String,
    val title: String,
    val subtitle: String,
    val category: FashionCategory,
    val priceInr: Int,
    val badge: String? = null,
    @DrawableRes val imageRes: Int,
    val description: String,
    val fabricComposition: String,
    val careNote: String,
    val fitNote: String,
    val sizes: List<String>,
    val swatches: List<ColorSwatch>,
    val isFeatured: Boolean = false
)

data class FirestoreProduct(
    val id: String,
    val name: String,
    val price: String,
    val oldPrice: String = "",
    val size: String,
    val sizes: List<String> = listOf("M", "L", "XL"),
    val category: String = "New Arrivals",
    val description: String = "",
    val inStock: Boolean = true,
    val image: String
)

data class StoreCategoryConfig(
    val id: String,
    val name: String,
    val imageBase64: String = ""
)

data class StoreAppConfig(
    val appName: String = "ZENVY",
    val brandSubtitle: String = "LADIES FASHION · BOUTIQUE",
    val logoImageBase64: String = "",
    val bannerImageBase64: String = "",
    val bannerHeading: String = "New Aesthetic Collection",
    val bannerSubtext: String = "",
    val bannerButtonText: String = "Shop Now",
    val welcomeEnabled: Boolean = true,
    val welcomeHeading: String = "Welcome to ZENVY",
    val welcomeText: String = "New Aesthetic Collection is Live",
    val welcomePandaImageBase64: String = "",
    val deliveryIsFree: Boolean = true,
    val deliveryChargeInr: Int = 0,
    val deliveryDaysText: String = "3–5 business days",
    val announcementEnabled: Boolean = true,
    val announcementText: String = "Free standard delivery on all products - Cash on Delivery available",
    val categories: List<StoreCategoryConfig> = defaultStoreCategories(),
    val hiddenSampleIds: Set<String> = emptySet()
)

fun defaultStoreCategories(): List<StoreCategoryConfig> = listOf(
    StoreCategoryConfig(id = "dresses", name = "Dresses"),
    StoreCategoryConfig(id = "tops", name = "Tops"),
    StoreCategoryConfig(id = "coord_sets", name = "Co-ord Sets"),
    StoreCategoryConfig(id = "kurtis", name = "Kurtis")
)

data class LookbookStory(
    val id: String,
    val issueNumber: String,
    val title: String,
    val seasonTag: String,
    val editorialQuote: String,
    val stylingNotes: String,
    @DrawableRes val imageRes: Int,
    val featuredProductIds: List<String>
)

data class BagLineItem(
    val entityId: Long,
    val productId: String,
    val title: String,
    val priceInr: Int,
    @DrawableRes val imageRes: Int? = null,
    val imageBase64: String? = null,
    val size: String,
    val colorName: String,
    val quantity: Int,
    val sampleProduct: FashionProduct? = null
) {
    val lineTotalInr: Int get() = priceInr * quantity
}

data class ProductDetailModel(
    val wishlistId: String,
    val title: String,
    val subtitle: String,
    val categoryLabel: String,
    val priceInr: Int,
    val oldPriceInr: Int? = null,
    val inStock: Boolean = true,
    val badge: String? = null,
    @DrawableRes val imageRes: Int? = null,
    val imageBase64: String? = null,
    val description: String,
    val fabricComposition: String,
    val careNote: String,
    val fitNote: String,
    val sizes: List<String>,
    val defaultSize: String,
    val swatches: List<ColorSwatch>,
    val sampleProduct: FashionProduct? = null,
    val firestoreProduct: FirestoreProduct? = null
)

fun FashionProduct.toDetailModel(): ProductDetailModel = ProductDetailModel(
    wishlistId = id,
    title = title,
    subtitle = subtitle,
    categoryLabel = category.label,
    priceInr = priceInr,
    oldPriceInr = null,
    inStock = true,
    badge = badge,
    imageRes = imageRes,
    imageBase64 = null,
    description = description,
    fabricComposition = fabricComposition,
    careNote = careNote,
    fitNote = fitNote,
    sizes = sizes,
    defaultSize = if (sizes.contains("M")) "M" else sizes.first(),
    swatches = swatches,
    sampleProduct = this,
    firestoreProduct = null
)

fun FirestoreProduct.toDetailModel(): ProductDetailModel {
    val effectiveSizes = if (sizes.isNotEmpty()) {
        sizes
    } else {
        val parsed = size.split(",", "/")
            .map { it.trim() }
            .filter { it.isNotBlank() && !it.equals("Free Size", ignoreCase = true) }
        if (parsed.isNotEmpty()) parsed.distinct() else listOf("M", "L", "XL")
    }
    val preferredDefault = if (effectiveSizes.contains("M")) "M" else effectiveSizes.first()
    val parsedPrice = parsePriceInr(price)
    val parsedOldPrice = parsePriceInr(oldPrice).takeIf { it > parsedPrice }

    return ProductDetailModel(
        wishlistId = "firestore_$id",
        title = name.ifBlank { "Zenvy Boutique Piece" },
        subtitle = category.ifBlank { "Zenvy New Arrival" },
        categoryLabel = category.ifBlank { "New Arrivals" },
        priceInr = parsedPrice,
        oldPriceInr = parsedOldPrice,
        inStock = inStock,
        badge = if (!inStock) "Out of Stock" else "New Arrival",
        imageRes = null,
        imageBase64 = image,
        description = description.ifBlank {
            "Crafted for effortless everyday style, the ${name.ifBlank { "boutique piece" }} combines a soft, comfortable fit with clean minimalist tailoring designed to pair seamlessly across your wardrobe."
        },
        fabricComposition = "Soft Breathable Boutique Blend",
        careNote = "Gentle cold wash; steam on low heat.",
        fitNote = "Available in ${effectiveSizes.joinToString(", ")}",
        sizes = effectiveSizes,
        defaultSize = preferredDefault,
        swatches = listOf(ColorSwatch("Boutique Edition", Color(0xFF1A1A1A))),
        sampleProduct = null,
        firestoreProduct = this
    )
}

data class CustomerOrderItem(
    val productId: String,
    val title: String,
    val priceInr: Int,
    @DrawableRes val imageRes: Int? = null,
    val imageBase64: String? = null,
    val size: String,
    val colorName: String,
    val quantity: Int
)

data class CustomerOrder(
    val orderNumber: String,
    val customerName: String,
    val itemCount: Int,
    val totalPayableInr: Int,
    val deliveryLabel: String,
    val paymentMethodTitle: String,
    val status: String,
    val orderedAtMillis: Long,
    val items: List<CustomerOrderItem>
)

data class FirestoreOrderItem(
    val productId: String = "",
    val productName: String = "",
    val image: String = "",
    val size: String = "",
    val colorName: String = "",
    val quantity: Int = 1,
    val price: Int = 0
)

data class FirestoreOrder(
    val id: String,
    val orderNumber: String,
    val customerName: String,
    val phone: String,
    val address: String,
    val productName: String,
    val image: String,
    val size: String,
    val quantity: Int,
    val price: Int,
    val total: Int,
    val date: String,
    val orderedAtMillis: Long,
    val status: String,
    val seenByAdmin: Boolean,
    val items: List<FirestoreOrderItem> = emptyList()
)
