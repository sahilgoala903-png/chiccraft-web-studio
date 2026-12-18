package com.example.util

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import android.util.Base64
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.ByteArrayOutputStream
import kotlin.math.roundToInt

object ImageCompressionUtil {

    suspend fun compressUriToJpegDataUrl(
        context: Context,
        uri: Uri,
        maxWidthPx: Int = 800,
        qualityPercent: Int = 72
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
                Bitmap.createScaledBitmap(decoded, maxWidthPx, targetHeight, true).also {
                    if (it != decoded) decoded.recycle()
                }
            } else {
                decoded
            }

            val out = ByteArrayOutputStream()
            scaledBitmap.compress(Bitmap.CompressFormat.JPEG, qualityPercent, out)
            scaledBitmap.recycle()

            val base64 = Base64.encodeToString(out.toByteArray(), Base64.NO_WRAP)
            Result.success("data:image/jpeg;base64,$base64")
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun compressDrawableToJpegDataUrl(
        context: Context,
        drawableResId: Int,
        maxWidthPx: Int = 360,
        qualityPercent: Int = 68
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

            val out = ByteArrayOutputStream()
            scaledBitmap.compress(Bitmap.CompressFormat.JPEG, qualityPercent, out)
            scaledBitmap.recycle()

            val base64 = Base64.encodeToString(out.toByteArray(), Base64.NO_WRAP)
            "data:image/jpeg;base64,$base64"
        } catch (_: Exception) {
            null
        }
    }

    fun decodeBase64DataUrl(dataUrl: String): Bitmap? {
        return try {
            val cleanBase64 = if (dataUrl.contains(",")) {
                dataUrl.substringAfter(",")
            } else {
                dataUrl
            }
            val bytes = Base64.decode(cleanBase64, Base64.DEFAULT)
            BitmapFactory.decodeByteArray(bytes, 0, bytes.size)
        } catch (_: Exception) {
            null
        }
    }
}
