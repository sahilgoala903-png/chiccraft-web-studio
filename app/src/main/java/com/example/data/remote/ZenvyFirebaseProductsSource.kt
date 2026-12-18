package com.example.data.remote

import android.content.Context
import com.example.data.model.FirestoreProduct
import com.google.firebase.FirebaseApp
import com.google.firebase.FirebaseOptions
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Query
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.suspendCancellableCoroutine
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
        FirebaseFirestore.getInstance(app)
    }

    fun observeProducts(): Flow<List<FirestoreProduct>> = callbackFlow {
        val registration = firestore.collection("products")
            .orderBy("createdAt", Query.Direction.DESCENDING)
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    return@addSnapshotListener
                }
                val items = snapshot?.documents?.mapNotNull { doc ->
                    val name = doc.getString("name")?.trim().orEmpty()
                    val priceRaw = doc.get("price")
                    val price = when (priceRaw) {
                        is Number -> {
                            val d = priceRaw.toDouble()
                            if (d % 1.0 == 0.0) d.toLong().toString() else d.toString()
                        }
                        is String -> priceRaw.trim()
                        else -> ""
                    }
                    val size = doc.getString("size")?.trim().orEmpty()
                    val image = doc.getString("image")?.trim().orEmpty()
                    if (name.isEmpty() && image.isEmpty()) {
                        null
                    } else {
                        FirestoreProduct(
                            id = doc.id,
                            name = name,
                            price = price,
                            size = size,
                            image = image
                        )
                    }
                }.orEmpty()
                trySend(items)
            }
        awaitClose { registration.remove() }
    }

    suspend fun addProduct(
        name: String,
        price: String,
        size: String,
        imageDataUrl: String
    ): Result<Unit> {
        return try {
            val trimmedPrice = price.trim()
            val priceValue: Any = trimmedPrice.toLongOrNull()
                ?: trimmedPrice.toDoubleOrNull()
                ?: trimmedPrice

            val payload = hashMapOf<String, Any>(
                "name" to name.trim(),
                "price" to priceValue,
                "size" to size.trim(),
                "image" to imageDataUrl,
                "createdAt" to FieldValue.serverTimestamp()
            )
            awaitTask(firestore.collection("products").add(payload))
            Result.success(Unit)
        } catch (ce: CancellationException) {
            throw ce
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun deleteProduct(documentId: String): Result<Unit> {
        return try {
            awaitTask(firestore.collection("products").document(documentId).delete())
            Result.success(Unit)
        } catch (ce: CancellationException) {
            throw ce
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    private suspend fun <T> awaitTask(task: com.google.android.gms.tasks.Task<T>): T {
        return suspendCancellableCoroutine { cont ->
            task.addOnSuccessListener { result ->
                if (cont.isActive) cont.resume(result)
            }.addOnFailureListener { exception ->
                if (cont.isActive) cont.resumeWithException(exception)
            }
        }
    }
}
