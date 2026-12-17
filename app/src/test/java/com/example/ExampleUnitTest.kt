package com.example

import com.example.data.catalog.FashionCatalog
import com.example.data.model.formatInr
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
            assertTrue(product.sizes.isNotEmpty())
            assertTrue(product.swatches.isNotEmpty())
        }
        FashionCatalog.lookbookStories.forEach { story ->
            assertTrue(story.featuredProductIds.isNotEmpty())
            story.featuredProductIds.forEach { id ->
                assertNotNull("Missing lookbook product $id", FashionCatalog.findProduct(id))
            }
        }
        assertEquals(10, FashionCatalog.products.size)
    }
}
