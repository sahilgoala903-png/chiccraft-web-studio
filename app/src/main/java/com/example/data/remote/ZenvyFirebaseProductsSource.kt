package com.example.data.remote

import android.content.Context
import android.util.Log
import com.example.data.model.FirestoreOrder
import com.example.data.model.FirestoreOrderItem
import com.example.data.model.FirestoreProduct
import com.example.data.model.StoreAppConfig
import com.example.data.model.StoreCategoryConfig
import com.example.data.model.defaultStoreCategories
import com.google.android.gms.tasks.Task
import com.google.firebase.FirebaseApp
import com.google.firebase.FirebaseOptions
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreException
import com.google.firebase.firestore.FirebaseFirestoreSettings
import com.google.firebase.firestore.MetadataChanges
import com.google.firebase.firestore.PersistentCacheSettings
import com.google.firebase.firestore.SetOptions
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.flow.retryWhen
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.withTimeout
import kotlin.coroutines.resume
import kotlin.coroutines.resumeWithException

class ZenvyFirebaseProductsSource(context: Context) {

    private val firestore: FirebaseFirestore by lazy {
        val appName = "zenvy_storefront"
        val existing = FirebaseApp.getApps(context).firstOrNull { it.name == appName }
        val app = existing ?: FirebaseApp.initializeApp(
            context.applicationContext,
            FirebaseOptions.Builder()
                .setApiKey("AIzaSyDwr9YESYKqr4OkavXJkS4S-6naSTTHXkQ")
                .setApplicationId("1:766242166203:web:2e70cf55154d1dfd01209e")
                .setProjectId("zenvy-2d27f")
                .setStorageBucket("zenvy-2d27f.firebasestorage.app")
                .setGcmSenderId("766242166203")
                .build(),
            appName
        )
        FirebaseFirestore.getInstance(app).apply {
            try {
                firestoreSettings = FirebaseFirestoreSettings.Builder()
                    .setLocalCacheSettings(
                        PersistentCacheSettings.newBuilder()
                            .setSizeBytes(FirebaseFirestoreSettings.CACHE_SIZE_UNLIMITED)
                            .build()
                    )
                    .build()
            } catch (_: IllegalStateException) {
                // Already configured on prior instance
            }
        }
    }

    private fun parseNumericString(raw: Any?): String = when (raw) {
        is Number -> {
            val d = raw.toDouble()
            if (d % 1.0 == 0.0) d.toLong().toString() else d.toString()
        }
        is String -> raw.trim()
        else -> ""
    }

    fun observeProducts(): Flow<List<FirestoreProduct>> = callbackFlow {
        val registration = firestore.collection("products")
            .addSnapshotListener(MetadataChanges.INCLUDE) { snapshot, error ->
                if (error != null) {
                    Log.e(TAG, "products onSnapshot error: ${error.code} - ${error.message}", error)
                    close(error)
                    return@addSnapshotListener
                }
                val sortedDocs = snapshot?.documents.orEmpty().sortedByDescending { doc ->
                    doc.getTimestamp("createdAt")?.toDate()?.time
                        ?: doc.getTimestamp("updatedAt")?.toDate()?.time
                        ?: Long.MAX_VALUE
                }
                val items = sortedDocs.mapNotNull { doc ->
                    val name = doc.getString("name")?.trim().orEmpty()
                    val price = parseNumericString(doc.get("price"))
                    val oldPrice = parseNumericString(doc.get("oldPrice"))
                    val size = doc.getString("size")?.trim().orEmpty()
                    val rawSizes = (doc.get("sizes") as? List<*>)
                        ?.mapNotNull { (it as? String)?.trim()?.takeIf { s -> s.isNotEmpty() } }
                        .orEmpty()
                    val resolvedSizes = if (rawSizes.isNotEmpty()) {
                        rawSizes
                    } else {
                        val parsed = size.split(",", "/")
                            .map { it.trim() }
                            .filter { it.isNotBlank() && !it.equals("Free Size", ignoreCase = true) }
                        if (parsed.isNotEmpty()) parsed.distinct() else listOf("M", "L", "XL")
                    }
                    val category = doc.getString("category")?.trim().orEmpty().ifBlank { "Dresses" }
                    val description = doc.getString("description")?.trim().orEmpty()
                    val inStock = doc.getBoolean("inStock") ?: true
                    val image = doc.getString("image")?.trim().orEmpty()
                    if (name.isEmpty() && image.isEmpty()) {
                        null
                    } else {
                        FirestoreProduct(
                            id = doc.id,
                            name = name,
                            price = price,
                            oldPrice = oldPrice,
                            size = size.ifBlank { resolvedSizes.joinToString(", ") },
                            sizes = resolvedSizes,
                            category = category,
                            description = description,
                            inStock = inStock,
                            image = image
                        )
                    }
                }
                trySend(items)
            }
        awaitClose { registration.remove() }
    }.retryWhen { cause, _ ->
        if (cause is CancellationException) {
            false
        } else {
            Log.w(TAG, "Reconnecting products onSnapshot listener after error: ${cause.message}")
            delay(3_000L)
            true
        }
    }

