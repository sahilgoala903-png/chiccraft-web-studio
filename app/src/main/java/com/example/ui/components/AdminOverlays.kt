package com.example.ui.components

import android.net.Uri
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Check
import androidx.compose.material.icons.outlined.Image
import androidx.compose.material.icons.outlined.LocationOn
import androidx.compose.material.icons.outlined.Phone
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.model.FashionProduct
import com.example.data.model.FirestoreOrder
import com.example.data.model.FirestoreOrderItem
import com.example.data.model.FirestoreProduct
import com.example.data.model.StoreAppConfig
import com.example.data.model.StoreCategoryConfig
import com.example.data.model.formatInr

@Composable
fun AdminPinDialog(
    logoImageBase64: String = "",
    appName: String = "ZENVY",
    onDismiss: () -> Unit,
    onSubmitPin: (String) -> Unit
) {
    var pinInput by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = MaterialTheme.colorScheme.surface,
        title = {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                ZenvyPandaLogoMark(
                    logoImageBase64 = logoImageBase64,
                    contentDescription = "$appName logo",
                    modifier = Modifier.size(38.dp)
                )
                Text("Enter Admin PIN:")
            }
        },
        text = {
            OutlinedTextField(
                value = pinInput,
                onValueChange = { pinInput = it },
                label = { Text("PIN") },
                singleLine = true,
                visualTransformation = PasswordVisualTransformation(),
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("admin_pin_input")
            )
        },
        confirmButton = {
            Button(
                onClick = { onSubmitPin(pinInput) },
                modifier = Modifier.testTag("admin_pin_submit")
            ) {
                Text("OK")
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
fun AdminAlertDialog(
    message: String,
    logoImageBase64: String = "",
    appName: String = "Zenvy",
    onDismiss: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = MaterialTheme.colorScheme.surface,
        title = {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                ZenvyPandaLogoMark(
                    logoImageBase64 = logoImageBase64,
                    contentDescription = "$appName logo",
                    modifier = Modifier.size(36.dp)
                )
                Text("$appName Admin")
            }
        },
        text = { Text(message) },
        confirmButton = {
            Button(
                onClick = onDismiss,
                modifier = Modifier.testTag("admin_alert_ok")
            ) {
                Text("OK")
            }
        }
    )
}

@Composable
fun DeleteProductConfirmDialog(
    onConfirm: () -> Unit,
    onDismiss: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = MaterialTheme.colorScheme.surface,
        title = { Text("Delete Product") },
        text = { Text("Delete this product?") },
        confirmButton = {
            Button(
                onClick = onConfirm,
                modifier = Modifier.testTag("confirm_delete_product_button")
            ) {
                Text("Delete")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel")
            }
        }
    )
}

