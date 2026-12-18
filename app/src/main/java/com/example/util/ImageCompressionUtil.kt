package com.example.util

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import android.util.Base64
import android.util.LruCache
import androidx.annotation.DrawableRes
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.ByteArrayOutputStream
import kotlin.math.max
import kotlin.math.roundToInt

object ImageBitmapMemoryCache {
    private val maxMemoryKb = (Runtime.getRuntime().maxMemory() / 1024L).toInt()
    private val cacheSizeKb = (maxMemoryKb / 6).coerceIn(8 * 1024, 32 * 1024)

    private val cache = object : LruCache<String, ImageBitmap>(cacheSizeKb) {
        override fun sizeOf(key: String, value: ImageBitmap): Int {
            // 4 bytes per pixel in KB
            return ((value.width * value.height * 4L) / 1024L).toInt().coerceAtLeast(1)
        }
    }

    fun get(key: String): ImageBitmap? = cache.get(key)

    fun put(key: String, bitmap: ImageBitmap) {
        if (cache.get(key) == null) {
            cache.put(key, bitmap)
        }
    }

    fun base64Key(dataUrl: String, maxWidthPx: Int): String =
        "b64_${dataUrl.length}_${dataUrl.hashCode()}_$maxWidthPx"

    fun drawableKey(@DrawableRes resId: Int, maxWidthPx: Int): String =
        "res_${resId}_$maxWidthPx"
}

object ImageCompressionUtil {