    fun observeStoreConfig(): Flow<StoreAppConfig> = callbackFlow {
        val registration = firestore.collection("store_config")
            .document("app_settings")
            .addSnapshotListener(MetadataChanges.INCLUDE) { doc, error ->
                if (error != null) {
                    Log.e(TAG, "store_config onSnapshot error: ${error.code} - ${error.message}", error)
                    close(error)
                    return@addSnapshotListener
                }
                if (doc == null || !doc.exists()) {
                    trySend(StoreAppConfig())
                    return@addSnapshotListener
                }
                val defaults = StoreAppConfig()
                val rawCategories = doc.get("categories") as? List<*>
                val parsedCategories = if (rawCategories != null) {
                    rawCategories.mapNotNull { entry ->
                        val map = entry as? Map<*, *> ?: return@mapNotNull null
                        val name = (map["name"] as? String)?.trim().orEmpty()
                        if (name.isBlank()) return@mapNotNull null
                        val id = (map["id"] as? String)?.trim().orEmpty()
                            .ifBlank { name.lowercase().replace(Regex("[^a-z0-9]+"), "_") }
                        StoreCategoryConfig(
                            id = id,
                            name = name,
                            imageBase64 = (map["imageBase64"] as? String).orEmpty()
                        )
                    }
                } else {
                    defaultStoreCategories()
                }
                val hiddenIds = (doc.get("hiddenSampleIds") as? List<*>)
                    ?.mapNotNull { it as? String }
                    ?.toSet()
                    ?: emptySet()

                val deliveryCharge = (doc.get("deliveryChargeInr") as? Number)?.toInt()
                    ?: defaults.deliveryChargeInr

                val config = StoreAppConfig(
                    appName = doc.getString("appName")?.takeIf { it.isNotBlank() } ?: defaults.appName,
                    brandSubtitle = doc.getString("brandSubtitle") ?: defaults.brandSubtitle,
                    logoImageBase64 = doc.getString("logoImageBase64").orEmpty(),
                    bannerImageBase64 = doc.getString("bannerImageBase64").orEmpty(),
                    bannerHeading = doc.getString("bannerHeading")?.takeIf { it.isNotBlank() } ?: defaults.bannerHeading,
                    bannerSubtext = doc.getString("bannerSubtext").orEmpty(),
                    bannerButtonText = doc.getString("bannerButtonText")?.takeIf { it.isNotBlank() } ?: defaults.bannerButtonText,
                    welcomeEnabled = doc.getBoolean("welcomeEnabled") ?: defaults.welcomeEnabled,
                    welcomeHeading = doc.getString("welcomeHeading")?.takeIf { it.isNotBlank() } ?: defaults.welcomeHeading,
                    welcomeText = doc.getString("welcomeText")?.takeIf { it.isNotBlank() } ?: defaults.welcomeText,
                    welcomePandaImageBase64 = doc.getString("welcomePandaImageBase64").orEmpty(),
                    deliveryIsFree = doc.getBoolean("deliveryIsFree") ?: defaults.deliveryIsFree,
                    deliveryChargeInr = deliveryCharge,
                    deliveryDaysText = doc.getString("deliveryDaysText")?.takeIf { it.isNotBlank() } ?: defaults.deliveryDaysText,
                    announcementEnabled = doc.getBoolean("announcementEnabled") ?: defaults.announcementEnabled,
                    announcementText = doc.getString("announcementText") ?: defaults.announcementText,
                    categories = parsedCategories,
                    hiddenSampleIds = hiddenIds
                )
                trySend(config)
            }
        awaitClose { registration.remove() }
    }.retryWhen { cause, _ ->
        if (cause is CancellationException) {
            false
        } else {
            Log.w(TAG, "Reconnecting store_config onSnapshot listener after error: ${cause.message}")
            delay(3_000L)
            true
        }
    }