private enum class AdminSectionTab(val label: String) {
    ORDERS("Orders"),
    PRODUCTS("Products"),
    BANNER("Banner"),
    BRAND("Logo & Name"),
    WELCOME("Welcome"),
    CATEGORIES("Categories"),
    DELIVERY("Delivery"),
    ANNOUNCEMENT("Offer Bar")
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AdminPanelSheet(
    isSubmitting: Boolean,
    storeConfig: StoreAppConfig,
    firestoreProducts: List<FirestoreProduct>,
    sampleProducts: List<FashionProduct>,
    adminOrders: List<FirestoreOrder>,
    unseenOrdersCount: Int,
    onDismiss: () -> Unit,
    onLogout: () -> Unit,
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
    onDeleteSampleProduct: (FashionProduct) -> Unit,
    onSaveBanner: (photoUri: Uri?, existingBase64: String, heading: String, subtext: String, buttonText: String) -> Unit,
    onSaveBrand: (photoUri: Uri?, existingLogoBase64: String, appName: String) -> Unit,
    onSaveWelcome: (photoUri: Uri?, existingPandaBase64: String, enabled: Boolean, heading: String, text: String) -> Unit,
    onSaveCategory: (editingId: String?, name: String, photoUri: Uri?, existingImageBase64: String, resetForm: () -> Unit) -> Unit,
    onDeleteCategory: (StoreCategoryConfig) -> Unit,
    onSaveDelivery: (isFree: Boolean, chargeText: String, daysText: String) -> Unit,
    onSaveAnnouncement: (enabled: Boolean, text: String) -> Unit,
    onMarkOrderSeen: (String) -> Unit,
    onMarkAllOrdersSeen: () -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    var selectedTab by remember {
        mutableStateOf(
            if (unseenOrdersCount > 0) AdminSectionTab.ORDERS else AdminSectionTab.PRODUCTS
        )
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = MaterialTheme.colorScheme.surface
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    ZenvyPandaLogoMark(
                        logoImageBase64 = storeConfig.logoImageBase64,
                        contentDescription = "${storeConfig.appName} logo",
                        modifier = Modifier.size(40.dp)
                    )
                    Spacer(modifier = Modifier.width(10.dp))
                    Text(
                        text = "Admin Panel",
                        style = MaterialTheme.typography.headlineMedium,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }
                TextButton(
                    onClick = onLogout,
                    modifier = Modifier.testTag("admin_logout_button")
                ) {
                    Text("Log Out")
                }
            }

            // Horizontal Scrollable Full Control Tabs
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                AdminSectionTab.entries.forEach { tab ->
                    val selected = tab == selectedTab
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceContainerLow,
                        border = BorderStroke(
                            1.dp,
                            if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline
                        ),
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .clip(RoundedCornerShape(50))
                            .clickable { selectedTab = tab }
                            .testTag("admin_tab_${tab.name.lowercase()}")
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            val labelText = if (tab == AdminSectionTab.ORDERS) {
                                "Orders (${adminOrders.size})"
                            } else {
                                tab.label
                            }
                            Text(
                                text = labelText,
                                style = MaterialTheme.typography.labelLarge,
                                color = if (selected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface
                            )
                            if (tab == AdminSectionTab.ORDERS && unseenOrdersCount > 0) {
                                Spacer(modifier = Modifier.width(6.dp))
                                Surface(
                                    shape = CircleShape,
                                    color = Color(0xFFD32F2F)
                                ) {
                                    Text(
                                        text = unseenOrdersCount.toString(),
                                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                        color = Color.White,
                                        modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }

            HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.7f))

            when (selectedTab) {
                AdminSectionTab.ORDERS -> {
                    AdminOrdersSection(
                        adminOrders = adminOrders,
                        unseenOrdersCount = unseenOrdersCount,
                        onMarkOrderSeen = onMarkOrderSeen,
                        onMarkAllOrdersSeen = onMarkAllOrdersSeen
                    )
                }
                AdminSectionTab.PRODUCTS -> {
                    AdminProductsEditorSection(
                        isSubmitting = isSubmitting,
                        categories = storeConfig.categories,
                        firestoreProducts = firestoreProducts,
                        sampleProducts = sampleProducts,
                        onSaveProduct = onSaveProduct,
                        onDeleteFirestoreProduct = onDeleteFirestoreProduct,
                        onDeleteSampleProduct = onDeleteSampleProduct
                    )
                }
                AdminSectionTab.BANNER -> {
                    AdminBannerEditorSection(
                        config = storeConfig,
                        isSubmitting = isSubmitting,
                        onSaveBanner = onSaveBanner
                    )
                }
                AdminSectionTab.BRAND -> {
                    AdminBrandEditorSection(
                        config = storeConfig,
                        isSubmitting = isSubmitting,
                        onSaveBrand = onSaveBrand
                    )
                }
                AdminSectionTab.WELCOME -> {
                    AdminWelcomeEditorSection(
                        config = storeConfig,
                        isSubmitting = isSubmitting,
                        onSaveWelcome = onSaveWelcome
                    )
                }
                AdminSectionTab.CATEGORIES -> {
                    AdminCategoriesEditorSection(
                        categories = storeConfig.categories,
                        isSubmitting = isSubmitting,
                        onSaveCategory = onSaveCategory,
                        onDeleteCategory = onDeleteCategory
                    )
                }
                AdminSectionTab.DELIVERY -> {
                    AdminDeliveryEditorSection(
                        config = storeConfig,
                        isSubmitting = isSubmitting,
                        onSaveDelivery = onSaveDelivery
                    )
                }
                AdminSectionTab.ANNOUNCEMENT -> {
                    AdminAnnouncementEditorSection(
                        config = storeConfig,
                        isSubmitting = isSubmitting,
                        onSaveAnnouncement = onSaveAnnouncement
                    )
                }
            }

            OutlinedButton(
                onClick = onDismiss,
                shape = RoundedCornerShape(50),
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Close Panel")
            }

            Spacer(modifier = Modifier.height(14.dp))
        }
    }
}

@Composable
private fun AdminOrdersSection(
    adminOrders: List<FirestoreOrder>,
    unseenOrdersCount: Int,
    onMarkOrderSeen: (String) -> Unit,
    onMarkAllOrdersSeen: () -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Customer Orders (${adminOrders.size})",
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface
            )
            if (unseenOrdersCount > 0) {
                TextButton(
                    onClick = onMarkAllOrdersSeen,
                    modifier = Modifier.testTag("admin_mark_all_orders_seen")
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Check,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Mark All Seen")
                }
            }
        }

        if (adminOrders.isEmpty()) {
            Surface(
                shape = MaterialTheme.shapes.medium,
                color = MaterialTheme.colorScheme.surfaceContainerLow,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    CutePandaAnimation(
                        isRunning = false,
                        modifier = Modifier.size(76.dp)
                    )
                    Text(
                        text = "No customer orders yet",
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = "Customer orders placed in the app will appear here privately for Admin review.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        } else {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                adminOrders.forEach { order ->
                    AdminCustomerOrderCard(
                        order = order,
                        onMarkSeen = { onMarkOrderSeen(order.id) }
                    )
                }
            }
        }
    }
}

