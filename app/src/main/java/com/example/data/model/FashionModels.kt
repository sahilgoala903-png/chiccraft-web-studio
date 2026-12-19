package com.example.data.model

import androidx.annotation.DrawableRes
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import java.text.NumberFormat
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

fun formatEstimatedDeliveryDate(
    baseTimeMillis: Long = System.currentTimeMillis(),
    daysToAdd: Int = 10
): String {
    val calendar = Calendar.getInstance().apply {
        timeInMillis = baseTimeMillis
        add(Calendar.DAY_OF_YEAR, daysToAdd)
    }
    val dateText = SimpleDateFormat("d MMM", Locale.ENGLISH).format(calendar.time)
    return "Delivery by $dateText"
}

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

fun parseColorHex(hexCode: String, fallback: Color = Color(0xFF1A1A1A)): Color {
    val cleaned = hexCode.trim().removePrefix("#")
    if (cleaned.length != 6 && cleaned.length != 8) return fallback
    val parsed = cleaned.toLongOrNull(16) ?: return fallback
    val argb = if (cleaned.length == 6) (0xFF000000L or parsed) else parsed
    return Color(argb.toInt())
}

fun colorToHex(color: Color): String {
    val rgb = color.toArgb() and 0xFFFFFF
    return String.format(Locale.ENGLISH, "#%06X", rgb)
}

private val KNOWN_PRODUCT_COLORS: Map<String, String> = mapOf(
    "black" to "#000000",
    "white" to "#FFFFFF",
    "red" to "#D32F2F",
    "pink" to "#F06292",
    "baby pink" to "#F8BBD0",
    "hot pink" to "#FF1493",
    "blue" to "#1E88E5",
    "sky blue" to "#87CEEB",
    "navy blue" to "#1B2A4A",
    "green" to "#2E7D32",
    "sage green" to "#9CAF88",
    "olive" to "#6B8E23",
    "mint" to "#98E2C6",
    "yellow" to "#FDD835",
    "butter yellow" to "#FFF3B0",
    "mustard" to "#D4A017",
    "orange" to "#FB8C00",
    "peach" to "#FFCBA4",
    "purple" to "#7B1FA2",
    "lavender" to "#C8B6FF",
    "lilac" to "#D8BFD8",
    "brown" to "#6D4C41",
    "beige" to "#E6D7C3",
    "cream" to "#FFFDD0",
    "khaki" to "#C3B091",
    "grey" to "#808080",
    "maroon" to "#800000",
    "wine" to "#722F37",
    "golden" to "#D4AF37",
    "silver" to "#C0C0C0",
    "turquoise" to "#40E0D0",
    "teal" to "#008080",
    "coral" to "#FF7F50",
    "rose gold" to "#B76E79",
    "off white" to "#FAF9F6",
    "charcoal" to "#36454F",
    "denim blue" to "#2E5894"
)

fun resolveKnownColorHex(colorName: String): String? {
    val normalized = colorName
        .trim()
        .lowercase(Locale.ENGLISH)
        .replace('-', ' ')
        .replace(Regex("\\s+"), " ")
    if (normalized.isEmpty()) return null
    return KNOWN_PRODUCT_COLORS[normalized]
}

data class PaymentSettingsConfig(
    val upiId: String = "",
    val merchantName: String = "ZENVY"
)

fun buildUpiPaymentUri(
    upiId: String,
    totalAmountInr: Int
): String {
    val cleanUpi = upiId.trim()
    val safeAmount = totalAmountInr.coerceAtLeast(0)
    return "upi://pay?pa=$cleanUpi&pn=ZENVY&am=$safeAmount&cu=INR&tn=ZENVY%20Order"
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

data class ProductColorOption(
    val name: String,
    val colorCode: String
)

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
    val colors: List<ProductColorOption> = emptyList(),
    val category: String = "New Arrivals",
    val description: String = "",
    val inStock: Boolean = true,
    val image: String,
    val image2: String = "",
    val image3: String = ""
) {
    val allImages: List<String>
        get() = listOf(image, image2, image3).filter { it.isNotBlank() }
}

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
    val galleryImagesBase64: List<String> = emptyList(),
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
    galleryImagesBase64 = emptyList(),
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
        galleryImagesBase64 = allImages,
        description = description.ifBlank {
            "Crafted for effortless everyday style, the ${name.ifBlank { "boutique piece" }} combines a soft, comfortable fit with clean minimalist tailoring designed to pair seamlessly across your wardrobe."
        },
        fabricComposition = "Soft Breathable Boutique Blend",
        careNote = "Gentle cold wash; steam on low heat.",
        fitNote = "Available in ${effectiveSizes.joinToString(", ")}",
        sizes = effectiveSizes,
        defaultSize = preferredDefault,
        swatches = colors.mapNotNull { option ->
            val trimmedName = option.name.trim()
            if (trimmedName.isBlank()) {
                null
            } else {
                val resolvedHex = option.colorCode.ifBlank {
                    resolveKnownColorHex(trimmedName).orEmpty()
                }
                ColorSwatch(trimmedName, parseColorHex(resolvedHex))
            }
        },
        sampleProduct = null,
        firestoreProduct = this
    )
}