    suspend fun saveStoreConfigFields(fields: Map<String, Any>): Result<Unit> {
        return try {
            val payload = HashMap(fields)
            payload["updatedAt"] = FieldValue.serverTimestamp()
            awaitServerTask(
                firestore.collection("store_config")
                    .document("app_settings")
                    .set(payload, SetOptions.merge())
            )
            Result.success(Unit)
        } catch (tce: TimeoutCancellationException) {
            Result.failure(Exception("Firebase save timed out. Please check your internet connection and try again.", tce))
        } catch (ce: CancellationException) {
            throw ce
        } catch (e: Exception) {
            Result.failure(Exception(formatFirebaseError(e, "Failed to save settings in Firebase"), e))
        }
    }

    fun observeOrders(): Flow<List<FirestoreOrder>> = callbackFlow {
        val registration = firestore.collection("orders")
            .addSnapshotListener(MetadataChanges.INCLUDE) { snapshot, error ->
                if (error != null) {
                    Log.e(TAG, "orders onSnapshot error: ${error.code} - ${error.message}", error)
                    close(error)
                    return@addSnapshotListener
                }
                val sortedDocs = snapshot?.documents.orEmpty().sortedByDescending { doc ->
                    doc.getLong("orderedAtMillis")
                        ?: doc.getTimestamp("createdAt")?.toDate()?.time
                        ?: Long.MAX_VALUE
                }
                val orders = sortedDocs.mapNotNull { doc ->
                    val rawItems = doc.get("items") as? List<*>
                    val parsedItems = rawItems?.mapNotNull { entry ->
                        val map = entry as? Map<*, *> ?: return@mapNotNull null
                        FirestoreOrderItem(
                            productId = (map["productId"] as? String).orEmpty(),
                            productName = (map["productName"] as? String).orEmpty(),
                            image = (map["image"] as? String).orEmpty(),
                            size = (map["size"] as? String).orEmpty(),
                            colorName = (map["colorName"] as? String).orEmpty(),
                            quantity = (map["quantity"] as? Number)?.toInt() ?: 1,
                            price = (map["price"] as? Number)?.toInt() ?: 0
                        )
                    }.orEmpty()

                    val customerName = doc.getString("customerName")?.trim().orEmpty()
                    val productName = doc.getString("productName")?.trim().orEmpty()
                    if (customerName.isEmpty() && productName.isEmpty() && parsedItems.isEmpty()) {
                        null
                    } else {
                        FirestoreOrder(
                            id = doc.id,
                            orderNumber = doc.getString("orderNumber").orEmpty(),
                            customerName = customerName.ifBlank { "Customer" },
                            phone = doc.getString("phone").orEmpty(),
                            address = doc.getString("address").orEmpty(),
                            productName = productName.ifBlank {
                                parsedItems.joinToString(", ") { it.productName }
                            },
                            image = doc.getString("image").orEmpty()
                                .ifBlank { parsedItems.firstOrNull()?.image.orEmpty() },
                            size = doc.getString("size").orEmpty()
                                .ifBlank { parsedItems.joinToString(", ") { it.size } },
                            quantity = doc.getLong("quantity")?.toInt()
                                ?: parsedItems.sumOf { it.quantity }.coerceAtLeast(1),
                            price = doc.getLong("price")?.toInt()
                                ?: parsedItems.firstOrNull()?.price ?: 0,
                            total = doc.getLong("total")?.toInt() ?: 0,
                            date = doc.getString("date").orEmpty(),
                            orderedAtMillis = doc.getLong("orderedAtMillis") ?: 0L,
                            status = doc.getString("status").orEmpty().ifBlank { "Order Placed" },
                            seenByAdmin = doc.getBoolean("seenByAdmin") ?: false,
                            items = parsedItems
                        )
                    }
                }
                trySend(orders)
            }
        awaitClose { registration.remove() }
    }.retryWhen { cause, _ ->
        if (cause is CancellationException) {
            false
        } else {
            Log.w(TAG, "Reconnecting orders onSnapshot listener after error: ${cause.message}")
            delay(3_000L)
            true
        }
    }

