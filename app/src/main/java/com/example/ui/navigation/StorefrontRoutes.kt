package com.example.ui.navigation

object StorefrontRoutes {
    const val ROUTE_ATELIER = "atelier"
    const val ROUTE_COLLECTIONS = "collections"
    const val ROUTE_LOOKBOOK = "lookbook"
    const val ROUTE_SAVED = "saved"
    const val ROUTE_BAG = "bag"
    const val ROUTE_PRODUCT_DETAIL = "product/{productId}"

    fun productDetail(productId: String): String = "product/$productId"
}
