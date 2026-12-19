package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.Image
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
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
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.model.CustomerOrder
import com.example.data.model.CustomerOrderItem
import com.example.data.model.formatEstimatedDeliveryDate
import com.example.data.model.formatInr
import com.example.ui.components.CutePandaAnimation
import com.example.ui.components.EditorialMasthead
import com.example.ui.components.FastCachedBase64Image
import com.example.ui.components.FastCachedDrawableImage
import com.example.ui.viewmodel.StorefrontUiState
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

private val RETURN_REASONS = listOf(
    "Wrong size",
    "Damaged product",
    "Wrong product",
    "Quality issue",
    "Other"
)

@Composable
fun OrdersScreen(
    uiState: StorefrontUiState,
    onSearchClick: () -> Unit,
    onBagClick: () -> Unit,
    onSecretAdminTrigger: () -> Unit,
    onBrowseCollectionsClick: () -> Unit,
    onOrderItemClick: (CustomerOrderItem) -> Unit,
    onCancelOrder: (CustomerOrder) -> Unit,
    onReturnOrder: (CustomerOrder, String) -> Unit,
    onExchangeOrder: (CustomerOrder, String, String) -> Unit,
    modifier: Modifier = Modifier
) {
    var pendingCancelOrder by remember { mutableStateOf<CustomerOrder?>(null) }
    var pendingReturnOrder by remember { mutableStateOf<CustomerOrder?>(null) }
    var pendingExchangeOrder by remember { mutableStateOf<CustomerOrder?>(null) }

    Column(modifier = modifier.fillMaxSize()) {
        EditorialMasthead(
            bagCount = uiState.bagItemCount,
            onSearchClick = onSearchClick,
            onBagClick = onBagClick,
            onLogoSecretAdminTrigger = onSecretAdminTrigger,
            appName = uiState.storeConfig.appName,
            brandSubtitle = uiState.storeConfig.brandSubtitle,
            logoImageBase64 = uiState.storeConfig.logoImageBase64
        )

        if (uiState.orders.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(32.dp),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    CutePandaAnimation(
                        isRunning = false,
                        modifier = Modifier
                            .size(104.dp)
                            .testTag("empty_orders_panda")
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    Text(
                        text = stringResource(R.string.empty_orders_title),
                        style = MaterialTheme.typography.headlineMedium,
                        color = MaterialTheme.colorScheme.onBackground,
                        textAlign = TextAlign.Center
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = stringResource(R.string.empty_orders_subtitle),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = TextAlign.Center
                    )
                    Spacer(modifier = Modifier.height(22.dp))
                    Button(
                        onClick = onBrowseCollectionsClick,
                        shape = RoundedCornerShape(50),
                        contentPadding = PaddingValues(horizontal = 24.dp, vertical = 12.dp),
                        modifier = Modifier.testTag("orders_explore_button")
                    ) {
                        Text("Explore Collections")
                    }
                }
            }
        } else {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                item {
                    Column(modifier = Modifier.padding(horizontal = 4.dp, vertical = 4.dp)) {
                        Text(
                            text = "ORDER HISTORY",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.secondary
                        )
                        Text(
                            text = "My Orders (${uiState.orders.size})",
                            style = MaterialTheme.typography.headlineLarge,
                            color = MaterialTheme.colorScheme.onBackground
                        )
                    }
                }

                items(uiState.orders, key = { it.orderNumber }) { order ->
                    OrderHistoryCard(
                        order = order,
                        onOrderItemClick = onOrderItemClick,
                        onCancelClick = { pendingCancelOrder = order },
                        onReturnClick = { pendingReturnOrder = order },
                        onExchangeClick = { pendingExchangeOrder = order }
                    )
                }
            }
        }
    }

    val cancelTarget = pendingCancelOrder
    if (cancelTarget != null) {
        AlertDialog(
            onDismissRequest = { pendingCancelOrder = null },
            containerColor = MaterialTheme.colorScheme.surface,
            title = { Text("Cancel Order") },
            text = { Text("Cancel this order?") },
            confirmButton = {
                Button(
                    onClick = {
                        pendingCancelOrder = null
                        onCancelOrder(cancelTarget)
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error),
                    modifier = Modifier.testTag("confirm_cancel_order_button")
                ) {
                    Text("Cancel Order")
                }
            },
            dismissButton = {
                TextButton(onClick = { pendingCancelOrder = null }) {
                    Text("Keep Order")
                }
            }
        )
    }

    val returnTarget = pendingReturnOrder
    if (returnTarget != null) {
        ReturnRequestDialog(
            order = returnTarget,
            onDismiss = { pendingReturnOrder = null },
            onSubmit = { reason ->
                pendingReturnOrder = null
                onReturnOrder(returnTarget, reason)
            }
        )
    }

    val exchangeTarget = pendingExchangeOrder
    if (exchangeTarget != null) {
        ExchangeRequestDialog(
            order = exchangeTarget,
            onDismiss = { pendingExchangeOrder = null },
            onSubmit = { newSize, reason ->
                pendingExchangeOrder = null
                onExchangeOrder(exchangeTarget, newSize, reason)
            }
        )
    }
}