    suspend fun placeOrder(
        orderNumber: String,
        customerName: String,
        phone: String,
        address: String,
        dateLabel: String,
        orderedAtMillis: Long,
        totalPayableInr: Int,
        items: List<FirestoreOrderItem>
    ): Result<Unit> {
        return try {
            val primaryName = when {
                items.size == 1 -> items.first().productName
                items.size > 1 -> items.joinToString(", ") { it.productName }
                else -> "Zenvy Order"
            }
            val primaryImage = items.firstOrNull { it.image.isNotBlank() }?.image.orEmpty()
            val joinedSizes = items.map { it.size }.distinct().joinToString(", ")
            val totalQty = items.sumOf { it.quantity }.coerceAtLeast(1)
            val primaryPrice = items.firstOrNull()?.price ?: totalPayableInr

            val serializedItems = items.map { item ->
                hashMapOf<String, Any>(
                    "productId" to item.productId,
                    "productName" to item.productName,
                    "image" to item.image,
                    "size" to item.size,
                    "colorName" to item.colorName,
                    "quantity" to item.quantity,
                    "price" to item.price
                )
            }

            val payload = hashMapOf<String, Any>(
                "orderNumber" to orderNumber,
                "customerName" to customerName.trim(),
                "phone" to phone.trim(),
                "address" to address.trim(),
                "productName" to primaryName,
                "image" to primaryImage,
                "size" to joinedSizes,
                "quantity" to totalQty,
                "price" to primaryPrice,
                "total" to totalPayableInr,
                "date" to dateLabel,
                "orderedAtMillis" to orderedAtMillis,
                "status" to "Order Placed",
                "seenByAdmin" to false,
                "createdAt" to FieldValue.serverTimestamp(),
                "items" to serializedItems
            )
            awaitServerTask(firestore.collection("orders").add(payload))
            Result.success(Unit)
        } catch (tce: TimeoutCancellationException) {
            Result.failure(Exception("Firebase order sync timed out.", tce))
        } catch (ce: CancellationException) {
            throw ce
        } catch (e: Exception) {
            Result.failure(Exception(formatFirebaseError(e, "Failed to save order in Firebase"), e))
        }
    }