data class SavedCustomerDetails(
    val customerName: String = "",
    val phone: String = "",
    val address: String = "",
    val city: String = "",
    val state: String = "",
    val pinCode: String = ""
)

data class ProductReview(
    val id: String = "",
    val productId: String,
    val customerName: String,
    val rating: Int,
    val comment: String,
    val createdAtMillis: Long = 0L
)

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
    val exchangeSize: String = "",
    val items: List<CustomerOrderItem>
) {
    fun canCancel(): Boolean =
        status.equals("Pending", ignoreCase = true) ||
            status.equals("Confirmed", ignoreCase = true) ||
            status.equals("Order Placed", ignoreCase = true)

    fun canReturnOrExchange(nowMillis: Long = System.currentTimeMillis()): Boolean {
        if (!status.equals("Delivered", ignoreCase = true)) return false
        val referenceMillis = if (deliveredAtMillis > 0L) deliveredAtMillis else orderedAtMillis
        if (referenceMillis <= 0L) return true
        val sevenDaysMillis = 7L * 24L * 60L * 60L * 1000L
        return (nowMillis - referenceMillis) in 0L..sevenDaysMillis
    }
}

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
    val city: String = "",
    val state: String = "",
    val pinCode: String = "",
    val productName: String,
    val image: String,
    val size: String,
    val colorName: String = "",
    val quantity: Int,
    val price: Int,
    val total: Int,
    val date: String,
    val orderedAtMillis: Long,
    val deliveredAtMillis: Long = 0L,
    val status: String,
    val paymentMethod: String = "COD",
    val paymentStatus: String = "Pay on Delivery",
    val seenByAdmin: Boolean,
    val requestType: String = "",
    val requestReason: String = "",
    val exchangeSize: String = "",
    val items: List<FirestoreOrderItem> = emptyList()
)

data class CheckoutValidationErrors(
    val nameError: String? = null,
    val phoneError: String? = null,
    val addressError: String? = null,
    val cityError: String? = null,
    val stateError: String? = null,
    val pinCodeError: String? = null
) {
    val hasAnyError: Boolean
        get() = nameError != null ||
            phoneError != null ||
            addressError != null ||
            cityError != null ||
            stateError != null ||
            pinCodeError != null
}

object CheckoutValidator {
    fun validateName(name: String): String? {
        val letterCount = name.trim().count { it.isLetter() }
        return if (letterCount < 3) "Please enter your full name" else null
    }

    fun validatePhone(phone: String): String? {
        val trimmed = phone.trim()
        return if (trimmed.length != 10 || !trimmed.all { it.isDigit() }) {
            "Please enter a correct 10 digit phone number"
        } else {
            null
        }
    }

    fun validatePinCode(pinCode: String): String? {
        val trimmed = pinCode.trim()
        return if (trimmed.length != 6 || !trimmed.all { it.isDigit() }) {
            "Wrong PIN code. Please enter 6 digit PIN code"
        } else {
            null
        }
    }

    fun validateAddress(address: String): String? {
        val trimmed = address.trim()
        val hasWords = trimmed.any { it.isLetter() } && (trimmed.contains(' ') || trimmed.contains(','))
        return if (trimmed.length < 15 || !hasWords) {
            "Please enter full address with house number and area"
        } else {
            null
        }
    }

    fun validateCity(city: String): String? =
        if (city.trim().isEmpty()) "Please enter your city" else null

    fun validateState(state: String): String? =
        if (state.trim().isEmpty()) "Please enter your state" else null

    fun validateAll(
        name: String,
        phone: String,
        address: String,
        city: String,
        state: String,
        pinCode: String
    ): CheckoutValidationErrors = CheckoutValidationErrors(
        nameError = validateName(name),
        phoneError = validatePhone(phone),
        addressError = validateAddress(address),
        cityError = validateCity(city),
        stateError = validateState(state),
        pinCodeError = validatePinCode(pinCode)
    )
}
