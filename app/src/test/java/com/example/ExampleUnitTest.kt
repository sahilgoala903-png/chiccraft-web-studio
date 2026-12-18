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
}