    suspend fun markOrderSeen(orderId: String): Result<Unit> {
        return try {
            awaitServerTask(firestore.collection("orders").document(orderId).update("seenByAdmin", true))
            Result.success(Unit)
        } catch (tce: TimeoutCancellationException) {
            Result.failure(tce)
        } catch (ce: CancellationException) {
            throw ce
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun markAllOrdersSeen(orderIds: List<String>): Result<Unit> {
        if (orderIds.isEmpty()) return Result.success(Unit)
        return try {
            val batch = firestore.batch()
            orderIds.forEach { id ->
                batch.update(firestore.collection("orders").document(id), "seenByAdmin", true)
            }
            awaitServerTask(batch.commit())
            Result.success(Unit)
        } catch (tce: TimeoutCancellationException) {
            Result.failure(tce)
        } catch (ce: CancellationException) {
            throw ce
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun addProduct(
        name: String,
        price: String,
        oldPrice: String = "",
        description: String = "",
        category: String = "Dresses",
        sizes: List<String> = listOf("M", "L", "XL"),
        inStock: Boolean = true,
        imageDataUrl: String
    ): Result<Unit> {
        return try {
            val trimmedPrice = price.trim()
            val priceValue: Any = trimmedPrice.toLongOrNull()
                ?: trimmedPrice.toDoubleOrNull()
                ?: trimmedPrice

            val effectiveSizes = sizes.ifEmpty { listOf("M", "L", "XL") }
            val payload = hashMapOf<String, Any>(
                "name" to name.trim(),
                "price" to priceValue,
                "oldPrice" to oldPrice.trim(),
                "description" to description.trim(),
                "category" to category.trim().ifBlank { "Dresses" },
                "size" to effectiveSizes.joinToString(", "),
                "sizes" to effectiveSizes,
                "inStock" to inStock,
                "image" to imageDataUrl,
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            )
            awaitServerTask(firestore.collection("products").add(payload))
            Result.success(Unit)
        } catch (tce: TimeoutCancellationException) {
            Result.failure(Exception("Firebase save timed out. Please check your internet connection and try again.", tce))
        } catch (ce: CancellationException) {
            throw ce
        } catch (e: Exception) {
            Result.failure(Exception(formatFirebaseError(e, "Failed to save product in Firebase"), e))
        }
    }

    suspend fun updateProduct(
        documentId: String,
        name: String,
        price: String,
        oldPrice: String,
        description: String,
        category: String,
        sizes: List<String>,
        inStock: Boolean,
        imageDataUrl: String
    ): Result<Unit> {
        return try {
            val trimmedPrice = price.trim()
            val priceValue: Any = trimmedPrice.toLongOrNull()
                ?: trimmedPrice.toDoubleOrNull()
                ?: trimmedPrice

            val effectiveSizes = sizes.ifEmpty { listOf("M", "L", "XL") }
            val payload = hashMapOf<String, Any>(
                "name" to name.trim(),
                "price" to priceValue,
                "oldPrice" to oldPrice.trim(),
                "description" to description.trim(),
                "category" to category.trim().ifBlank { "Dresses" },
                "size" to effectiveSizes.joinToString(", "),
                "sizes" to effectiveSizes,
                "inStock" to inStock,
                "image" to imageDataUrl,
                "updatedAt" to FieldValue.serverTimestamp()
            )
            awaitServerTask(
                firestore.collection("products")
                    .document(documentId)
                    .set(payload, SetOptions.merge())
            )
            Result.success(Unit)
        } catch (tce: TimeoutCancellationException) {
            Result.failure(Exception("Firebase update timed out. Please check your internet connection and try again.", tce))
        } catch (ce: CancellationException) {
            throw ce
        } catch (e: Exception) {
            Result.failure(Exception(formatFirebaseError(e, "Failed to update product in Firebase"), e))
        }
    }

    suspend fun deleteProduct(documentId: String): Result<Unit> {
        return try {
            awaitServerTask(firestore.collection("products").document(documentId).delete())
            Result.success(Unit)
        } catch (tce: TimeoutCancellationException) {
            Result.failure(Exception("Firebase delete timed out. Please check your internet connection and try again.", tce))
        } catch (ce: CancellationException) {
            throw ce
        } catch (e: Exception) {
            Result.failure(Exception(formatFirebaseError(e, "Failed to delete product in Firebase"), e))
        }
    }

    private suspend fun <T> awaitServerTask(task: Task<T>, timeoutMs: Long = 15_000L): T {
        return withTimeout(timeoutMs) {
            suspendCancellableCoroutine { cont ->
                task.addOnSuccessListener { result ->
                    if (cont.isActive) cont.resume(result)
                }.addOnFailureListener { exception ->
                    if (cont.isActive) cont.resumeWithException(exception)
                }
            }
        }
    }

    private fun formatFirebaseError(e: Exception, fallbackPrefix: String): String {
        return if (e is FirebaseFirestoreException) {
            when (e.code) {
                FirebaseFirestoreException.Code.PERMISSION_DENIED ->
                    "$fallbackPrefix: Firestore permission denied (${e.localizedMessage ?: "check rules"})."
                FirebaseFirestoreException.Code.UNAVAILABLE ->
                    "$fallbackPrefix: Network unavailable. Please check internet connection."
                FirebaseFirestoreException.Code.INVALID_ARGUMENT ->
                    "$fallbackPrefix: Invalid or oversized data. Try a smaller image."
                else ->
                    "$fallbackPrefix (${e.code.name}): ${e.localizedMessage ?: "Unknown error"}"
            }
        } else {
            "$fallbackPrefix: ${e.localizedMessage ?: "Unknown error"}"
        }
    }

    companion object {
        private const val TAG = "ZenvyFirebase"
    }
}
