package com.example.ui.components

import android.graphics.BitmapFactory
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AddPhotoAlternate
import androidx.compose.material.icons.outlined.Category
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material.icons.outlined.Save
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.model.FashionProduct
import com.example.data.model.FirestoreProduct
import com.example.data.model.StoreAppConfig
import com.example.data.model.StoreCategoryConfig
import com.example.data.model.formatInr
import com.example.util.ImageCompressionUtil

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun AdminProductsEditorSection(
    isSubmitting: Boolean,
    categories: List<StoreCategoryConfig>,
    firestoreProducts: List<FirestoreProduct>,
    sampleProducts: List<FashionProduct>,
    onSaveProduct: (
        editingFirestoreId: String?,
        promotingSample: FashionProduct?,
        existingImageBase64: String,
        photoUri: Uri?,
        name: String,
        price: String,
        oldPrice: String,
        description: String,
        category: String,
        sizes: List<String>,
        inStock: Boolean,
        resetForm: () -> Unit
    ) -> Unit,
    onDeleteFirestoreProduct: (FirestoreProduct) -> Unit,
    onDeleteSampleProduct: (FashionProduct) -> Unit
) {
    val context = LocalContext.current

    var editingFirestoreId by remember { mutableStateOf<String?>(null) }
    var promotingSample by remember { mutableStateOf<FashionProduct?>(null) }
    var existingImageBase64 by remember { mutableStateOf("") }
    var selectedPhotoUri by remember { mutableStateOf<Uri?>(null) }
    var name by remember { mutableStateOf("") }
    var price by remember { mutableStateOf("") }
    var oldPrice by remember { mutableStateOf("") }
    var description by remember { mutableStateOf("") }
    var selectedCategory by remember {
        mutableStateOf(categories.firstOrNull()?.name ?: "Dresses")
    }
    var selectedSizes by remember { mutableStateOf(listOf("M", "L", "XL")) }
    var inStock by remember { mutableStateOf(true) }

    fun resetForm() {
        editingFirestoreId = null
        promotingSample = null
        existingImageBase64 = ""
        selectedPhotoUri = null
        name = ""
        price = ""
        oldPrice = ""
        description = ""
        selectedCategory = categories.firstOrNull()?.name ?: "Dresses"
        selectedSizes = listOf("M", "L", "XL")
        inStock = true
    }

    val photoPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) selectedPhotoUri = uri
    }

    val pickedBitmap = remember(selectedPhotoUri) {
        selectedPhotoUri?.let { uri ->
            try {
                context.contentResolver.openInputStream(uri)?.use {
                    BitmapFactory.decodeStream(it)?.asImageBitmap()
                }
            } catch (_: Exception) {
                null
            }
        }
    }
    val existingBitmap = remember(existingImageBase64) {
        if (existingImageBase64.isNotBlank()) {
            ImageCompressionUtil.decodeBase64DataUrl(existingImageBase64)?.asImageBitmap()
        } else {
            null
        }
    }

    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = when {
                    editingFirestoreId != null -> "Edit Product"
                    promotingSample != null -> "Edit Boutique Product"
                    else -> "Add New Product"
                },
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold),
                color = MaterialTheme.colorScheme.onSurface
            )
            if (editingFirestoreId != null || promotingSample != null) {
                TextButton(onClick = { resetForm() }) {
                    Text("Cancel Edit")
                }
            }
        }

        Surface(
            shape = MaterialTheme.shapes.medium,
            color = MaterialTheme.colorScheme.surfaceContainerLow,
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
            modifier = Modifier
                .fillMaxWidth()
                .height(150.dp)
                .clip(MaterialTheme.shapes.medium)
                .clickable(enabled = !isSubmitting) {
                    photoPicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
                }
                .testTag("admin_photo_picker")
        ) {
            when {
                pickedBitmap != null -> Image(
                    bitmap = pickedBitmap,
                    contentDescription = "Selected product photo",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
                existingBitmap != null -> Image(
                    bitmap = existingBitmap,
                    contentDescription = "Current product photo",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
                promotingSample != null -> Image(
                    painter = painterResource(id = promotingSample!!.imageRes),
                    contentDescription = promotingSample!!.title,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
                else -> Column(
                    modifier = Modifier.fillMaxSize(),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    Icon(
                        imageVector = Icons.Outlined.AddPhotoAlternate,
                        contentDescription = "Upload product image",
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(34.dp)
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = "Tap to upload Product Image",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }

        OutlinedTextField(
            value = name,
            onValueChange = { name = it },
            label = { Text("Product Name") },
            singleLine = true,
            enabled = !isSubmitting,
            modifier = Modifier
                .fillMaxWidth()
                .testTag("admin_product_name_input")
        )

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            OutlinedTextField(
                value = price,
                onValueChange = { price = it },
                label = { Text("Price (Rs)") },
                placeholder = { Text("999") },
                singleLine = true,
                enabled = !isSubmitting,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                modifier = Modifier
                    .weight(1f)
                    .testTag("admin_product_price_input")
            )
            OutlinedTextField(
                value = oldPrice,
                onValueChange = { oldPrice = it },
                label = { Text("Old Price (Rs)") },
                placeholder = { Text("1499") },
                singleLine = true,
                enabled = !isSubmitting,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                modifier = Modifier
                    .weight(1f)
                    .testTag("admin_product_old_price_input")
            )
        }

        OutlinedTextField(
            value = description,
            onValueChange = { description = it },
            label = { Text("Description") },
            minLines = 2,
            maxLines = 4,
            enabled = !isSubmitting,
            modifier = Modifier
                .fillMaxWidth()
                .testTag("admin_product_description_input")
        )

        Text(
            text = "Category",
            style = MaterialTheme.typography.labelLarge,
            color = MaterialTheme.colorScheme.onSurface
        )
        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            categories.forEach { cat ->
                val active = selectedCategory.equals(cat.name, ignoreCase = true)
                Surface(
                    shape = RoundedCornerShape(50),
                    color = if (active) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceContainerLow,
                    border = BorderStroke(1.dp, if (active) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline),
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .clip(RoundedCornerShape(50))
                        .clickable { selectedCategory = cat.name }
                ) {
                    Text(
                        text = cat.name,
                        style = MaterialTheme.typography.labelMedium,
                        color = if (active) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp)
                    )
                }
            }
        }

        Text(
            text = "Sizes",
            style = MaterialTheme.typography.labelLarge,
            color = MaterialTheme.colorScheme.onSurface
        )
        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            listOf("XS", "S", "M", "L", "XL").forEach { sizeOpt ->
                val active = selectedSizes.contains(sizeOpt)
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = if (active) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceContainerLow,
                    border = BorderStroke(1.dp, if (active) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline),
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .clip(RoundedCornerShape(12.dp))
                        .clickable {
                            selectedSizes = if (active) {
                                (selectedSizes - sizeOpt).ifEmpty { listOf("M") }
                            } else {
                                selectedSizes + sizeOpt
                            }
                        }
                ) {
                    Text(
                        text = sizeOpt,
                        style = MaterialTheme.typography.labelLarge,
                        color = if (active) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp)
                    )
                }
            }
        }

        Surface(
            shape = MaterialTheme.shapes.small,
            color = MaterialTheme.colorScheme.surfaceContainerLow,
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = if (inStock) "In Stock" else "Out of Stock",
                        style = MaterialTheme.typography.titleSmall,
                        color = if (inStock) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.error
                    )
                    Text(
                        text = "Toggle whether customers can add or buy this product.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Switch(
                    checked = inStock,
                    onCheckedChange = { inStock = it },
                    modifier = Modifier.testTag("admin_product_stock_switch")
                )
            }
        }

        Button(
            onClick = {
                onSaveProduct(
                    editingFirestoreId,
                    promotingSample,
                    existingImageBase64,
                    selectedPhotoUri,
                    name,
                    price,
                    oldPrice,
                    description,
                    selectedCategory,
                    selectedSizes,
                    inStock
                ) {
                    resetForm()
                }
            },
            enabled = !isSubmitting,
            shape = RoundedCornerShape(50),
            contentPadding = PaddingValues(vertical = 14.dp),
            modifier = Modifier
                .fillMaxWidth()
                .testTag("admin_save_product_button")
        ) {
            if (isSubmitting) {
                CircularProgressIndicator(
                    modifier = Modifier.size(18.dp),
                    strokeWidth = 2.dp,
                    color = MaterialTheme.colorScheme.onPrimary
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text("Saving...")
            } else {
                Icon(imageVector = Icons.Outlined.Save, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(8.dp))
                Text("Save")
            }
        }

        HorizontalDivider(color = MaterialTheme.colorScheme.outline)

        if (firestoreProducts.isNotEmpty()) {
            Text(
                text = "Live Store Products (${firestoreProducts.size})",
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface
            )
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                firestoreProducts.forEach { prod ->
                    Surface(
                        shape = MaterialTheme.shapes.small,
                        color = MaterialTheme.colorScheme.surfaceContainerLow,
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(10.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(48.dp)
                                    .clip(MaterialTheme.shapes.extraSmall)
                                    .background(MaterialTheme.colorScheme.surface)
                            ) {
                                if (prod.image.isNotBlank()) {
                                    FastCachedBase64Image(
                                        dataUrl = prod.image,
                                        contentDescription = prod.name,
                                        maxWidthPx = 140,
                                        contentScale = ContentScale.Crop,
                                        modifier = Modifier.fillMaxSize()
                                    )
                                }
                            }
                            Spacer(modifier = Modifier.width(10.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = prod.name,
                                    style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold),
                                    color = MaterialTheme.colorScheme.onSurface,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                    Text(
                                        text = "Rs ${prod.price}",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.primary
                                    )
                                    if (prod.oldPrice.isNotBlank()) {
                                        Text(
                                            text = "Rs ${prod.oldPrice}",
                                            style = MaterialTheme.typography.bodySmall.copy(textDecoration = TextDecoration.LineThrough),
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                    Text(
                                        text = if (prod.inStock) "• In Stock" else "• Out of Stock",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = if (prod.inStock) MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.error
                                    )
                                }
                            }
                            OutlinedButton(
                                onClick = {
                                    editingFirestoreId = prod.id
                                    promotingSample = null
                                    existingImageBase64 = prod.image
                                    selectedPhotoUri = null
                                    name = prod.name
                                    price = prod.price
                                    oldPrice = prod.oldPrice
                                    description = prod.description
                                    selectedCategory = prod.category
                                    selectedSizes = prod.sizes.ifEmpty { listOf("M", "L", "XL") }
                                    inStock = prod.inStock
                                },
                                shape = RoundedCornerShape(50),
                                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp)
                            ) {
                                Icon(Icons.Outlined.Edit, contentDescription = null, modifier = Modifier.size(14.dp))
                                Spacer(Modifier.width(4.dp))
                                Text("Edit", style = MaterialTheme.typography.labelSmall)
                            }
                            Spacer(modifier = Modifier.width(6.dp))
                            OutlinedButton(
                                onClick = { onDeleteFirestoreProduct(prod) },
                                shape = RoundedCornerShape(50),
                                border = BorderStroke(1.dp, MaterialTheme.colorScheme.error),
                                colors = ButtonDefaults.outlinedButtonColors(contentColor = MaterialTheme.colorScheme.error),
                                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp)
                            ) {
                                Icon(Icons.Outlined.DeleteOutline, contentDescription = "Delete", modifier = Modifier.size(14.dp))
                            }
                        }
                    }
                }
            }
        }

        if (sampleProducts.isNotEmpty()) {
            Text(
                text = "Catalog Products (${sampleProducts.size})",
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface
            )
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                sampleProducts.forEach { sample ->
                    Surface(
                        shape = MaterialTheme.shapes.small,
                        color = MaterialTheme.colorScheme.surfaceContainerLow,
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(10.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            FastCachedDrawableImage(
                                drawableResId = sample.imageRes,
                                contentDescription = sample.title,
                                maxWidthPx = 140,
                                contentScale = ContentScale.Crop,
                                modifier = Modifier
                                    .size(46.dp)
                                    .clip(MaterialTheme.shapes.extraSmall)
                            )
                            Spacer(modifier = Modifier.width(10.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = sample.title,
                                    style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold),
                                    color = MaterialTheme.colorScheme.onSurface,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = formatInr(sample.priceInr),
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            OutlinedButton(
                                onClick = {
                                    editingFirestoreId = null
                                    promotingSample = sample
                                    existingImageBase64 = ""
                                    selectedPhotoUri = null
                                    name = sample.title
                                    price = sample.priceInr.toString()
                                    oldPrice = ""
                                    description = sample.description
                                    selectedCategory = sample.category.label
                                    selectedSizes = sample.sizes
                                    inStock = true
                                },
                                shape = RoundedCornerShape(50),
                                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp)
                            ) {
                                Icon(Icons.Outlined.Edit, contentDescription = null, modifier = Modifier.size(14.dp))
                                Spacer(Modifier.width(4.dp))
                                Text("Edit", style = MaterialTheme.typography.labelSmall)
                            }
                            Spacer(modifier = Modifier.width(6.dp))
                            OutlinedButton(
                                onClick = { onDeleteSampleProduct(sample) },
                                shape = RoundedCornerShape(50),
                                border = BorderStroke(1.dp, MaterialTheme.colorScheme.error),
                                colors = ButtonDefaults.outlinedButtonColors(contentColor = MaterialTheme.colorScheme.error),
                                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp),
                                modifier = Modifier.testTag("panel_delete_sample_${sample.id}")
                            ) {
                                Icon(Icons.Outlined.DeleteOutline, contentDescription = "Delete", modifier = Modifier.size(14.dp))
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun AdminBannerEditorSection(
    config: StoreAppConfig,
    isSubmitting: Boolean,
    onSaveBanner: (photoUri: Uri?, existingBase64: String, heading: String, subtext: String, buttonText: String) -> Unit
) {
    val context = LocalContext.current
    var bannerUri by remember { mutableStateOf<Uri?>(null) }
    var heading by remember(config.bannerHeading) { mutableStateOf(config.bannerHeading) }
    var subtext by remember(config.bannerSubtext) { mutableStateOf(config.bannerSubtext) }
    var buttonText by remember(config.bannerButtonText) { mutableStateOf(config.bannerButtonText) }

    LaunchedEffect(config.bannerImageBase64) {
        bannerUri = null
    }

    val picker = rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri ->
        if (uri != null) bannerUri = uri
    }
    val pickedBmp = remember(bannerUri) {
        bannerUri?.let { u ->
            try { context.contentResolver.openInputStream(u)?.use { BitmapFactory.decodeStream(it)?.asImageBitmap() } } catch (_: Exception) { null }
        }
    }
    val remoteBmp = remember(config.bannerImageBase64) {
        if (config.bannerImageBase64.isNotBlank()) ImageCompressionUtil.decodeBase64DataUrl(config.bannerImageBase64)?.asImageBitmap() else null
    }

    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Text("Edit Home Banner", style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold))

        Surface(
            shape = MaterialTheme.shapes.medium,
            color = MaterialTheme.colorScheme.surfaceContainerLow,
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
            modifier = Modifier
                .fillMaxWidth()
                .height(180.dp)
                .clip(MaterialTheme.shapes.medium)
                .clickable(enabled = !isSubmitting) {
                    picker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
                }
                .testTag("admin_banner_photo_picker")
        ) {
            when {
                pickedBmp != null -> Image(bitmap = pickedBmp, contentDescription = "Selected banner", contentScale = ContentScale.Fit, modifier = Modifier.fillMaxSize())
                remoteBmp != null -> Image(bitmap = remoteBmp, contentDescription = "Current banner", contentScale = ContentScale.Fit, modifier = Modifier.fillMaxSize())
                else -> Image(painter = painterResource(id = R.drawable.banner), contentDescription = "Default banner", contentScale = ContentScale.Fit, modifier = Modifier.fillMaxSize())
            }
        }
        Text("Tap image above to upload a new banner photo.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)

        OutlinedTextField(
            value = heading,
            onValueChange = { heading = it },
            label = { Text("Banner Heading Text") },
            singleLine = true,
            enabled = !isSubmitting,
            modifier = Modifier.fillMaxWidth().testTag("admin_banner_heading_input")
        )
        OutlinedTextField(
            value = subtext,
            onValueChange = { subtext = it },
            label = { Text("Banner Small Text") },
            singleLine = true,
            enabled = !isSubmitting,
            modifier = Modifier.fillMaxWidth().testTag("admin_banner_subtext_input")
        )
        OutlinedTextField(
            value = buttonText,
            onValueChange = { buttonText = it },
            label = { Text("Shop Now Button Text") },
            singleLine = true,
            enabled = !isSubmitting,
            modifier = Modifier.fillMaxWidth().testTag("admin_banner_cta_input")
        )

        SaveAdminSectionButton(
            isSubmitting = isSubmitting,
            testTag = "admin_save_banner_button",
            onClick = { onSaveBanner(bannerUri, config.bannerImageBase64, heading, subtext, buttonText) }
        )
    }
}

@Composable
fun AdminBrandEditorSection(
    config: StoreAppConfig,
    isSubmitting: Boolean,
    onSaveBrand: (photoUri: Uri?, existingLogoBase64: String, appName: String) -> Unit
) {
    val context = LocalContext.current
    var logoUri by remember { mutableStateOf<Uri?>(null) }
    var appName by remember(config.appName) { mutableStateOf(config.appName) }

    LaunchedEffect(config.logoImageBase64) {
        logoUri = null
    }

    val picker = rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri ->
        if (uri != null) logoUri = uri
    }
    val pickedBmp = remember(logoUri) {
        logoUri?.let { u ->
            try { context.contentResolver.openInputStream(u)?.use { BitmapFactory.decodeStream(it)?.asImageBitmap() } } catch (_: Exception) { null }
        }
    }
    val remoteBmp = remember(config.logoImageBase64) {
        if (config.logoImageBase64.isNotBlank()) ImageCompressionUtil.decodeBase64DataUrl(config.logoImageBase64)?.asImageBitmap() else null
    }

    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Text("Edit Logo & App Name", style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold))

        Surface(
            shape = CircleShape,
            color = Color(0xFFF1E5D7),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
            modifier = Modifier
                .size(116.dp)
                .align(Alignment.CenterHorizontally)
                .clip(CircleShape)
                .clickable(enabled = !isSubmitting) {
                    picker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
                }
                .testTag("admin_logo_photo_picker")
        ) {
            when {
                pickedBmp != null -> Image(bitmap = pickedBmp, contentDescription = "Selected logo", contentScale = ContentScale.Crop, modifier = Modifier.fillMaxSize())
                remoteBmp != null -> Image(bitmap = remoteBmp, contentDescription = "Current logo", contentScale = ContentScale.Crop, modifier = Modifier.fillMaxSize())
                else -> Image(painter = painterResource(id = R.drawable.img_zenvy_panda_logo_1797581451031), contentDescription = "Default logo", contentScale = ContentScale.Crop, modifier = Modifier.fillMaxSize())
            }
        }
        Text(
            text = "Tap logo above to upload a new panda logo image.",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.align(Alignment.CenterHorizontally)
        )

        OutlinedTextField(
            value = appName,
            onValueChange = { appName = it },
            label = { Text("App Brand Name (e.g. ZENVY)") },
            singleLine = true,
            enabled = !isSubmitting,
            modifier = Modifier.fillMaxWidth().testTag("admin_app_name_input")
        )

        SaveAdminSectionButton(
            isSubmitting = isSubmitting,
            testTag = "admin_save_brand_button",
            onClick = { onSaveBrand(logoUri, config.logoImageBase64, appName) }
        )
    }
}

