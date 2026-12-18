package com.example.ui.components

import androidx.annotation.DrawableRes
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import com.example.util.ImageBitmapMemoryCache
import com.example.util.ImageCompressionUtil

@Composable
fun rememberCachedBase64Image(
    dataUrl: String,
    maxWidthPx: Int = 440
): ImageBitmap? {
    val cacheKey = remember(dataUrl, maxWidthPx) {
        if (dataUrl.isBlank()) "" else ImageBitmapMemoryCache.base64Key(dataUrl, maxWidthPx)
    }
    val initial = remember(cacheKey) {
        if (cacheKey.isBlank()) null else ImageBitmapMemoryCache.get(cacheKey)
    }
    val state by produceState(initialValue = initial, key1 = cacheKey) {
        if (value == null && dataUrl.isNotBlank()) {
            value = ImageCompressionUtil.getOrDecodeBase64Bitmap(dataUrl, maxWidthPx)
        }
    }
    return state
}

@Composable
fun rememberCachedDrawableImage(
    @DrawableRes drawableResId: Int,
    maxWidthPx: Int = 440
): ImageBitmap? {
    val context = LocalContext.current
    val cacheKey = remember(drawableResId, maxWidthPx) {
        ImageBitmapMemoryCache.drawableKey(drawableResId, maxWidthPx)
    }
    val initial = remember(cacheKey) {
        ImageBitmapMemoryCache.get(cacheKey)
    }
    val state by produceState(initialValue = initial, key1 = cacheKey) {
        if (value == null) {
            value = ImageCompressionUtil.getOrDecodeDrawableBitmap(context, drawableResId, maxWidthPx)
        }
    }
    return state
}

@Composable
fun FastCachedBase64Image(
    dataUrl: String,
    contentDescription: String,
    modifier: Modifier = Modifier,
    maxWidthPx: Int = 440,
    contentScale: ContentScale = ContentScale.Crop,
    alignment: Alignment = Alignment.Center,
    placeholderColor: Color = MaterialTheme.colorScheme.surfaceContainerLow,
    fallbackContent: (@Composable () -> Unit)? = null
) {
    val bitmap = rememberCachedBase64Image(dataUrl = dataUrl, maxWidthPx = maxWidthPx)
    if (bitmap != null) {
        Image(
            bitmap = bitmap,
            contentDescription = contentDescription,
            contentScale = contentScale,
            alignment = alignment,
            modifier = modifier
        )
    } else if (fallbackContent != null) {
        Box(
            modifier = modifier.background(placeholderColor),
            contentAlignment = Alignment.Center
        ) {
            fallbackContent()
        }
    } else {
        Box(modifier = modifier.background(placeholderColor))
    }
}

@Composable
fun FastCachedDrawableImage(
    @DrawableRes drawableResId: Int,
    contentDescription: String,
    modifier: Modifier = Modifier,
    maxWidthPx: Int = 440,
    contentScale: ContentScale = ContentScale.Crop,
    alignment: Alignment = Alignment.Center,
    placeholderColor: Color = MaterialTheme.colorScheme.surfaceContainerLow
) {
    val bitmap = rememberCachedDrawableImage(drawableResId = drawableResId, maxWidthPx = maxWidthPx)
    if (bitmap != null) {
        Image(
            bitmap = bitmap,
            contentDescription = contentDescription,
            contentScale = contentScale,
            alignment = alignment,
            modifier = modifier
        )
    } else {
        Box(modifier = modifier.fillMaxSize().background(placeholderColor))
    }
}
