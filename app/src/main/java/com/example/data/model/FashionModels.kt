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

enum class FashionCategory(val label: String) {
    ALL("All"),
    DRESSES("Dresses"),
    TAILORING("Tailoring"),
    OUTERWEAR("Outerwear"),
    KNITWEAR("Knitwear"),
    ACCESSORIES("Bags & Silk")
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
    val size: String,
    val image: String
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
    val product: FashionProduct,
    val size: String,
    val colorName: String,
    val quantity: Int
) {
    val lineTotalInr: Int get() = product.priceInr * quantity
}