@Composable
private fun OrderHistoryCard(
    order: CustomerOrder,
    onOrderItemClick: (CustomerOrderItem) -> Unit,
    onCancelClick: () -> Unit,
    onReturnClick: () -> Unit,
    onExchangeClick: () -> Unit
) {
    val formattedDate = remember(order.orderedAtMillis) {
        SimpleDateFormat("dd MMM yyyy, hh:mm a", Locale.ENGLISH)
            .format(Date(order.orderedAtMillis))
    }
    val estimatedDeliveryDate = remember(order.orderedAtMillis) {
        formatEstimatedDeliveryDate(
            baseTimeMillis = if (order.orderedAtMillis > 0L) order.orderedAtMillis else System.currentTimeMillis()
        )
    }

    val canCancel = remember(order.status) { order.canCancel() }
    val canReturnOrExchange = remember(order.status, order.deliveredAtMillis, order.orderedAtMillis) {
        order.canReturnOrExchange()
    }
    val statusColor = when {
        order.status.equals("Cancelled", ignoreCase = true) -> MaterialTheme.colorScheme.error
        order.status.contains("Requested", ignoreCase = true) -> Color(0xFFB45309)
        order.status.equals("Delivered", ignoreCase = true) -> Color(0xFF15803D)
        else -> MaterialTheme.colorScheme.primary
    }

    Surface(
        shape = MaterialTheme.shapes.medium,
        color = MaterialTheme.colorScheme.surfaceContainerLowest,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("order_card_${order.orderNumber}")
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text(
                        text = "Order ${order.orderNumber}",
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold),
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = formattedDate,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Text(
                        text = estimatedDeliveryDate,
                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                        color = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.testTag("order_delivery_date_${order.orderNumber}")
                    )
                }

                Surface(
                    shape = RoundedCornerShape(50),
                    color = statusColor.copy(alpha = 0.1f),
                    border = BorderStroke(1.dp, statusColor.copy(alpha = 0.4f))
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.CheckCircle,
                            contentDescription = null,
                            tint = statusColor,
                            modifier = Modifier.size(14.dp)
                        )
                        Text(
                            text = order.status,
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                            color = statusColor
                        )
                    }
                }
            }

            HorizontalDivider(color = MaterialTheme.colorScheme.outline)

            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                order.items.forEach { item ->
                    OrderLineItemRow(
                        item = item,
                        onClick = { onOrderItemClick(item) }
                    )
                }
            }

            if (order.requestType.isNotBlank() || order.requestReason.isNotBlank()) {
                Surface(
                    shape = MaterialTheme.shapes.small,
                    color = MaterialTheme.colorScheme.surfaceContainerLow,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(10.dp),
                        verticalArrangement = Arrangement.spacedBy(2.dp)
                    ) {
                        if (order.exchangeSize.isNotBlank()) {
                            Text(
                                text = "Requested New Size: ${order.exchangeSize}",
                                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }
                        if (order.requestReason.isNotBlank()) {
                            Text(
                                text = "Reason: ${order.requestReason}",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }

            HorizontalDivider(color = MaterialTheme.colorScheme.outline)

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "${order.paymentMethodTitle} · ${order.paymentStatus}",
                        style = MaterialTheme.typography.labelMedium,
                        color = if (order.paymentStatus.equals("Paid", ignoreCase = true)) {
                            Color(0xFF15803D)
                        } else {
                            MaterialTheme.colorScheme.onSurfaceVariant
                        }
                    )
                    Text(
                        text = "${order.itemCount} item${if (order.itemCount == 1) "" else "s"} · ${order.customerName}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Text(
                    text = formatInr(order.totalPayableInr),
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                    color = MaterialTheme.colorScheme.primary
                )
            }

            if (canCancel) {
                OutlinedButton(
                    onClick = onCancelClick,
                    shape = RoundedCornerShape(50),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.error),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = MaterialTheme.colorScheme.error),
                    contentPadding = PaddingValues(vertical = 10.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("cancel_order_${order.orderNumber}")
                ) {
                    Text("Cancel Order", style = MaterialTheme.typography.labelLarge)
                }
            } else if (canReturnOrExchange) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    OutlinedButton(
                        onClick = onReturnClick,
                        shape = RoundedCornerShape(50),
                        contentPadding = PaddingValues(vertical = 10.dp),
                        modifier = Modifier
                            .weight(1f)
                            .testTag("return_order_${order.orderNumber}")
                    ) {
                        Text("Return", style = MaterialTheme.typography.labelLarge)
                    }
                    Button(
                        onClick = onExchangeClick,
                        shape = RoundedCornerShape(50),
                        contentPadding = PaddingValues(vertical = 10.dp),
                        modifier = Modifier
                            .weight(1f)
                            .testTag("exchange_order_${order.orderNumber}")
                    ) {
                        Text("Exchange", style = MaterialTheme.typography.labelLarge)
                    }
                }
            }
        }
    }
}