@Composable
fun AdminWelcomeEditorSection(
    config: StoreAppConfig,
    isSubmitting: Boolean,
    onSaveWelcome: (photoUri: Uri?, existingPandaBase64: String, enabled: Boolean, heading: String, text: String) -> Unit
) {
    val context = LocalContext.current
    var pandaUri by remember { mutableStateOf<Uri?>(null) }
    var existingPanda by remember(config.welcomePandaImageBase64) { mutableStateOf(config.welcomePandaImageBase64) }
    var enabled by remember(config.welcomeEnabled) { mutableStateOf(config.welcomeEnabled) }
    var heading by remember(config.welcomeHeading) { mutableStateOf(config.welcomeHeading) }
    var text by remember(config.welcomeText) { mutableStateOf(config.welcomeText) }

    LaunchedEffect(config.welcomePandaImageBase64) {
        pandaUri = null
    }

    val picker = rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri ->
        if (uri != null) pandaUri = uri
    }
    val pickedBmp = remember(pandaUri) {
        pandaUri?.let { u ->
            try { context.contentResolver.openInputStream(u)?.use { BitmapFactory.decodeStream(it)?.asImageBitmap() } } catch (_: Exception) { null }
        }
    }
    val remoteBmp = remember(existingPanda) {
        if (existingPanda.isNotBlank()) ImageCompressionUtil.decodeBase64DataUrl(existingPanda)?.asImageBitmap() else null
    }

    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Text("Edit Welcome Popup", style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold))

        Surface(
            shape = MaterialTheme.shapes.small,
            color = MaterialTheme.colorScheme.surfaceContainerLow,
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("Welcome Popup Enabled", style = MaterialTheme.typography.titleSmall)
                Switch(
                    checked = enabled,
                    onCheckedChange = { enabled = it },
                    modifier = Modifier.testTag("admin_welcome_toggle_switch")
                )
            }
        }

        Surface(
            shape = MaterialTheme.shapes.medium,
            color = MaterialTheme.colorScheme.surfaceContainerLow,
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
            modifier = Modifier
                .fillMaxWidth()
                .height(130.dp)
                .clip(MaterialTheme.shapes.medium)
                .clickable(enabled = !isSubmitting) {
                    picker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
                }
                .testTag("admin_welcome_panda_picker")
        ) {
            Box(contentAlignment = Alignment.Center, modifier = Modifier.fillMaxSize()) {
                when {
                    pickedBmp != null -> Image(bitmap = pickedBmp, contentDescription = "Selected panda", contentScale = ContentScale.Fit, modifier = Modifier.fillMaxSize().padding(8.dp))
                    remoteBmp != null -> Image(bitmap = remoteBmp, contentDescription = "Current panda", contentScale = ContentScale.Fit, modifier = Modifier.fillMaxSize().padding(8.dp))
                    else -> CutePandaAnimation(isRunning = false, modifier = Modifier.size(96.dp))
                }
            }
        }
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text("Tap above to upload custom panda image.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            if (pandaUri != null || existingPanda.isNotBlank()) {
                TextButton(onClick = { pandaUri = null; existingPanda = "" }) {
                    Text("Use Animated Panda")
                }
            }
        }

        OutlinedTextField(
            value = heading,
            onValueChange = { heading = it },
            label = { Text("Popup Heading") },
            singleLine = true,
            enabled = !isSubmitting,
            modifier = Modifier.fillMaxWidth().testTag("admin_welcome_heading_input")
        )
        OutlinedTextField(
            value = text,
            onValueChange = { text = it },
            label = { Text("Popup Text") },
            singleLine = true,
            enabled = !isSubmitting,
            modifier = Modifier.fillMaxWidth().testTag("admin_welcome_text_input")
        )

        SaveAdminSectionButton(
            isSubmitting = isSubmitting,
            testTag = "admin_save_welcome_button",
            onClick = { onSaveWelcome(pandaUri, existingPanda, enabled, heading, text) }
        )
    }
}

