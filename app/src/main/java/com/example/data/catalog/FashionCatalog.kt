package com.example.data.catalog

import com.example.R
import com.example.data.model.ColorSwatch
import com.example.data.model.FashionCategory
import com.example.data.model.FashionProduct
import com.example.data.model.LookbookStory
import com.example.ui.theme.SwatchBurgundy
import com.example.ui.theme.SwatchChampagneRose
import com.example.ui.theme.SwatchCognac
import com.example.ui.theme.SwatchEspresso
import com.example.ui.theme.SwatchIvory
import com.example.ui.theme.SwatchNoir
import com.example.ui.theme.SwatchSage
import com.example.ui.theme.SwatchSandLinen

object FashionCatalog {

    val products: List<FashionProduct> = listOf(
        FashionProduct(
            id = "elise_silk_midi",
            title = "Camille Bias-Cut Silk Dress",
            subtitle = "Champagne Mulberry Satin",
            category = FashionCategory.DRESSES,
            priceInr = 24500,
            badge = "Atelier Favorite",
            imageRes = R.drawable.img_silk_gown_1797268871905,
            description = "Cut on a 45-degree bias to skim the figure with fluid movement. Features a softly draped cowl neckline, delicate French seams, and an ankle-grazing fluted hem.",
            fabricComposition = "100% 22-Momme Mulberry Silk Satin",
            careNote = "Specialist dry clean only; steam lightly on reverse.",
            fitNote = "True to size with gentle drape through the waist.",
            sizes = listOf("XS", "S", "M", "L", "XL"),
            swatches = listOf(
                ColorSwatch("Champagne Rose", SwatchChampagneRose),
                ColorSwatch("Ivory Pearl", SwatchIvory),
                ColorSwatch("Velvet Noir", SwatchNoir)
            ),
            isFeatured = true
        ),
        FashionProduct(
            id = "elise_linen_blazer",
            title = "Saint-Honoré Linen Blazer",
            subtitle = "Relaxed Single-Breasted Cut",
            category = FashionCategory.TAILORING,
            priceInr = 21900,
            badge = "New Season",
            imageRes = R.drawable.img_linen_blazer_1797268871509,
            description = "Tailored in lightweight Belgian flax with softly structured shoulders, horn buttons, and full silk-habotai lining for effortless three-season layering.",
            fabricComposition = "100% Belgian Linen; 100% Silk Lining",
            careNote = "Dry clean recommended; cool press with damp cloth.",
            fitNote = "Relaxed architectural fit; size down for a closer shoulder.",
            sizes = listOf("XS", "S", "M", "L"),
            swatches = listOf(
                ColorSwatch("Warm Sand", SwatchSandLinen),
                ColorSwatch("Espresso", SwatchEspresso),
                ColorSwatch("Alabaster", SwatchIvory)
            ),
            isFeatured = true
        ),
        FashionProduct(
            id = "elise_haussmann_trench",
            title = "Haussmann Silk Trench Coat",
            subtitle = "Fluid Double-Breasted Silhouette",
            category = FashionCategory.OUTERWEAR,
            priceInr = 36500,
            badge = "Limited Run",
            imageRes = R.drawable.img_hero_editorial_1797268872408,
            description = "Our signature Paris campaign trench reimagined in water-repellent silk-cotton gabardine with storm flaps, self-tie waist belt, and elongated cuffs.",
            fabricComposition = "62% Organic Cotton, 38% Mulberry Silk",
            careNote = "Dry clean; store on wide-shouldered wooden hanger.",
            fitNote = "Generous drape designed to layer over knitwear.",
            sizes = listOf("XS", "S", "M", "L", "XL"),
            swatches = listOf(
                ColorSwatch("Ivory Cream", SwatchIvory),
                ColorSwatch("Sandstone", SwatchSandLinen),
                ColorSwatch("Deep Burgundy", SwatchBurgundy)
            ),
            isFeatured = true
        ),
        FashionProduct(
            id = "elise_cognac_tote",
            title = "Vendôme Structured Leather Bag",
            subtitle = "Vegetable-Tanned Calfskin",
            category = FashionCategory.ACCESSORIES,
            priceInr = 32000,
            badge = "Handcrafted",
            imageRes = R.drawable.img_leather_tote_1797268872398,
            description = "Hand-stitched in Florence from full-grain vegetable-tanned leather with a sculpted brass buckle clasp, suede-lined interior, and detachable crossbody strap.",
            fabricComposition = "100% Italian Calfskin Leather, Solid Brass Hardware",
            careNote = "Condition seasonally; store in included cotton dust bag.",
            fitNote = "Dimensions: 26cm W × 20cm H × 11cm D.",
            sizes = listOf("One Size"),
            swatches = listOf(
                ColorSwatch("Cognac", SwatchCognac),
                ColorSwatch("Espresso", SwatchEspresso),
                ColorSwatch("Noir", SwatchNoir)
            ),
            isFeatured = true
        ),
        FashionProduct(
            id = "elise_wide_trouser",
            title = "Palais Wide-Leg Linen Trouser",
            subtitle = "High-Waisted Pleated Front",
            category = FashionCategory.TAILORING,
            priceInr = 14900,
            imageRes = R.drawable.img_linen_blazer_1797268871509,
            description = "Crisp high-rise trousers anchored by deep front pleats and an elongating wide-leg silhouette. Pairs seamlessly with silk camisoles or the Saint-Honoré Blazer.",
            fabricComposition = "100% European Flax Linen",
            careNote = "Cold gentle hand wash or dry clean.",
            fitNote = "High waist, 31-inch inseam with 2-inch blind hem.",
            sizes = listOf("XS", "S", "M", "L", "XL"),
            swatches = listOf(
                ColorSwatch("Ivory", SwatchIvory),
                ColorSwatch("Warm Sand", SwatchSandLinen),
                ColorSwatch("Sage Mist", SwatchSage)
            )
        ),
        FashionProduct(
            id = "elise_cashmere_knit",
            title = "Marais Brushed Cashmere Pullover",
            subtitle = "Cloud-Soft Grade-A Yarn",
            category = FashionCategory.KNITWEAR,
            priceInr = 19500,
            badge = "Bestseller",
            imageRes = R.drawable.img_leather_tote_1797268872398,
            description = "Spun from long-staple Inner Mongolian cashmere with a delicate V-neckline and ribbed cuffs. Brushed lightly for an airy, luminous halo.",
            fabricComposition = "100% Grade-A Cashmere (12-Gauge)",
            careNote = "Hand wash cold with wool balm; dry flat away from heat.",
            fitNote = "Relaxed silhouette; true to size.",
            sizes = listOf("XS", "S", "M", "L"),
            swatches = listOf(
                ColorSwatch("Oatmeal Ivory", SwatchIvory),
                ColorSwatch("Blush Rose", SwatchChampagneRose),
                ColorSwatch("Burgundy", SwatchBurgundy)
            )
        ),
        FashionProduct(
            id = "elise_silk_scarf",
            title = "Rivoli Printed Silk Carré",
            subtitle = "Hand-Rolled Edge 90cm Scarf",
            category = FashionCategory.ACCESSORIES,
            priceInr = 8900,
            imageRes = R.drawable.img_leather_tote_1797268872398,
            description = "An archival botanical and equestrian motif screen-printed onto crisp silk twill, finished by hand with traditional roulotté rolled edges.",
            fabricComposition = "100% Como Silk Twill",
            careNote = "Dry clean only.",
            fitNote = "Square 90cm × 90cm.",
            sizes = listOf("One Size"),
            swatches = listOf(
                ColorSwatch("Burgundy & Cream", SwatchBurgundy),
                ColorSwatch("Champagne", SwatchChampagneRose)
            )
        ),
        FashionProduct(
            id = "elise_evening_slip",
            title = "Opéra Draped Evening Dress",
            subtitle = "Luminous Liquid Silk",
            category = FashionCategory.DRESSES,
            priceInr = 28500,
            badge = "Evening Edit",
            imageRes = R.drawable.img_silk_gown_1797268871905,
            description = "Designed for candlelit evenings with ultra-fine rouleau straps, an open low-scooped back, and an effortless bias skirt that catches every step.",
            fabricComposition = "100% Heavyweight Silk Charmeuse",
            careNote = "Dry clean only.",
            fitNote = "Skims the silhouette; adjustable straps.",
            sizes = listOf("XS", "S", "M", "L"),
            swatches = listOf(
                ColorSwatch("Rose Champagne", SwatchChampagneRose),
                ColorSwatch("Deep Burgundy", SwatchBurgundy),
                ColorSwatch("Espresso", SwatchEspresso)
            )
        ),
        FashionProduct(
            id = "elise_silk_camisole",
            title = "Tuileries Ivory Silk Camisole",
            subtitle = "Double-Faced Matte Crepe",
            category = FashionCategory.TAILORING,
            priceInr = 9800,
            imageRes = R.drawable.img_hero_editorial_1797268872408,
            description = "An essential foundational layer crafted in opaque double-layer silk crepe de chine with French dart shaping and subtle V-neck drape.",
            fabricComposition = "100% Silk Crepe de Chine",
            careNote = "Hand wash cold or dry clean.",
            fitNote = "True to size; non-sheer double front.",
            sizes = listOf("XS", "S", "M", "L", "XL"),
            swatches = listOf(
                ColorSwatch("Ivory", SwatchIvory),
                ColorSwatch("Champagne", SwatchChampagneRose),
                ColorSwatch("Noir", SwatchNoir)
            )
        ),
        FashionProduct(
            id = "elise_gold_hoops",
            title = "Sculptural Hammered Hoops",
            subtitle = "18k Gold Vermeil on Silver",
            category = FashionCategory.ACCESSORIES,
            priceInr = 7500,
            imageRes = R.drawable.img_leather_tote_1797268872398,
            description = "Organic hammered gold hoops with hollow-core construction for featherlight all-day wear and sunlit warmth against the collarbone.",
            fabricComposition = "18k Gold Vermeil over Recycled 925 Sterling Silver",
            careNote = "Polish gently with soft microfiber cloth.",
            fitNote = "Diameter: 28mm; hypoallergenic titanium posts.",
            sizes = listOf("One Size"),
            swatches = listOf(
                ColorSwatch("18k Warm Gold", SwatchCognac)
            )
        )
    )

