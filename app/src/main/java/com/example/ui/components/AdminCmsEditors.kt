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
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material.icons.outlined.Save
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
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
import com.example.data.model.PaymentSettingsConfig
import com.example.data.model.ProductColorOption
import com.example.data.model.StoreAppConfig
import com.example.data.model.StoreCategoryConfig
import com.example.data.model.colorToHex
import com.example.data.model.formatInr
import com.example.data.model.parseColorHex
import com.example.data.model.resolveKnownColorHex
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
        existingImage2Base64: String,
        existingImage3Base64: String,
        photoUri: Uri?,
        photoUri2: Uri?,
        photoUri3: Uri?,
        name: String,
        price: String,
        oldPrice: String,
        description: String,
        category: String,
        sizes: List<String>,
        colors: List<ProductColorOption>,
        inStock: Boolean,
        resetForm: () -> Unit
    ) -> Unit,
    onDeleteFirestoreProduct: (FirestoreProduct) -> Unit,
    onDeleteSampleProduct: (FashionProduct) -> Unit
) {
    var editingFirestoreId by remember { mutableStateOf<String?>(null) }
    var promotingSample by remember { mutableStateOf<FashionProduct?>(null) }
    var existingImageBase64 by remember { mutableStateOf("") }
    var existingImage2Base64 by remember { mutableStateOf("") }
    var existingImage3Base64 by remember { mutableStateOf("") }
    var selectedPhotoUri by remember { mutableStateOf<Uri?>(null) }
    var selectedPhotoUri2 by remember { mutableStateOf<Uri?>(null) }
    var selectedPhotoUri3 by remember { mutableStateOf<Uri?>(null) }
    var name by remember { mutableStateOf("") }
    var price by remember { mutableStateOf("") }
    var oldPrice by remember { mutableStateOf("") }
    var description by remember { mutableStateOf("") }
    var selectedCategory by remember {
        mutableStateOf(categories.firstOrNull()?.name ?: "Dresses")
    }
    var selectedSizes by remember { mutableStateOf(listOf("M", "L", "XL")) }
    var selectedColors by remember { mutableStateOf<List<ProductColorOption>>(emptyList()) }
    var colorNameInput by remember { mutableStateOf("") }
    var customPickedColor by remember { mutableStateOf(Color(0xFF1A1A1A)) }
    var showShadePickerDialog by remember { mutableStateOf(false) }
    var inStock by remember { mutableStateOf(true) }

    fun resetForm() {
        editingFirestoreId = null
        promotingSample = null
        existingImageBase64 = ""
        existingImage2Base64 = ""
        existingImage3Base64 = ""
        selectedPhotoUri = null
        selectedPhotoUri2 = null
        selectedPhotoUri3 = null
        name = ""
        price = ""
        oldPrice = ""
        description = ""
        selectedCategory = categories.firstOrNull()?.name ?: "Dresses"
        selectedSizes = listOf("M", "L", "XL")
        selectedColors = emptyList()
        colorNameInput = ""
        customPickedColor = Color(0xFF1A1A1A)
        showShadePickerDialog = false
        inStock = true
    }

    val photoPicker1 = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) selectedPhotoUri = uri
    }
    val photoPicker2 = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) selectedPhotoUri2 = uri
    }
    val photoPicker3 = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) selectedPhotoUri3 = uri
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

        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Text(
                text = "Product Photos (Photo 1 required, Photo 2 & 3 optional)",
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.onSurface
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                AdminProductPhotoSlot(
                    label = "Photo 1 *",
                    pickedUri = selectedPhotoUri,
                    existingBase64 = existingImageBase64,
                    sampleDrawableRes = promotingSample?.imageRes,
                    enabled = !isSubmitting,
                    testTag = "admin_photo_picker",
                    onPickClick = {
                        photoPicker1.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
                    },
                    onClearClick = null,
                    modifier = Modifier.weight(1f)
                )
                AdminProductPhotoSlot(
                    label = "Photo 2",
                    pickedUri = selectedPhotoUri2,
                    existingBase64 = existingImage2Base64,
                    sampleDrawableRes = null,
                    enabled = !isSubmitting,
                    testTag = "admin_photo_picker_2",
                    onPickClick = {
                        photoPicker2.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
                    },
                    onClearClick = if (selectedPhotoUri2 != null || existingImage2Base64.isNotBlank()) {
                        {
                            selectedPhotoUri2 = null
                            existingImage2Base64 = ""
                        }
                    } else null,
                    modifier = Modifier.weight(1f)
                )
                AdminProductPhotoSlot(
                    label = "Photo 3",
                    pickedUri = selectedPhotoUri3,
                    existingBase64 = existingImage3Base64,
                    sampleDrawableRes = null,
                    enabled = !isSubmitting,
                    testTag = "admin_photo_picker_3",
                    onPickClick = {
                        photoPicker3.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
                    },
                    onClearClick = if (selectedPhotoUri3 != null || existingImage3Base64.isNotBlank()) {
                        {
                            selectedPhotoUri3 = null
                            existingImage3Base64 = ""
                        }
                    } else null,
                    modifier = Modifier.weight(1f)
                )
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

        val recognizedHex = remember(colorNameInput) { resolveKnownColorHex(colorNameInput) }
        val isUnknownColorName = colorNameInput.trim().isNotEmpty() && recognizedHex == null
        val livePreviewBallColor = when {
            recognizedHex != null -> parseColorHex(recognizedHex)
            isUnknownColorName -> customPickedColor
            else -> MaterialTheme.colorScheme.surfaceContainerHigh
        }

        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(
                text = "Colours",
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.onSurface
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Surface(
                    shape = CircleShape,
                    color = livePreviewBallColor,
                    border = BorderStroke(
                        width = if (recognizedHex != null || isUnknownColorName) 1.5.dp else 1.dp,
                        color = if (recognizedHex != null || isUnknownColorName) Color.Black else MaterialTheme.colorScheme.outline
                    ),
                    modifier = Modifier
                        .size(40.dp)
                        .clip(CircleShape)
                        .testTag("admin_color_preview_ball")
                ) {}

                OutlinedTextField(
                    value = colorNameInput,
                    onValueChange = { colorNameInput = it },
                    label = { Text("Colour Name") },
                    placeholder = { Text("e.g. Black, Pink, Lavender") },
                    singleLine = true,
                    enabled = !isSubmitting,
                    modifier = Modifier
                        .weight(1f)
                        .testTag("admin_color_name_input")
                )

                Button(
                    onClick = {
                        val trimmed = colorNameInput.trim()
                        if (trimmed.isNotEmpty()) {
                            val hex = recognizedHex ?: colorToHex(customPickedColor)
                            val updated = selectedColors.filterNot {
                                it.name.equals(trimmed, ignoreCase = true)
                            } + ProductColorOption(name = trimmed, colorCode = hex)
                            selectedColors = updated
                            colorNameInput = ""
                            customPickedColor = Color(0xFF1A1A1A)
                        }
                    },
                    enabled = !isSubmitting && colorNameInput.trim().isNotEmpty(),
                    shape = RoundedCornerShape(12.dp),
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 14.dp),
                    modifier = Modifier.testTag("admin_add_color_button")
                ) {
                    Text("Add Colour", style = MaterialTheme.typography.labelMedium)
                }
            }

            if (isUnknownColorName) {
                Surface(
                    shape = MaterialTheme.shapes.small,
                    color = MaterialTheme.colorScheme.surfaceContainerLow,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("admin_unknown_color_picker")
                ) {
                    Column(
                        modifier = Modifier.padding(10.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "Unrecognised colour — pick shade:",
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            TextButton(
                                onClick = { showShadePickerDialog = true },
                                contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp),
                                modifier = Modifier.testTag("admin_open_custom_shade_dialog")
                            ) {
                                Text("Custom Shade", style = MaterialTheme.typography.labelMedium)
                            }
                        }
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            listOf(
                                Color(0xFF000000),
                                Color(0xFFFFFFFF),
                                Color(0xFFD32F2F),
                                Color(0xFFF06292),
                                Color(0xFF1E88E5),
                                Color(0xFF2E7D32),
                                Color(0xFFFDD835),
                                Color(0xFFFB8C00),
                                Color(0xFF7B1FA2),
                                Color(0xFF6D4C41),
                                Color(0xFF008080),
                                Color(0xFFD4AF37)
                            ).forEach { shade ->
                                val selectedShade = colorToHex(shade) == colorToHex(customPickedColor)
                                Box(
                                    contentAlignment = Alignment.Center,
                                    modifier = Modifier
                                        .minimumInteractiveComponentSize()
                                        .clip(CircleShape)
                                        .clickable(enabled = !isSubmitting) {
                                            customPickedColor = shade
                                        }
                                ) {
                                    Surface(
                                        shape = CircleShape,
                                        color = shade,
                                        border = BorderStroke(
                                            width = if (selectedShade) 2.5.dp else 1.dp,
                                            color = if (selectedShade) Color.Black else MaterialTheme.colorScheme.outline
                                        ),
                                        modifier = Modifier.size(28.dp)
                                    ) {}
                                }
                            }
                        }
                    }
                }
            }

            if (selectedColors.isNotEmpty()) {
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    selectedColors.forEach { colorOpt ->
                        val chipColor = remember(colorOpt.colorCode) {
                            parseColorHex(colorOpt.colorCode)
                        }
                        Surface(
                            shape = RoundedCornerShape(50),
                            color = MaterialTheme.colorScheme.surfaceContainerLow,
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                            modifier = Modifier.testTag("admin_color_chip_${colorOpt.name.lowercase().replace(" ", "_")}")
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                                modifier = Modifier.padding(start = 10.dp, end = 6.dp, top = 6.dp, bottom = 6.dp)
                            ) {
                                Surface(
                                    shape = CircleShape,
                                    color = chipColor,
                                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                                    modifier = Modifier.size(16.dp)
                                ) {}
                                Text(
                                    text = colorOpt.name,
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Box(
                                    contentAlignment = Alignment.Center,
                                    modifier = Modifier
                                        .minimumInteractiveComponentSize()
                                        .size(22.dp)
                                        .clip(CircleShape)
                                        .clickable(enabled = !isSubmitting) {
                                            selectedColors = selectedColors.filterNot {
                                                it.name.equals(colorOpt.name, ignoreCase = true)
                                            }
                                        }
                                        .testTag("admin_remove_color_${colorOpt.name.lowercase().replace(" ", "_")}")
                                ) {
                                    Icon(
                                        imageVector = Icons.Outlined.Close,
                                        contentDescription = "Remove ${colorOpt.name}",
                                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                        modifier = Modifier.size(14.dp)
                                    )
                                }
                            }
                        }
                    }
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
                    existingImage2Base64,
                    existingImage3Base64,
                    selectedPhotoUri,
                    selectedPhotoUri2,
                    selectedPhotoUri3,
                    name,
                    price,
                    oldPrice,
                    description,
                    selectedCategory,
                    selectedSizes,
                    selectedColors,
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
                                    existingImage2Base64 = prod.image2
                                    existingImage3Base64 = prod.image3
                                    selectedPhotoUri = null
                                    selectedPhotoUri2 = null
                                    selectedPhotoUri3 = null
                                    name = prod.name
                                    price = prod.price
                                    oldPrice = prod.oldPrice
                                    description = prod.description
                                    selectedCategory = prod.category
                                    selectedSizes = prod.sizes.ifEmpty { listOf("M", "L", "XL") }
                                    selectedColors = prod.colors
                                    colorNameInput = ""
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
                                    existingImage2Base64 = ""
                                    existingImage3Base64 = ""
                                    selectedPhotoUri = null
                                    selectedPhotoUri2 = null
                                    selectedPhotoUri3 = null
                                    name = sample.title
                                    price = sample.priceInr.toString()
                                    oldPrice = ""
                                    description = sample.description
                                    selectedCategory = sample.category.label
                                    selectedSizes = sample.sizes
                                    selectedColors = sample.swatches.map {
                                        ProductColorOption(name = it.name, colorCode = colorToHex(it.color))
                                    }
                                    colorNameInput = ""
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

    if (showShadePickerDialog) {
        AdminShadePickerDialog(
            initialColor = customPickedColor,
            onDismiss = { showShadePickerDialog = false },
            onSelectShade = { chosen ->
                customPickedColor = chosen
                showShadePickerDialog = false
            }
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun AdminShadePickerDialog(
    initialColor: Color,
    onDismiss: () -> Unit,
    onSelectShade: (Color) -> Unit
) {
    val initialHsv = remember(initialColor) {
        val hsv = FloatArray(3)
        android.graphics.Color.colorToHSV(
            android.graphics.Color.rgb(
                (initialColor.red * 255).toInt(),
                (initialColor.green * 255).toInt(),
                (initialColor.blue * 255).toInt()
            ),
            hsv
        )
        hsv
    }
    var hue by remember(initialColor) { mutableFloatStateOf(initialHsv[0]) }
    var saturation by remember(initialColor) { mutableFloatStateOf(initialHsv[1]) }
    var brightness by remember(initialColor) { mutableFloatStateOf(initialHsv[2]) }

    val previewColor = remember(hue, saturation, brightness) {
        Color(android.graphics.Color.HSVToColor(floatArrayOf(hue, saturation, brightness)))
    }

    val quickShades = remember {
        listOf(
            Color(0xFF1A1A1A),
            Color(0xFFF5F0E6),
            Color(0xFFF9E79F),
            Color(0xFFC8B6FF),
            Color(0xFFF4C2C2),
            Color(0xFFB88C9E),
            Color(0xFF8C5365),
            Color(0xFF9CAF88),
            Color(0xFF556B2F),
            Color(0xFF87CEEB),
            Color(0xFF1D3557),
            Color(0xFF8B4513),
            Color(0xFF722F37),
            Color(0xFFD4AF37)
        )
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = MaterialTheme.colorScheme.surface,
        title = { Text("Pick Colour Shade") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Surface(
                        shape = CircleShape,
                        color = previewColor,
                        border = BorderStroke(1.5.dp, MaterialTheme.colorScheme.outline),
                        modifier = Modifier.size(44.dp)
                    ) {}
                    Column {
                        Text(
                            text = "Selected Shade",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Text(
                            text = colorToHex(previewColor),
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                }

                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    quickShades.forEach { preset ->
                        Surface(
                            shape = CircleShape,
                            color = preset,
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .size(30.dp)
                                .clip(CircleShape)
                                .clickable {
                                    val hsv = FloatArray(3)
                                    android.graphics.Color.colorToHSV(
                                        android.graphics.Color.rgb(
                                            (preset.red * 255).toInt(),
                                            (preset.green * 255).toInt(),
                                            (preset.blue * 255).toInt()
                                        ),
                                        hsv
                                    )
                                    hue = hsv[0]
                                    saturation = hsv[1]
                                    brightness = hsv[2]
                                }
                        ) {}
                    }
                }

                Column {
                    Text("Hue", style = MaterialTheme.typography.labelSmall)
                    Slider(
                        value = hue,
                        onValueChange = { hue = it },
                        valueRange = 0f..360f
                    )
                    Text("Richness", style = MaterialTheme.typography.labelSmall)
                    Slider(
                        value = saturation,
                        onValueChange = { saturation = it },
                        valueRange = 0f..1f
                    )
                    Text("Brightness", style = MaterialTheme.typography.labelSmall)
                    Slider(
                        value = brightness,
                        onValueChange = { brightness = it },
                        valueRange = 0f..1f
                    )
                }
            }
        },
        confirmButton = {
            Button(
                onClick = { onSelectShade(previewColor) },
                modifier = Modifier.testTag("admin_shade_confirm_button")
            ) {
                Text("Use Shade")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel")
            }
        }
    )
}

@Composable
private fun AdminProductPhotoSlot(
    label: String,
    pickedUri: Uri?,
    existingBase64: String,
    sampleDrawableRes: Int?,
    enabled: Boolean,
    testTag: String,
    onPickClick: () -> Unit,
    onClearClick: (() -> Unit)?,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val pickedBitmap = remember(pickedUri) {
        pickedUri?.let { uri ->
            try {
                context.contentResolver.openInputStream(uri)?.use {
                    BitmapFactory.decodeStream(it)?.asImageBitmap()
                }
            } catch (_: Exception) {
                null
            }
        }
    }
    val existingBitmap = remember(existingBase64) {
        if (existingBase64.isNotBlank()) {
            ImageCompressionUtil.decodeBase64DataUrl(existingBase64)?.asImageBitmap()
        } else {
            null
        }
    }

    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        Surface(
            shape = MaterialTheme.shapes.small,
            color = MaterialTheme.colorScheme.surfaceContainerLow,
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
            modifier = Modifier
                .fillMaxWidth()
                .height(110.dp)
                .clip(MaterialTheme.shapes.small)
                .clickable(enabled = enabled) { onPickClick() }
                .testTag(testTag)
        ) {
            Box(modifier = Modifier.fillMaxSize()) {
                when {
                    pickedBitmap != null -> Image(
                        bitmap = pickedBitmap,
                        contentDescription = label,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                    existingBitmap != null -> Image(
                        bitmap = existingBitmap,
                        contentDescription = label,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                    sampleDrawableRes != null -> Image(
                        painter = painterResource(id = sampleDrawableRes),
                        contentDescription = label,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                    else -> Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(6.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.AddPhotoAlternate,
                            contentDescription = "Upload $label",
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(24.dp)
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "Upload",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                if (onClearClick != null && enabled) {
                    Surface(
                        shape = CircleShape,
                        color = MaterialTheme.colorScheme.surface.copy(alpha = 0.92f),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                        modifier = Modifier
                            .align(Alignment.TopEnd)
                            .padding(4.dp)
                            .minimumInteractiveComponentSize()
                            .size(26.dp)
                            .clip(CircleShape)
                            .clickable { onClearClick() }
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Outlined.Close,
                                contentDescription = "Remove $label",
                                tint = MaterialTheme.colorScheme.error,
                                modifier = Modifier.size(14.dp)
                            )
                        }
                    }
                }
            }
        }
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Medium),
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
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
fun AdminPaymentSettingsEditorSection(
    paymentSettings: PaymentSettingsConfig,
    isSubmitting: Boolean,
    onSavePaymentSettings: (upiId: String, merchantName: String) -> Unit
) {
    var upiId by remember(paymentSettings.upiId) { mutableStateOf(paymentSettings.upiId) }
    var merchantName by remember(paymentSettings.merchantName) {
        mutableStateOf(paymentSettings.merchantName.ifBlank { "ZENVY" })
    }

    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Text(
            text = "Payment Settings",
            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold),
            color = MaterialTheme.colorScheme.onSurface
        )
        Text(
            text = "Enter your UPI ID and name for Online UPI Checkout. Saved live to Firebase.",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )

        OutlinedTextField(
            value = upiId,
            onValueChange = { upiId = it },
            label = { Text("UPI ID") },
            placeholder = { Text("e.g. name@okhdfcbank") },
            singleLine = true,
            enabled = !isSubmitting,
            modifier = Modifier
                .fillMaxWidth()
                .testTag("admin_upi_id_input")
        )

        OutlinedTextField(
            value = merchantName,
            onValueChange = { merchantName = it },
            label = { Text("Your Name / Store Name") },
            placeholder = { Text("e.g. ZENVY") },
            singleLine = true,
            enabled = !isSubmitting,
            modifier = Modifier
                .fillMaxWidth()
                .testTag("admin_upi_name_input")
        )

        SaveAdminSectionButton(
            isSubmitting = isSubmitting,
            testTag = "admin_save_payment_settings_button",
            onClick = { onSavePaymentSettings(upiId, merchantName) }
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

