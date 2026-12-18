package com.example.data.catalog

import com.example.R
import com.example.data.model.ColorSwatch
import com.example.data.model.FashionCategory
import com.example.data.model.FashionProduct
import com.example.data.model.LookbookStory
import com.example.ui.theme.SwatchBurgundy
import com.example.ui.theme.SwatchChampagneRose
import com.example.ui.theme.SwatchEspresso
import com.example.ui.theme.SwatchIvory
import com.example.ui.theme.SwatchNoir
import com.example.ui.theme.SwatchSage
import com.example.ui.theme.SwatchSandLinen

object FashionCatalog {

    val products: List<FashionProduct> = listOf(
        FashionProduct(
            id = "zenvy_aesthetic_dress",
            title = "Aesthetic Pastel Dress",
            subtitle = "Soft Blush Tiered Midi",
            category = FashionCategory.DRESSES,
            priceInr = 999,
            badge = "Bestseller",
            imageRes = R.drawable.img_hero_korean_pastel_1797579893134,
            description = "A breezy pastel midi dress with soft puff sleeves, self-tie waist belt, and gentle tiered skirt designed for effortless daytime charm.",
            fabricComposition = "Breathable Cotton Linen Blend",
            careNote = "Gentle hand wash cold; steam on low.",
            fitNote = "Relaxed waist tie; true to size.",
            sizes = listOf("XS", "S", "M", "L", "XL"),
            swatches = listOf(
                ColorSwatch("Pastel Blush", SwatchChampagneRose),
                ColorSwatch("Ivory Cream", SwatchIvory),
                ColorSwatch("Sage Mist", SwatchSage)
            ),
            isFeatured = true
        ),
        FashionProduct(
            id = "zenvy_oversized_shirt",
            title = "Oversized Shirt",
            subtitle = "Relaxed Everyday Poplin",
            category = FashionCategory.TOPS,
            priceInr = 799,
            badge = "New Arrival",
            imageRes = R.drawable.img_linen_blazer_1797268871509,
            description = "Effortlessly tailored oversized button-down shirt with drop shoulders and breathable woven cotton-linen finish.",
            fabricComposition = "100% Combed Cotton Linen",
            careNote = "Machine wash cold on gentle cycle.",
            fitNote = "Intentionally relaxed oversized fit.",
            sizes = listOf("XS", "S", "M", "L", "XL"),
            swatches = listOf(
                ColorSwatch("Warm Sand", SwatchSandLinen),
                ColorSwatch("Pure Ivory", SwatchIvory),
                ColorSwatch("Sage Mist", SwatchSage)
            ),
            isFeatured = true
        ),
        FashionProduct(
            id = "zenvy_korean_top",
            title = "Korean Style Top",
            subtitle = "Minimalist Puff-Sleeve Blouse",
            category = FashionCategory.TOPS,
            priceInr = 699,
            badge = "Trending",
            imageRes = R.drawable.img_hero_korean_pastel_1797579893134,
            description = "Chic Seoul-inspired top featuring soft puff sleeves, clean seam lines, and ultra-soft breathable fabric.",
            fabricComposition = "Soft Cotton Modal Blend",
            careNote = "Cold wash; dry flat.",
            fitNote = "Soft tailored fit; pairs easily with high-rise trousers or skirts.",
            sizes = listOf("XS", "S", "M", "L", "XL"),
            swatches = listOf(
                ColorSwatch("Cream Ivory", SwatchIvory),
                ColorSwatch("Soft Rose", SwatchChampagneRose),
                ColorSwatch("Classic Black", SwatchNoir)
            ),
            isFeatured = true
        ),
        FashionProduct(
            id = "zenvy_linen_coord",
            title = "Linen Co-ord Set",
            subtitle = "Two-Piece Blazer & Wide Trousers",
            category = FashionCategory.COORD_SETS,
            priceInr = 1499,
            badge = "Boutique Pick",
            imageRes = R.drawable.img_linen_blazer_1797268871509,
            description = "Coordinated breathable linen blazer and pleated wide-leg trousers tailored for a clean monochromatic boutique look.",
            fabricComposition = "100% Breathable Flax Linen",
            careNote = "Gentle cold wash or dry clean.",
            fitNote = "Relaxed jacket with high-waisted wide-leg trousers.",
            sizes = listOf("XS", "S", "M", "L", "XL"),
            swatches = listOf(
                ColorSwatch("Oatmeal Sand", SwatchSandLinen),
                ColorSwatch("Ivory White", SwatchIvory),
                ColorSwatch("Espresso", SwatchEspresso)
            ),
            isFeatured = true
        ),
        FashionProduct(
            id = "zenvy_satin_slip",
            title = "Champagne Satin Slip Dress",
            subtitle = "Soft Draped Midi Dress",
            category = FashionCategory.DRESSES,
            priceInr = 1299,
            badge = "Evening Edit",
            imageRes = R.drawable.img_silk_gown_1797268871905,
            description = "Luminous ankle-length satin dress with delicate adjustable straps and a flattering bias-cut flared hem.",
            fabricComposition = "Luxe Mulberry Satin Blend",
            careNote = "Dry clean or gentle cold hand wash.",
            fitNote = "Skims the figure comfortably.",
            sizes = listOf("XS", "S", "M", "L", "XL"),
            swatches = listOf(
                ColorSwatch("Champagne", SwatchChampagneRose),
                ColorSwatch("Wine Burgundy", SwatchBurgundy),
                ColorSwatch("Espresso", SwatchEspresso)
            ),
            isFeatured = true
        ),
        FashionProduct(
            id = "zenvy_ivory_kurti",
            title = "Pastel Pleated Kurti",
            subtitle = "Soft Flowing Everyday Kurti",
            category = FashionCategory.KURTIS,
            priceInr = 949,
            badge = "Featured",
            imageRes = R.drawable.img_silk_gown_1797268871905,
            description = "Graceful straight-cut pastel kurti with delicate gathered accents and breathable comfort for festive and casual wear.",
            fabricComposition = "Soft Mulmul Cotton Blend",
            careNote = "Gentle hand wash cold.",
            fitNote = "Relaxed airy fit; true to size.",
            sizes = listOf("XS", "S", "M", "L", "XL"),
            swatches = listOf(
                ColorSwatch("Pastel Blush", SwatchChampagneRose),
                ColorSwatch("Ivory Cream", SwatchIvory),
                ColorSwatch("Wine", SwatchBurgundy)
            ),
            isFeatured = true
        ),
        FashionProduct(
            id = "zenvy_knit_top",
            title = "Soft Knit Cream Top",
            subtitle = "Cozy Everyday Knit",
            category = FashionCategory.TOPS,
            priceInr = 899,
            imageRes = R.drawable.img_leather_tote_1797268872398,
            description = "Cloud-soft cream V-neck knit top with refined ribbed cuffs for effortless everyday elegance.",
            fabricComposition = "Fine Brushed Cotton Knit",
            careNote = "Hand wash cold; lay flat to dry.",
            fitNote = "Relaxed cozy fit; true to size.",
            sizes = listOf("XS", "S", "M", "L", "XL"),
            swatches = listOf(
                ColorSwatch("Oatmeal Cream", SwatchIvory),
                ColorSwatch("Blush", SwatchChampagneRose),
                ColorSwatch("Charcoal Black", SwatchNoir)
            ),
            isFeatured = true
        ),
        FashionProduct(
            id = "zenvy_coord_knit_set",
            title = "Cream Cotton Kurti Set",
            subtitle = "Minimalist Ethnic Co-ord",
            category = FashionCategory.KURTIS,
            priceInr = 1199,
            badge = "Curated Set",
            imageRes = R.drawable.img_leather_tote_1797268872398,
            description = "Clean ivory cotton kurti paired with soft tonal detailing for a refined minimalist everyday wardrobe.",
            fabricComposition = "100% Soft Combed Cotton",
            careNote = "Gentle cold wash.",
            fitNote = "Comfortable straight fit.",
            sizes = listOf("XS", "S", "M", "L", "XL"),
            swatches = listOf(
                ColorSwatch("Ivory Cream", SwatchIvory),
                ColorSwatch("Sandstone", SwatchSandLinen),
                ColorSwatch("Burgundy", SwatchBurgundy)
            ),
            isFeatured = true
        )
    )