@Composable
private fun ReturnRequestDialog(
    order: CustomerOrder,
    onDismiss: () -> Unit,
    onSubmit: (String) -> Unit
) {
    var selectedReason by remember { mutableStateOf(RETURN_REASONS.first()) }
    var otherDetails by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = MaterialTheme.colorScheme.surface,
        title = { Text("Return Order ${order.orderNumber}") },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Text(
                    text = "Please select a reason for return:",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                RETURN_REASONS.forEach { reason ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(MaterialTheme.shapes.small)
                            .clickable { selectedReason = reason }
                            .padding(vertical = 2.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        RadioButton(
                            selected = selectedReason == reason,
                            onClick = { selectedReason = reason }
                        )
                        Text(
                            text = reason,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                }
                if (selectedReason == "Other") {
                    OutlinedTextField(
                        value = otherDetails,
                        onValueChange = { otherDetails = it },
                        label = { Text("Describe reason") },
                        singleLine = false,
                        maxLines = 3,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val finalReason = if (selectedReason == "Other" && otherDetails.isNotBlank()) {
                        "Other: ${otherDetails.trim()}"
                    } else {
                        selectedReason
                    }
                    onSubmit(finalReason)
                },
                modifier = Modifier.testTag("submit_return_button")
            ) {
                Text("Submit Return")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel")
            }
        }
    )
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun ExchangeRequestDialog(
    order: CustomerOrder,
    onDismiss: () -> Unit,
    onSubmit: (newSize: String, reason: String) -> Unit
) {
    var selectedNewSize by remember { mutableStateOf("L") }
    var selectedReason by remember { mutableStateOf(RETURN_REASONS.first()) }
    var otherDetails by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = MaterialTheme.colorScheme.surface,
        title = { Text("Exchange Order ${order.orderNumber}") },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(
                    text = "Select New Size",
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.onSurface
                )
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    listOf("XS", "S", "M", "L", "XL").forEach { sizeOption ->
                        val active = sizeOption == selectedNewSize
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = if (active) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceContainerLow,
                            border = BorderStroke(
                                1.dp,
                                if (active) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline
                            ),
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .clip(RoundedCornerShape(10.dp))
                                .clickable { selectedNewSize = sizeOption }
                        ) {
                            Text(
                                text = sizeOption,
                                style = MaterialTheme.typography.labelLarge,
                                color = if (active) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface,
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp)
                            )
                        }
                    }
                }

                Text(
                    text = "Select Reason",
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    RETURN_REASONS.forEach { reason ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(MaterialTheme.shapes.small)
                                .clickable { selectedReason = reason }
                                .padding(vertical = 2.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            RadioButton(
                                selected = selectedReason == reason,
                                onClick = { selectedReason = reason }
                            )
                            Text(
                                text = reason,
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }
                }
                if (selectedReason == "Other") {
                    OutlinedTextField(
                        value = otherDetails,
                        onValueChange = { otherDetails = it },
                        label = { Text("Describe reason") },
                        singleLine = false,
                        maxLines = 3,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val finalReason = if (selectedReason == "Other" && otherDetails.isNotBlank()) {
                        "Other: ${otherDetails.trim()}"
                    } else {
                        selectedReason
                    }
                    onSubmit(selectedNewSize, finalReason)
                },
                modifier = Modifier.testTag("submit_exchange_button")
            ) {
                Text("Submit Exchange")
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
private fun OrderLineItemRow(
    item: CustomerOrderItem,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(MaterialTheme.shapes.small)
            .clickable { onClick() }
            .padding(vertical = 2.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .width(64.dp)
                .height(82.dp)
                .clip(MaterialTheme.shapes.small)
                .background(MaterialTheme.colorScheme.surfaceContainerLow),
            contentAlignment = Alignment.Center
        ) {
            when {
                item.imageRes != null -> {
                    FastCachedDrawableImage(
                        drawableResId = item.imageRes,
                        contentDescription = item.title,
                        maxWidthPx = 180,
                        contentScale = ContentScale.Crop,
                        alignment = Alignment.TopCenter,
                        modifier = Modifier.fillMaxSize()
                    )
                }
                !item.imageBase64.isNullOrBlank() -> {
                    FastCachedBase64Image(
                        dataUrl = item.imageBase64,
                        contentDescription = item.title,
                        maxWidthPx = 180,
                        contentScale = ContentScale.Crop,
                        alignment = Alignment.TopCenter,
                        modifier = Modifier.fillMaxSize(),
                        fallbackContent = {
                            Icon(
                                imageVector = Icons.Outlined.Image,
                                contentDescription = item.title,
                                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.size(24.dp)
                            )
                        }
                    )
                }
                else -> {
                    Icon(
                        imageVector = Icons.Outlined.Image,
                        contentDescription = item.title,
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(24.dp)
                    )
                }
            }
        }

        Spacer(modifier = Modifier.width(12.dp))

        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = item.title,
                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
            Spacer(modifier = Modifier.height(3.dp))
            val orderMeta = buildString {
                if (item.colorName.isNotBlank()) {
                    append("Colour: ${item.colorName} · ")
                }
                append("Size ${item.size} · Qty ${item.quantity}")
            }
            Text(
                text = orderMeta,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(modifier = Modifier.height(3.dp))
            Text(
                text = formatInr(item.priceInr * item.quantity),
                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                color = MaterialTheme.colorScheme.onSurface
            )
        }
    }
}
