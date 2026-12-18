package com.example.ui.navigation

import android.net.Uri

object StorefrontRoutes {
    const val ROUTE_ATELIER = "atelier"
    const val ROUTE_COLLECTIONS = "collections"
    const val ROUTE_LOOKBOOK = "lookbook"
    const val ROUTE_ORDERS = "orders"
    const val ROUTE_SAVED = "saved"
    const val ROUTE_BAG = "bag"
    const val ROUTE_PRODUCT_DETAIL = "product/{productId}"

    const val FIRESTORE_ID_PREFIX = "fs_"

    fun productDetail(productId: String): String = "product/${Uri.encode(productId)}"

    fun firestoreProductDetail(documentId: String): String =
        "product/${Uri.encode("$FIRESTORE_ID_PREFIX$documentId")}"
}