@Composable
fun AdminCategoriesEditorSection(
    categories: List<StoreCategoryConfig>,
    isSubmitting: Boolean,
    onSaveCategory: (editingId: String?, name: String, photoUri: Uri?, existingImageBase64: String, resetForm: () -> Unit) -> Unit,
    onDeleteCategory: (StoreCategoryConfig) -> Unit
) {
    val context = LocalContext.current
    var editingId by remember { mutableStateOf<String?>(null) }
    var existingImg by remember { mutableStateOf("") }
    var selectedUri by remember { mutableStateOf<Uri?>(null) }
    var catName by remember { mutableStateOf("") }

    fun reset() {
        editingId = null
        existingImg = ""
        selectedUri = null
        catName = ""
    }

    val picker = rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri ->
        if (uri != null) selectedUri = uri
    }
    val pickedBmp = remember(selectedUri) {
        selectedUri?.let { u ->
            try { context.contentResolver.openInputStream(u)?.use { BitmapFactory.decodeStream(it)?.asImageBitmap() } } catch (_: Exception) { null }
        }
    }
    val existingBmp = remember(existingImg) {
        if (existingImg.isNotBlank()) ImageCompressionUtil.decodeBase64DataUrl(existingImg)?.asImageBitmap() else null
    }

    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = if (editingId != null) "Edit Category" else "Add Category",
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold)
            )
            if (editingId != null) {
                TextButton(onClick = { reset() }) { Text("Cancel Edit") }
            }
        }

        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Surface(
                shape = CircleShape,
                color = MaterialTheme.colorScheme.surfaceContainerLow,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                modifier = Modifier
                    .size(64.dp)
                    .clip(CircleShape)
                    .clickable(enabled = !isSubmitting) {
                        picker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
                    }
                    .testTag("admin_category_photo_picker")
            ) {
                Box(contentAlignment = Alignment.Center, modifier = Modifier.fillMaxSize()) {
                    when {
                        pickedBmp != null -> Image(bitmap = pickedBmp, contentDescription = "Category image", contentScale = ContentScale.Crop, modifier = Modifier.fillMaxSize())
                        existingBmp != null -> Image(bitmap = existingBmp, contentDescription = "Category image", contentScale = ContentScale.Crop, modifier = Modifier.fillMaxSize())
                        else -> Icon(Icons.Outlined.AddPhotoAlternate, contentDescription = "Upload category image", tint = MaterialTheme.colorScheme.primary)
                    }
                }
            }
            OutlinedTextField(
                value = catName,
                onValueChange = { catName = it },
                label = { Text("Category Name") },
                singleLine = true,
                enabled = !isSubmitting,
                modifier = Modifier.weight(1f).testTag("admin_category_name_input")
            )
        }

        SaveAdminSectionButton(
            isSubmitting = isSubmitting,
            testTag = "admin_save_category_button",
            onClick = {
                onSaveCategory(editingId, catName, selectedUri, existingImg) { reset() }
            }
        )

        HorizontalDivider(color = MaterialTheme.colorScheme.outline)

        Text("All Categories (${categories.size})", style = MaterialTheme.typography.titleMedium)

        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            categories.forEach { cat ->
                Surface(
                    shape = MaterialTheme.shapes.small,
                    color = MaterialTheme.colorScheme.surfaceContainerLow,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier.size(40.dp).clip(CircleShape).background(MaterialTheme.colorScheme.surface),
                            contentAlignment = Alignment.Center
                        ) {
                            if (cat.imageBase64.isNotBlank()) {
                                FastCachedBase64Image(
                                    dataUrl = cat.imageBase64,
                                    contentDescription = cat.name,
                                    maxWidthPx = 120,
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier.fillMaxSize(),
                                    fallbackContent = {
                                        Icon(Icons.Outlined.Category, contentDescription = cat.name, tint = MaterialTheme.colorScheme.secondary, modifier = Modifier.size(18.dp))
                                    }
                                )
                            } else {
                                Icon(Icons.Outlined.Category, contentDescription = cat.name, tint = MaterialTheme.colorScheme.secondary, modifier = Modifier.size(18.dp))
                            }
                        }
                        Spacer(modifier = Modifier.width(10.dp))
                        Text(cat.name, style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold), modifier = Modifier.weight(1f))
                        OutlinedButton(
                            onClick = {
                                editingId = cat.id
                                existingImg = cat.imageBase64
                                selectedUri = null
                                catName = cat.name
                            },
                            shape = RoundedCornerShape(50),
                            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp)
                        ) {
                            Text("Edit", style = MaterialTheme.typography.labelSmall)
                        }
                        Spacer(modifier = Modifier.width(6.dp))
                        OutlinedButton(
                            onClick = { onDeleteCategory(cat) },
                            shape = RoundedCornerShape(50),
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.error),
                            colors = ButtonDefaults.outlinedButtonColors(contentColor = MaterialTheme.colorScheme.error),
                            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp)
                        ) {
                            Icon(Icons.Outlined.DeleteOutline, contentDescription = "Delete", modifier = Modifier.size(14.dp))
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun AdminDeliveryEditorSection(
    config: StoreAppConfig,
    isSubmitting: Boolean,
    onSaveDelivery: (isFree: Boolean, chargeText: String, daysText: String) -> Unit
) {
    var isFree by remember(config.deliveryIsFree) { mutableStateOf(config.deliveryIsFree) }
    var chargeText by remember(config.deliveryChargeInr) { mutableStateOf(config.deliveryChargeInr.toString()) }
    var daysText by remember(config.deliveryDaysText) { mutableStateOf(config.deliveryDaysText) }

    LaunchedEffect(isFree) {
        if (isFree) chargeText = "0"
    }

    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Text("Edit Delivery Settings", style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold))

        Surface(
            shape = MaterialTheme.shapes.small,
            color = MaterialTheme.colorScheme.surfaceContainerLow,
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(if (isFree) "FREE Delivery" else "Paid Delivery", style = MaterialTheme.typography.titleSmall)
                    Text("Switch OFF to charge a standard shipping fee.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
                Switch(
                    checked = isFree,
                    onCheckedChange = { isFree = it },
                    modifier = Modifier.testTag("admin_delivery_free_switch")
                )
            }
        }

        OutlinedTextField(
            value = chargeText,
            onValueChange = { chargeText = it },
            label = { Text("Delivery Charge (Rs)") },
            singleLine = true,
            enabled = !isSubmitting && !isFree,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
            modifier = Modifier.fillMaxWidth().testTag("admin_delivery_charge_input")
        )

        OutlinedTextField(
            value = daysText,
            onValueChange = { daysText = it },
            label = { Text("Delivery Days Text") },
            placeholder = { Text("e.g. 3–5 business days") },
            singleLine = true,
            enabled = !isSubmitting,
            modifier = Modifier.fillMaxWidth().testTag("admin_delivery_days_input")
        )

        SaveAdminSectionButton(
            isSubmitting = isSubmitting,
            testTag = "admin_save_delivery_button",
            onClick = { onSaveDelivery(isFree, chargeText, daysText) }
        )
    }
}