@Composable
private fun AdminCustomerOrderCard(
    order: FirestoreOrder,
    onMarkSeen: () -> Unit
) {
    val displayItems = remember(order) {
        if (order.items.isNotEmpty()) {
            order.items
        } else {
            listOf(
                FirestoreOrderItem(
                    productId = order.id,
                    productName = order.productName,
                    image = order.image,
                    size = order.size,
                    colorName = "",
                    quantity = order.quantity,
                    price = order.price
                )
            )
        }
    }

    Surface(
        shape = MaterialTheme.shapes.medium,
        color = if (!order.seenByAdmin) {
            Color(0xFFFFF5F5)
        } else {
            MaterialTheme.colorScheme.surfaceContainerLow
        },
        border = BorderStroke(
            width = if (!order.seenByAdmin) 1.5.dp else 1.dp,
            color = if (!order.seenByAdmin) Color(0xFFD32F2F).copy(alpha = 0.55f) else MaterialTheme.colorScheme.outline
        ),
        modifier = Modifier
            .fillMaxWidth()
            .clip(MaterialTheme.shapes.medium)
            .clickable(enabled = !order.seenByAdmin) { onMarkSeen() }
            .testTag("admin_order_card_${order.id}")
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    if (!order.seenByAdmin) {
                        Surface(
                            shape = CircleShape,
                            color = Color(0xFFD32F2F),
                            modifier = Modifier.testTag("admin_order_new_badge_${order.id}")
                        ) {
                            Text(
                                text = "New",
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                color = Color.White,
                                modifier = Modifier.padding(horizontal = 9.dp, vertical = 3.dp)
                            )
                        }
                    }
                    Text(
                        text = order.orderNumber.ifBlank { "#${order.id.take(6).uppercase()}" },
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }

                Surface(
                    shape = RoundedCornerShape(50),
                    color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.6f)
                ) {
                    Text(
                        text = order.status,
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                        color = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                    )
                }
            }

            if (order.date.isNotBlank()) {
                Text(
                    text = order.date,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.6f))

            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(
                    text = order.customerName,
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
                    color = MaterialTheme.colorScheme.onSurface
                )
                if (order.phone.isNotBlank()) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Outlined.Phone,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(15.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = order.phone,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                }
                if (order.address.isNotBlank()) {
                    Row(verticalAlignment = Alignment.Top) {
                        Icon(
                            imageVector = Icons.Outlined.LocationOn,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier
                                .padding(top = 2.dp)
                                .size(15.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = order.address,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }

            HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.6f))

            displayItems.forEach { item ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(54.dp)
                            .clip(MaterialTheme.shapes.small)
                            .background(MaterialTheme.colorScheme.surface),
                        contentAlignment = Alignment.Center
                    ) {
                        if (item.image.isNotBlank()) {
                            FastCachedBase64Image(
                                dataUrl = item.image,
                                contentDescription = item.productName,
                                maxWidthPx = 160,
                                contentScale = ContentScale.Crop,
                                modifier = Modifier.fillMaxSize(),
                                fallbackContent = {
                                    Icon(
                                        imageVector = Icons.Outlined.Image,
                                        contentDescription = item.productName,
                                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                        modifier = Modifier.size(22.dp)
                                    )
                                }
                            )
                        } else {
                            Icon(
                                imageVector = Icons.Outlined.Image,
                                contentDescription = item.productName,
                                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.size(22.dp)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.width(10.dp))

                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = item.productName,
                            style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold),
                            color = MaterialTheme.colorScheme.onSurface,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = "Size ${item.size.ifBlank { "M" }} · Qty ${item.quantity} · ${formatInr(item.price)}",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }

            HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.6f))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Total: ${formatInr(order.total)}",
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                    color = MaterialTheme.colorScheme.primary
                )

                if (!order.seenByAdmin) {
                    OutlinedButton(
                        onClick = onMarkSeen,
                        shape = RoundedCornerShape(50),
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                        modifier = Modifier.testTag("admin_mark_order_seen_${order.id}")
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Check,
                            contentDescription = null,
                            modifier = Modifier.size(15.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Mark Seen", style = MaterialTheme.typography.labelMedium)
                    }
                }
            }
        }
    }
}
