package com.example

import com.example.data.catalog.FashionCatalog
import com.example.data.model.FirestoreProduct
import com.example.data.model.formatInr
import com.example.data.model.parsePriceInr
import com.example.data.model.toDetailModel
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test

class ExampleUnitTest {
    @Test
    fun catalogProductsAndLookbooksAreValid() {
        assertTrue(FashionCatalog.products.isNotEmpty())
        FashionCatalog.products.forEach { product ->
            assertTrue(product.priceInr > 0)
            assertTrue(formatInr(product.priceInr).contains("₹"))
            assertTrue(product.sizes.containsAll(listOf("M", "L", "XL")))
            assertTrue(product.swatches.isNotEmpty())
        }
        FashionCatalog.lookbookStories.forEach { story ->
            assertTrue(story.featuredProductIds.isNotEmpty())
            story.featuredProductIds.forEach { id ->
                assertNotNull("Missing lookbook product $id", FashionCatalog.findProduct(id))
            }
        }
        assertEquals(8, FashionCatalog.products.size)
    }

    @Test
    fun firestoreProductDetailSupportsStandardSizesAndPrice() {
        val hoodie = FirestoreProduct(
            id = "doc_black_hoodie",
            name = "Black Hoodie",
            price = "1,299",
            size = "Free Size",
            image = ""
        ).toDetailModel()

        assertEquals("Black Hoodie", hoodie.title)
        assertEquals(1299, hoodie.priceInr)
        assertEquals(listOf("M", "L", "XL"), hoodie.sizes)
        assertEquals("M", hoodie.defaultSize)
    }

    @Test
    fun parsePriceInrHandlesVariousFormats() {
        assertEquals(999, parsePriceInr("999"))
        assertEquals(1499, parsePriceInr("Rs 1,499"))
        assertEquals(1299, parsePriceInr("₹1299.00"))
        assertEquals(0, parsePriceInr(""))
    }

    @Test
    fun firestoreProductSupportsOldPriceAndOutOfStock() {
        val hoodie = FirestoreProduct(
            id = "doc_hoodie_sale",
            name = "Black Hoodie",
            price = "999",
            oldPrice = "1499",
            size = "M, L, XL",
            sizes = listOf("M", "L", "XL"),
            category = "Tops",
            description = "Heavyweight fleece hoodie.",
            inStock = false,
            image = ""
        ).toDetailModel()

        assertEquals(999, hoodie.priceInr)
        assertEquals(1499, hoodie.oldPriceInr)
        assertEquals(false, hoodie.inStock)
        assertEquals("Out of Stock", hoodie.badge)
        assertEquals(listOf("M", "L", "XL"), hoodie.sizes)
    }

    @Test
    fun storeAppConfigHasExpectedBoutiqueDefaults() {
        val config = com.example.data.model.StoreAppConfig()
        assertEquals("ZENVY", config.appName)
        assertTrue(config.welcomeEnabled)
        assertTrue(config.deliveryIsFree)
        assertEquals(0, config.deliveryChargeInr)
        assertTrue(config.announcementEnabled)
        assertTrue(config.categories.size >= 4)
    }

    @Test
    fun firestoreProductGalleryExposesNonBlankImages() {
        val prod = FirestoreProduct(
            id = "doc_multi",
            name = "Silk Midi Dress",
            price = "2499",
            size = "M, L, XL",
            image = "data:image/jpeg;base64,img1",
            image2 = "",
            image3 = "data:image/jpeg;base64,img3"
        )
        assertEquals(2, prod.allImages.size)
        assertEquals(listOf("data:image/jpeg;base64,img1", "data:image/jpeg;base64,img3"), prod.allImages)
        val detail = prod.toDetailModel()
        assertEquals(2, detail.galleryImagesBase64.size)
    }

    @Test
    fun checkoutValidatorEnforcesAllFieldRulesWithExactMessages() {
        val invalid = com.example.data.model.CheckoutValidator.validateAll(
            name = "Al",
            phone = "987654321",
            address = "Short addr",
            city = "",
            state = "  ",
            pinCode = "12345"
        )
        assertTrue(invalid.hasAnyError)
        assertEquals("Please enter your full name", invalid.nameError)
        assertEquals("Please enter a correct 10 digit phone number", invalid.phoneError)
        assertEquals("Wrong PIN code. Please enter 6 digit PIN code", invalid.pinCodeError)
        assertEquals("Please enter full address with house number and area", invalid.addressError)
        assertEquals("Please enter your city", invalid.cityError)
        assertEquals("Please enter your state", invalid.stateError)

        val valid = com.example.data.model.CheckoutValidator.validateAll(
            name = "Aarav Sharma",
            phone = "9876543210",
            address = "Flat 402, Lotus Residency, MG Road",
            city = "Mumbai",
            state = "Maharashtra",
            pinCode = "400001"
        )
        assertEquals(false, valid.hasAnyError)
    }