@Composable
fun AdminAnnouncementEditorSection(
    config: StoreAppConfig,
    isSubmitting: Boolean,
    onSaveAnnouncement: (enabled: Boolean, text: String) -> Unit
) {
    var enabled by remember(config.announcementEnabled) { mutableStateOf(config.announcementEnabled) }
    var text by remember(config.announcementText) { mutableStateOf(config.announcementText) }

    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Text("Edit Top Announcement Bar", style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold))

        Surface(
            shape = MaterialTheme.shapes.small,
            color = MaterialTheme.colorScheme.surfaceContainerLow,
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("Show Announcement Bar", style = MaterialTheme.typography.titleSmall)
                Switch(
                    checked = enabled,
                    onCheckedChange = { enabled = it },
                    modifier = Modifier.testTag("admin_announcement_toggle_switch")
                )
            }
        }

        OutlinedTextField(
            value = text,
            onValueChange = { text = it },
            label = { Text("Top Offer Text") },
            minLines = 2,
            maxLines = 3,
            enabled = !isSubmitting,
            modifier = Modifier.fillMaxWidth().testTag("admin_announcement_text_input")
        )

        SaveAdminSectionButton(
            isSubmitting = isSubmitting,
            testTag = "admin_save_announcement_button",
            onClick = { onSaveAnnouncement(enabled, text) }
        )
    }
}

@Composable
private fun SaveAdminSectionButton(
    isSubmitting: Boolean,
    testTag: String,
    onClick: () -> Unit
) {
    Button(
        onClick = onClick,
        enabled = !isSubmitting,
        shape = RoundedCornerShape(50),
        contentPadding = PaddingValues(vertical = 14.dp),
        modifier = Modifier
            .fillMaxWidth()
            .testTag(testTag)
    ) {
        if (isSubmitting) {
            CircularProgressIndicator(
                modifier = Modifier.size(18.dp),
                strokeWidth = 2.dp,
                color = MaterialTheme.colorScheme.onPrimary
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text("Saving...")
        } else {
            Icon(imageVector = Icons.Outlined.Save, contentDescription = null, modifier = Modifier.size(18.dp))
            Spacer(modifier = Modifier.width(8.dp))
            Text("Save", style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold))
        }
    }
}