    val lookbookStories: List<LookbookStory> = listOf(
        LookbookStory(
            id = "look_01",
            issueNumber = "LOOK 01",
            title = "Golden Hour on Rue Royale",
            seasonTag = "AUTUMN / WINTER CAMPAIGN",
            editorialQuote = "Fluid ivory tailoring that moves with the afternoon breeze along limestone colonnades.",
            stylingNotes = "Layer the Haussmann Silk Trench over our double-faced Tuileries Camisole and finish with sculptural hammered gold hoops.",
            imageRes = R.drawable.img_hero_editorial_1797268872408,
            featuredProductIds = listOf("elise_haussmann_trench", "elise_silk_camisole", "elise_gold_hoops")
        ),
        LookbookStory(
            id = "look_02",
            issueNumber = "LOOK 02",
            title = "Luminous Bias & Evening Silk",
            seasonTag = "EVENING COLLECTION",
            editorialQuote = "Draped 22-momme mulberry satin that catches quiet light from dawn aperitif to midnight.",
            stylingNotes = "Pair the Camille Bias-Cut Silk Dress with minimal leather heels and a structured cognac clutch for effortless evening poise.",
            imageRes = R.drawable.img_silk_gown_1797268871905,
            featuredProductIds = listOf("elise_silk_midi", "elise_evening_slip", "elise_cognac_tote")
        ),
        LookbookStory(
            id = "look_03",
            issueNumber = "LOOK 03",
            title = "Architectural Belgian Linen",
            seasonTag = "ATELIER TAILORING",
            editorialQuote = "Unstructured precision: sunlit sand linen balanced against crisp pleated ivory trousers.",
            stylingNotes = "Roll the sleeves of the Saint-Honoré Blazer to reveal delicate gold bracelets and tuck the Tuileries Camisole into high-waisted trousers.",
            imageRes = R.drawable.img_linen_blazer_1797268871509,
            featuredProductIds = listOf("elise_linen_blazer", "elise_wide_trouser", "elise_silk_camisole")
        ),
        LookbookStory(
            id = "look_04",
            issueNumber = "LOOK 04",
            title = "Travertine, Cashmere & Calfskin",
            seasonTag = "HERITAGE ACCESSORIES",
            editorialQuote = "Tactile essentials designed to patina gracefully through decades of travel and daily ritual.",
            stylingNotes = "Knot the Rivoli Silk Carré around the top handle of the Vendôme Bag alongside cloud-soft brushed cashmere knitwear.",
            imageRes = R.drawable.img_leather_tote_1797268872398,
            featuredProductIds = listOf("elise_cognac_tote", "elise_cashmere_knit", "elise_silk_scarf", "elise_gold_hoops")
        )
    )

    fun findProduct(id: String): FashionProduct? = products.find { it.id == id }
}