    val lookbookStories: List<LookbookStory> = listOf(
        LookbookStory(
            id = "look_01",
            issueNumber = "LOOK 01",
            title = "Pastel Aesthetic Daywear",
            seasonTag = "NEW AESTHETIC COLLECTION",
            editorialQuote = "Soft blush tones and airy movement designed for effortless everyday confidence.",
            stylingNotes = "Style the Aesthetic Pastel Dress with dainty gold hoops or pair the Korean Style Top with cream wide-leg trousers.",
            imageRes = R.drawable.img_hero_korean_pastel_1797579893134,
            featuredProductIds = listOf("zenvy_aesthetic_dress", "zenvy_korean_top")
        ),
        LookbookStory(
            id = "look_02",
            issueNumber = "LOOK 02",
            title = "Soft Blush Satin",
            seasonTag = "EVENING COLLECTION",
            editorialQuote = "Fluid satin dresses and pastel kurtis that catch gentle light with understated grace.",
            stylingNotes = "Pair the Champagne Satin Slip Dress or Pastel Pleated Kurti with minimal strappy heels.",
            imageRes = R.drawable.img_silk_gown_1797268871905,
            featuredProductIds = listOf("zenvy_satin_slip", "zenvy_ivory_kurti")
        ),
        LookbookStory(
            id = "look_03",
            issueNumber = "LOOK 03",
            title = "Warm Beige Linen Co-ords",
            seasonTag = "BOUTIQUE TAILORING",
            editorialQuote = "Breathable sand linen paired with crisp cotton staples for every day of the week.",
            stylingNotes = "Wear the Linen Co-ord Set together for tailored polish or layer the Oversized Shirt open.",
            imageRes = R.drawable.img_linen_blazer_1797268871509,
            featuredProductIds = listOf("zenvy_linen_coord", "zenvy_oversized_shirt")
        ),
        LookbookStory(
            id = "look_04",
            issueNumber = "LOOK 04",
            title = "Cream Knits & Cotton Kurtis",
            seasonTag = "EVERYDAY ESSENTIALS",
            editorialQuote = "Soft textures and clean cream tones curated to elevate daily outfits.",
            stylingNotes = "Alternate between the Soft Knit Cream Top and Cream Cotton Kurti Set for polished everyday comfort.",
            imageRes = R.drawable.img_leather_tote_1797268872398,
            featuredProductIds = listOf("zenvy_knit_top", "zenvy_coord_knit_set")
        )
    )

    fun findProduct(id: String): FashionProduct? = products.find { it.id == id }
}