    @Test
    fun customerOrderCancelReturnExchangeEligibilityWorks() {
        val now = 1_700_000_000_000L
        val threeDaysAgo = now - (3L * 24 * 60 * 60 * 1000)
        val tenDaysAgo = now - (10L * 24 * 60 * 60 * 1000)

        fun orderWith(status: String, deliveredAt: Long = 0L) = com.example.data.model.CustomerOrder(
            orderNumber = "ZV-10001",
            customerName = "Diya",
            itemCount = 1,
            totalPayableInr = 1299,
            deliveryLabel = "Free",
            paymentMethodTitle = "COD",
            status = status,
            orderedAtMillis = tenDaysAgo,
            deliveredAtMillis = deliveredAt,
            items = emptyList()
        )

        assertTrue(orderWith("Pending").canCancel())
        assertTrue(orderWith("Confirmed").canCancel())
        assertEquals(false, orderWith("Shipped").canCancel())
        assertEquals(false, orderWith("Delivered").canCancel())

        assertTrue(orderWith("Delivered", threeDaysAgo).canReturnOrExchange(now))
        assertEquals(false, orderWith("Delivered", tenDaysAgo).canReturnOrExchange(now))
        assertEquals(false, orderWith("Pending", threeDaysAgo).canReturnOrExchange(now))
    }

    @Test
    fun productColorHexParsingAndLegacyCompatibilityWork() {
        val lavender = com.example.data.model.parseColorHex("#E6E6FA")
        assertEquals("#E6E6FA", com.example.data.model.colorToHex(lavender))
        assertEquals(
            androidx.compose.ui.graphics.Color.Black,
            com.example.data.model.parseColorHex("not-a-hex", androidx.compose.ui.graphics.Color.Black)
        )

        val coloredProduct = FirestoreProduct(
            id = "doc_colored",
            name = "Pleated Maxi",
            price = "1899",
            size = "M, L, XL",
            image = "",
            colors = listOf(
                com.example.data.model.ProductColorOption("Black", "#111111"),
                com.example.data.model.ProductColorOption("Lavender", "#E6E6FA"),
                com.example.data.model.ProductColorOption("Butter Yellow", "#FFF3B0")
            )
        ).toDetailModel()

        assertEquals(3, coloredProduct.swatches.size)
        assertEquals(listOf("Black", "Lavender", "Butter Yellow"), coloredProduct.swatches.map { it.name })

        val legacyProduct = FirestoreProduct(
            id = "doc_legacy",
            name = "Classic Tee",
            price = "799",
            size = "M, L, XL",
            image = "",
            colors = emptyList()
        ).toDetailModel()

        assertTrue(legacyProduct.swatches.isEmpty())
    }

    @Test
    fun resolveKnownColorHexMatchesAllRequestedFashionShadesAndRejectsUnknown() {
        val expectedNames = listOf(
            "Black", "White", "Red", "Pink", "Baby Pink", "Hot Pink",
            "Blue", "Sky Blue", "Navy Blue", "Green", "Sage Green", "Olive",
            "Mint", "Yellow", "Butter Yellow", "Mustard", "Orange", "Peach",
            "Purple", "Lavender", "Lilac", "Brown", "Beige", "Cream",
            "Khaki", "Grey", "Maroon", "Wine", "Golden", "Silver",
            "Turquoise", "Teal", "Coral", "Rose Gold", "Off White",
            "Charcoal", "Denim Blue"
        )
        expectedNames.forEach { name ->
            val hex = com.example.data.model.resolveKnownColorHex(name)
            assertNotNull("Expected auto shade for $name", hex)
            assertTrue("Expected #RRGGBB hex for $name, got $hex", hex!!.startsWith("#") && hex.length == 7)
            assertEquals(hex, com.example.data.model.resolveKnownColorHex("  ${name.lowercase()}  "))
        }
        assertEquals(null, com.example.data.model.resolveKnownColorHex("Unicorn Sparkle"))
        assertEquals(null, com.example.data.model.resolveKnownColorHex("   "))
    }

    @Test
    fun buildUpiPaymentUriFormatsMerchantAndTotalAmount() {
        assertEquals(
            "upi://pay?pa=merchant@okhdfcbank&pn=ZENVY&am=1499&cu=INR&tn=ZENVY%20Order",
            com.example.data.model.buildUpiPaymentUri("  merchant@okhdfcbank ", 1499)
        )
        assertEquals(
            "upi://pay?pa=shop@upi&pn=ZENVY&am=0&cu=INR&tn=ZENVY%20Order",
            com.example.data.model.buildUpiPaymentUri("shop@upi", -50)
        )
    }