    suspend fun compressUriToJpegDataUrl(
        context: Context,
        uri: Uri,
        maxWidthPx: Int = 800,
        qualityPercent: Int = 72,
        targetMaxBytes: Int = 220_000
    ): Result<String> = withContext(Dispatchers.IO) {
        try {
            val resolver = context.contentResolver
            val boundsOptions = BitmapFactory.Options().apply {
                inJustDecodeBounds = true
            }
            resolver.openInputStream(uri)?.use { stream ->
                BitmapFactory.decodeStream(stream, null, boundsOptions)
            } ?: return@withContext Result.failure(IllegalStateException("Unable to read image"))

            val origWidth = boundsOptions.outWidth
            val origHeight = boundsOptions.outHeight
            if (origWidth <= 0 || origHeight <= 0) {
                return@withContext Result.failure(IllegalStateException("Invalid image dimensions"))
            }

            var sampleSize = 1
            while (origWidth / sampleSize > maxWidthPx * 2) {
                sampleSize *= 2
            }

            val decodeOptions = BitmapFactory.Options().apply {
                inSampleSize = sampleSize
            }
            val decoded = resolver.openInputStream(uri)?.use { stream ->
                BitmapFactory.decodeStream(stream, null, decodeOptions)
            } ?: return@withContext Result.failure(IllegalStateException("Unable to decode image"))

            val scaledBitmap = if (decoded.width > maxWidthPx) {
                val targetHeight = (decoded.height * (maxWidthPx.toFloat() / decoded.width.toFloat()))
                    .roundToInt()
                    .coerceAtLeast(1)
                val outBmp = Bitmap.createBitmap(maxWidthPx, targetHeight, Bitmap.Config.ARGB_8888)
                val canvas = android.graphics.Canvas(outBmp)
                val destRect = android.graphics.Rect(0, 0, maxWidthPx, targetHeight)
                val paint = android.graphics.Paint(android.graphics.Paint.ANTI_ALIAS_FLAG or android.graphics.Paint.FILTER_BITMAP_FLAG)
                canvas.drawBitmap(decoded, null, destRect, paint)
                decoded.recycle()
                outBmp
            } else {
                decoded
            }

            val bytes = compressToTargetSize(scaledBitmap, qualityPercent, targetMaxBytes)
            scaledBitmap.recycle()

            val base64 = Base64.encodeToString(bytes, Base64.NO_WRAP)
            Result.success("data:image/jpeg;base64,$base64")
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun compressDrawableToJpegDataUrl(
        context: Context,
        drawableResId: Int,
        maxWidthPx: Int = 280,
        qualityPercent: Int = 64
    ): String? = withContext(Dispatchers.IO) {
        try {
            val boundsOptions = BitmapFactory.Options().apply { inJustDecodeBounds = true }
            BitmapFactory.decodeResource(context.resources, drawableResId, boundsOptions)
            val origWidth = boundsOptions.outWidth
            var sampleSize = 1
            while (origWidth > 0 && origWidth / sampleSize > maxWidthPx * 2) {
                sampleSize *= 2
            }
            val decodeOptions = BitmapFactory.Options().apply { inSampleSize = sampleSize }
            val decoded = BitmapFactory.decodeResource(context.resources, drawableResId, decodeOptions)
                ?: return@withContext null

            val scaledBitmap = if (decoded.width > maxWidthPx) {
                val targetHeight = (decoded.height * (maxWidthPx.toFloat() / decoded.width.toFloat()))
                    .roundToInt()
                    .coerceAtLeast(1)
                Bitmap.createScaledBitmap(decoded, maxWidthPx, targetHeight, true).also {
                    if (it != decoded) decoded.recycle()
                }
            } else {
                decoded
            }

            val bytes = compressToTargetSize(scaledBitmap, qualityPercent, 45_000)
            scaledBitmap.recycle()

            val base64 = Base64.encodeToString(bytes, Base64.NO_WRAP)
            "data:image/jpeg;base64,$base64"
        } catch (_: Exception) {
            null
        }
    }

    private fun compressToTargetSize(
        bitmap: Bitmap,
        initialQuality: Int,
        targetMaxBytes: Int
    ): ByteArray {
        val out = ByteArrayOutputStream()
        var currentQuality = initialQuality.coerceIn(38, 85)
        bitmap.compress(Bitmap.CompressFormat.JPEG, currentQuality, out)
        while (out.size() > targetMaxBytes && currentQuality > 42) {
            currentQuality = (currentQuality - 10).coerceAtLeast(40)
            out.reset()
            bitmap.compress(Bitmap.CompressFormat.JPEG, currentQuality, out)
        }
        return out.toByteArray()
    }

    fun decodeBase64DataUrl(dataUrl: String, maxWidthPx: Int = 640): Bitmap? {
        if (dataUrl.isBlank()) return null
        return try {
            val cleanBase64 = if (dataUrl.contains(",")) {
                dataUrl.substringAfter(",")
            } else {
                dataUrl
            }
            val bytes = Base64.decode(cleanBase64, Base64.DEFAULT)
            if (bytes.isEmpty()) return null

            val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
            BitmapFactory.decodeByteArray(bytes, 0, bytes.size, bounds)
            var sampleSize = 1
            val longestSide = max(bounds.outWidth, bounds.outHeight)
            if (longestSide > maxWidthPx) {
                while (longestSide / (sampleSize * 2) >= maxWidthPx) {
                    sampleSize *= 2
                }
            }
            val decodeOptions = BitmapFactory.Options().apply {
                inSampleSize = sampleSize
                inPreferredConfig = Bitmap.Config.RGB_565
            }
            BitmapFactory.decodeByteArray(bytes, 0, bytes.size, decodeOptions)
        } catch (_: Exception) {
            null
        }
    }

    fun decodeDrawableDownsampled(
        context: Context,
        @DrawableRes drawableResId: Int,
        maxWidthPx: Int = 520
    ): Bitmap? {
        return try {
            val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
            BitmapFactory.decodeResource(context.resources, drawableResId, bounds)
            var sampleSize = 1
            val longestSide = max(bounds.outWidth, bounds.outHeight)
            if (longestSide > maxWidthPx) {
                while (longestSide / (sampleSize * 2) >= maxWidthPx) {
                    sampleSize *= 2
                }
            }
            val decodeOptions = BitmapFactory.Options().apply {
                inSampleSize = sampleSize
                inPreferredConfig = Bitmap.Config.RGB_565
            }
            BitmapFactory.decodeResource(context.resources, drawableResId, decodeOptions)
        } catch (_: Exception) {
            null
        }
    }

    suspend fun getOrDecodeBase64Bitmap(
        dataUrl: String,
        maxWidthPx: Int = 480
    ): ImageBitmap? {
        if (dataUrl.isBlank()) return null
        val key = ImageBitmapMemoryCache.base64Key(dataUrl, maxWidthPx)
        ImageBitmapMemoryCache.get(key)?.let { return it }
        return withContext(Dispatchers.Default) {
            ImageBitmapMemoryCache.get(key)?.let { return@withContext it }
            decodeBase64DataUrl(dataUrl, maxWidthPx)?.asImageBitmap()?.also { bmp ->
                ImageBitmapMemoryCache.put(key, bmp)
            }
        }
    }

    suspend fun getOrDecodeDrawableBitmap(
        context: Context,
        @DrawableRes drawableResId: Int,
        maxWidthPx: Int = 480
    ): ImageBitmap? {
        val key = ImageBitmapMemoryCache.drawableKey(drawableResId, maxWidthPx)
        ImageBitmapMemoryCache.get(key)?.let { return it }
        val appContext = context.applicationContext
        return withContext(Dispatchers.Default) {
            ImageBitmapMemoryCache.get(key)?.let { return@withContext it }
            decodeDrawableDownsampled(appContext, drawableResId, maxWidthPx)?.asImageBitmap()?.also { bmp ->
                ImageBitmapMemoryCache.put(key, bmp)
            }
        }
    }
}