    @Test
    fun paymentSettingsAndOrderPaymentFieldsHaveExpectedDefaults() {
        val defaults = com.example.data.model.PaymentSettingsConfig()
        assertEquals("", defaults.upiId)
        assertEquals("ZENVY", defaults.merchantName)

        assertEquals("COD", com.example.ui.viewmodel.PaymentMethod.CASH_ON_DELIVERY.code)
        assertEquals("Cash on Delivery", com.example.ui.viewmodel.PaymentMethod.CASH_ON_DELIVERY.title)
        assertEquals("UPI", com.example.ui.viewmodel.PaymentMethod.PAY_ONLINE_UPI.code)
        assertEquals("Pay Online (UPI)", com.example.ui.viewmodel.PaymentMethod.PAY_ONLINE_UPI.title)

        val codOrder = com.example.data.model.CustomerOrder(
            orderNumber = "ZV-20001",
            customerName = "Riya",
            itemCount = 1,
            totalPayableInr = 1299,
            deliveryLabel = "Free",
            paymentMethodTitle = "Cash on Delivery",
            status = "Pending",
            orderedAtMillis = 1_700_000_000_000L,
            items = emptyList()
        )
        assertEquals("COD", codOrder.paymentMethod)
        assertEquals("Pay on Delivery", codOrder.paymentStatus)

        val upiFirestoreOrder = com.example.data.model.FirestoreOrder(
            id = "ord_1",
            orderNumber = "ZV-20002",
            customerName = "Ananya",
            phone = "9876543210",
            address = "12 Park Street, Kolkata",
            productName = "Silk Midi Dress",
            image = "",
            size = "M",
            quantity = 1,
            price = 2499,
            total = 2499,
            date = "18 Dec 2026",
            orderedAtMillis = 1_700_000_000_000L,
            status = "Pending",
            paymentMethod = "UPI",
            paymentStatus = "Payment Verification Pending",
            seenByAdmin = false
        )
        assertEquals("UPI", upiFirestoreOrder.paymentMethod)
        assertEquals("Payment Verification Pending", upiFirestoreOrder.paymentStatus)
    }

    @Test
    fun savedCustomerDetailsHasEmptyDefaultsAndStoresAllFields() {
        val empty = com.example.data.model.SavedCustomerDetails()
        assertEquals("", empty.customerName)
        assertEquals("", empty.phone)
        assertEquals("", empty.address)
        assertEquals("", empty.city)
        assertEquals("", empty.state)
        assertEquals("", empty.pinCode)

        val saved = com.example.data.model.SavedCustomerDetails(
            customerName = "Meera Nair",
            phone = "9876543210",
            address = "Flat 12B, Palm Meadows, Indiranagar",
            city = "Bengaluru",
            state = "Karnataka",
            pinCode = "560038"
        )
        assertEquals("Meera Nair", saved.customerName)
        assertEquals("9876543210", saved.phone)
        assertEquals("Flat 12B, Palm Meadows, Indiranagar", saved.address)
        assertEquals("Bengaluru", saved.city)
        assertEquals("Karnataka", saved.state)
        assertEquals("560038", saved.pinCode)
    }

    @Test
    fun productReviewModelStoresRatingNameAndComment() {
        val review = com.example.data.model.ProductReview(
            id = "rev_1",
            productId = "firestore_dress_1",
            customerName = "Kavya",
            rating = 5,
            comment = "Soft fabric and gorgeous fit!",
            createdAtMillis = 1_700_000_000_000L
        )
        assertEquals("rev_1", review.id)
        assertEquals("firestore_dress_1", review.productId)
        assertEquals("Kavya", review.customerName)
        assertEquals(5, review.rating)
        assertEquals("Soft fabric and gorgeous fit!", review.comment)
        assertEquals(1_700_000_000_000L, review.createdAtMillis)
    }

    @Test
    fun formatEstimatedDeliveryDateAddsTenDaysCorrectly() {
        val cal = java.util.Calendar.getInstance().apply {
            set(2026, java.util.Calendar.DECEMBER, 18, 12, 0, 0)
            set(java.util.Calendar.MILLISECOND, 0)
        }
        assertEquals(
            "Delivery by 28 Dec",
            com.example.data.model.formatEstimatedDeliveryDate(cal.timeInMillis)
        )

        val yearEnd = java.util.Calendar.getInstance().apply {
            set(2026, java.util.Calendar.DECEMBER, 26, 12, 0, 0)
            set(java.util.Calendar.MILLISECOND, 0)
        }
        assertEquals(
            "Delivery by 5 Jan",
            com.example.data.model.formatEstimatedDeliveryDate(yearEnd.timeInMillis)
        )
    }
}
