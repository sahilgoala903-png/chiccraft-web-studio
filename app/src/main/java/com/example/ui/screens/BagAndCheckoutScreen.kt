package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.foundation.background
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.CreditCard
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.Image
import androidx.compose.material.icons.outlined.LocalShipping
import androidx.compose.material.icons.outlined.Payments
import androidx.compose.material.icons.outlined.Remove
import androidx.compose.material.icons.outlined.ShoppingBag
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.model.BagLineItem
import com.example.data.model.FashionProduct
import com.example.data.model.formatInr
import com.example.ui.components.CutePandaAnimation
import com.example.ui.components.EditorialMasthead
import com.example.ui.components.FastCachedBase64Image
import com.example.ui.components.FastCachedDrawableImage
import com.example.ui.viewmodel.DeliveryTier
import com.example.ui.viewmodel.OrderConfirmation
import com.example.ui.viewmodel.PaymentMethod
import com.example.ui.viewmodel.StorefrontUiState

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BagAndCheckoutScreen(
    uiState: StorefrontUiState,
    autoOpenCheckout: Boolean = false,
    onAutoOpenCheckoutConsumed: () -> Unit = {},
    onSearchClick: () -> Unit,
    onSecretAdminTrigger: () -> Unit,
    onBrowseCollectionsClick: () -> Unit,
    onViewOrdersClick: () -> Unit = {},
    onProductClick: (FashionProduct) -> Unit,
    onFirestoreProductClick: (String) -> Unit = {},
    onIncrementItem: (BagLineItem) -> Unit,
    onDecrementItem: (BagLineItem) -> Unit,
    onRemoveItem: (Long) -> Unit,
    onPromoInputChange: (String) -> Unit,
    onApplyPromo: () -> Boolean,
    onClearPromo: () -> Unit,
    onSelectDeliveryTier: (DeliveryTier) -> Unit,
    onSelectPaymentMethod: (PaymentMethod) -> Unit,
    onPlaceOrder: (customerName: String, phone: String, address: String) -> Unit,
    onDismissConfirmation: () -> Unit,
    modifier: Modifier = Modifier
) {
    var showCheckoutSheet by remember { mutableStateOf(false) }
    var promoFeedback by remember { mutableStateOf<String?>(null) }

    LaunchedEffect(autoOpenCheckout, uiState.bagItems.isNotEmpty()) {
        if (autoOpenCheckout && uiState.bagItems.isNotEmpty()) {
            showCheckoutSheet = true
            onAutoOpenCheckoutConsumed()
        }
    }

    Column(modifier = modifier.fillMaxSize()) {
        EditorialMasthead(
            bagCount = uiState.bagItemCount,
            onSearchClick = onSearchClick,
            onBagClick = {},
            onLogoSecretAdminTrigger = onSecretAdminTrigger,
            appName = uiState.storeConfig.appName,
            brandSubtitle = uiState.storeConfig.brandSubtitle,
            logoImageBase64 = uiState.storeConfig.logoImageBase64
        )

        val confirmation = uiState.lastOrderConfirmation
        if (confirmation != null) {
            OrderConfirmationView(
                appName = uiState.storeConfig.appName,
                confirmation = confirmation,
                onViewOrders = {
                    onDismissConfirmation()
                    onViewOrdersClick()
                },
                onContinueShopping = {
                    onDismissConfirmation()
                    onBrowseCollectionsClick()
                }
            )
        } else if (uiState.bagItems.isEmpty()) {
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
                            .testTag("empty_bag_panda")
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    Text(
                        text = stringResource(R.string.empty_bag_title),
                        style = MaterialTheme.typography.headlineMedium,
                        color = MaterialTheme.colorScheme.onBackground,
                        textAlign = TextAlign.Center
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = stringResource(R.string.empty_bag_subtitle),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = TextAlign.Center
                    )
                    Spacer(modifier = Modifier.height(22.dp))
                    Button(
                        onClick = onBrowseCollectionsClick,
                        shape = RoundedCornerShape(50),
                        contentPadding = PaddingValues(horizontal = 24.dp, vertical = 12.dp),
                        modifier = Modifier.testTag("bag_explore_button")
                    ) {
                        Text("Explore Collections")
                    }
                }
            }
        } else {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                item {
                    FreeShippingMeter(
                        isFree = uiState.standardShippingFeeInr == 0,
                        standardFeeInr = uiState.standardShippingFeeInr,
                        deliveryDaysText = uiState.standardDeliveryEta
                    )
                }

                items(uiState.bagItems, key = { it.entityId }) { item ->
                    val sample = item.sampleProduct
                    val canOpenRemote = sample == null && item.productId.startsWith("firestore_")
                    BagItemCard(
                        item = item,
                        canOpenDetail = sample != null || canOpenRemote,
                        onProductClick = {
                            if (sample != null) {
                                onProductClick(sample)
                            } else if (canOpenRemote) {
                                onFirestoreProductClick(item.productId.removePrefix("firestore_"))
                            }
                        },
                        onIncrement = { onIncrementItem(item) },
                        onDecrement = { onDecrementItem(item) },
                        onRemove = { onRemoveItem(item.entityId) }
                    )
                }

                // Promo Code Card
                item {
                    Surface(
                        shape = MaterialTheme.shapes.medium,
                        color = MaterialTheme.colorScheme.surfaceContainerLowest,
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Text(
                                text = "ATELIER PRIVILEGE CODE",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.secondary
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                OutlinedTextField(
                                    value = uiState.promoCodeInput,
                                    onValueChange = {
                                        onPromoInputChange(it)
                                        promoFeedback = null
                                    },
                                    placeholder = { Text("Try ZENVY15") },
                                    singleLine = true,
                                    enabled = !uiState.promoApplied,
                                    shape = RoundedCornerShape(10.dp),
                                    modifier = Modifier
                                        .weight(1f)
                                        .testTag("promo_code_input")
                                )
                                if (uiState.promoApplied) {
                                    OutlinedButton(
                                        onClick = {
                                            onClearPromo()
                                            promoFeedback = null
                                        },
                                        shape = RoundedCornerShape(50),
                                        modifier = Modifier.testTag("promo_remove_button")
                                    ) {
                                        Text("Remove")
                                    }
                                } else {
                                    Button(
                                        onClick = {
                                            val success = onApplyPromo()
                                            promoFeedback = if (success) {
                                                "15% Zenvy privilege applied."
                                            } else {
                                                "Code not recognized. Try ZENVY15."
                                            }
                                        },
                                        shape = RoundedCornerShape(50),
                                        modifier = Modifier.testTag("promo_apply_button")
                                    ) {
                                        Text("Apply")
                                    }
                                }
                            }
                            if (promoFeedback != null || uiState.promoApplied) {
                                Spacer(modifier = Modifier.height(6.dp))
                                Text(
                                    text = if (uiState.promoApplied) "ZENVY15 active (−15% off pieces)" else promoFeedback.orEmpty(),
                                    style = MaterialTheme.typography.bodySmall,
                                    color = if (uiState.promoApplied) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.tertiary
                                )
                            }
                        }
                    }
                }

                // Order Summary Card
                item {
                    Surface(
                        shape = MaterialTheme.shapes.medium,
                        color = MaterialTheme.colorScheme.surfaceContainerLowest,
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(18.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Text(
                                text = "Order Summary",
                                style = MaterialTheme.typography.headlineSmall,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            SummaryRow("Subtotal (${uiState.bagItemCount} items)", formatInr(uiState.subtotalInr))
                            if (uiState.discountInr > 0) {
                                SummaryRow("Atelier Privilege (15%)", "−${formatInr(uiState.discountInr)}")
                            }
                            SummaryRow(
                                label = "Shipping (${uiState.deliveryTier.title})",
                                value = if (uiState.shippingFeeInr == 0) "Free" else formatInr(uiState.shippingFeeInr)
                            )
                            SummaryRow(
                                label = "Payment Option",
                                value = uiState.paymentMethod.title
                            )
                            HorizontalDivider(color = MaterialTheme.colorScheme.outline)
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(
                                    text = "Estimated Total",
                                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Text(
                                    text = formatInr(uiState.totalInr),
                                    style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                                    color = MaterialTheme.colorScheme.primary
                                )
                            }

                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.padding(top = 2.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Outlined.Payments,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.secondary,
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = "Cash on Delivery & UPI/Card accepted at checkout",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }

                            Spacer(modifier = Modifier.height(4.dp))

                            Button(
                                onClick = { showCheckoutSheet = true },
                                shape = RoundedCornerShape(50),
                                contentPadding = PaddingValues(vertical = 15.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("proceed_checkout_button")
                            ) {
                                Text(
                                    text = "${stringResource(R.string.action_checkout)} · ${formatInr(uiState.totalInr)}",
                                    style = MaterialTheme.typography.labelLarge
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    if (showCheckoutSheet) {
        val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
        var fullName by remember { mutableStateOf("") }
        var phone by remember { mutableStateOf("") }
        var street by remember { mutableStateOf("") }
        var cityAndPin by remember { mutableStateOf("") }
        var formError by remember { mutableStateOf<String?>(null) }

        ModalBottomSheet(
            onDismissRequest = { showCheckoutSheet = false },
            sheetState = sheetState,
            containerColor = MaterialTheme.colorScheme.surface
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 20.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(
                    text = "Atelier Express Checkout",
                    style = MaterialTheme.typography.headlineMedium,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = "Complimentary gift boxing & handwritten Zenvy card included across India.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                OutlinedTextField(
                    value = fullName,
                    onValueChange = { fullName = it; formError = null },
                    label = { Text("Recipient Full Name") },
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("checkout_name_input")
                )
                OutlinedTextField(
                    value = phone,
                    onValueChange = { phone = it; formError = null },
                    label = { Text("Phone Number") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("checkout_phone_input")
                )
                OutlinedTextField(
                    value = street,
                    onValueChange = { street = it; formError = null },
                    label = { Text("House / Flat, Street & Landmark") },
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("checkout_street_input")
                )
                OutlinedTextField(
                    value = cityAndPin,
                    onValueChange = { cityAndPin = it; formError = null },
                    label = { Text("City, State & PIN Code") },
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("checkout_city_input")
                )

                Text(
                    text = "Delivery Method",
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
                    color = MaterialTheme.colorScheme.onSurface
                )

                DeliveryTier.entries.forEach { tier ->
                    val selected = tier == uiState.deliveryTier
                    val resolvedEta = if (tier == DeliveryTier.COMPLIMENTARY) {
                        uiState.standardDeliveryEta
                    } else {
                        tier.eta
                    }
                    val resolvedFeeText = if (tier == DeliveryTier.COMPLIMENTARY) {
                        if (uiState.standardShippingFeeInr == 0) "Free" else formatInr(uiState.standardShippingFeeInr)
                    } else {
                        formatInr(tier.feeInr)
                    }
                    Surface(
                        shape = MaterialTheme.shapes.small,
                        color = if (selected) MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f) else MaterialTheme.colorScheme.surfaceContainerLowest,
                        border = BorderStroke(
                            1.dp,
                            if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { onSelectDeliveryTier(tier) }
                            .testTag("delivery_tier_${tier.name.lowercase()}")
                    ) {
                        Row(
                            modifier = Modifier.padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            RadioButton(
                                selected = selected,
                                onClick = { onSelectDeliveryTier(tier) }
                            )
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = tier.title,
                                    style = MaterialTheme.typography.titleSmall,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Text(
                                    text = resolvedEta,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            Text(
                                text = resolvedFeeText,
                                style = MaterialTheme.typography.labelLarge,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                    }
                }

                Text(
                    text = "Payment Method",
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
                    color = MaterialTheme.colorScheme.onSurface
                )

                PaymentMethod.entries.forEach { method ->
                    val selected = method == uiState.paymentMethod
                    Surface(
                        shape = MaterialTheme.shapes.small,
                        color = if (selected) MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f) else MaterialTheme.colorScheme.surfaceContainerLowest,
                        border = BorderStroke(
                            1.dp,
                            if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { onSelectPaymentMethod(method) }
                            .testTag("payment_method_${method.name.lowercase()}")
                    ) {
                        Row(
                            modifier = Modifier.padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            RadioButton(
                                selected = selected,
                                onClick = { onSelectPaymentMethod(method) }
                            )
                            Icon(
                                imageVector = if (method == PaymentMethod.CASH_ON_DELIVERY) {
                                    Icons.Outlined.Payments
                                } else {
                                    Icons.Outlined.CreditCard
                                },
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier
                                    .padding(end = 10.dp)
                                    .size(20.dp)
                            )
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = method.title,
                                    style = MaterialTheme.typography.titleSmall,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Text(
                                    text = method.subtitle,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }

                if (uiState.paymentMethod == PaymentMethod.CASH_ON_DELIVERY) {
                    Surface(
                        shape = MaterialTheme.shapes.small,
                        color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.6f),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = "Cash on Delivery selected — please keep ${formatInr(uiState.totalInr)} ready (cash or UPI scan) when our courier arrives.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSecondaryContainer,
                            modifier = Modifier.padding(12.dp)
                        )
                    }
                }

                if (formError != null) {
                    Text(
                        text = formError.orEmpty(),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.error
                    )
                }

                Button(
                    onClick = {
                        if (fullName.isBlank() || phone.isBlank() || street.isBlank() || cityAndPin.isBlank()) {
                            formError = "Please enter your name, phone number, street address, and PIN code to confirm."
                        } else {
                            showCheckoutSheet = false
                            val fullAddress = "${street.trim()}, ${cityAndPin.trim()}"
                            onPlaceOrder(fullName.trim(), phone.trim(), fullAddress)
                        }
                    },
                    shape = RoundedCornerShape(50),
                    contentPadding = PaddingValues(vertical = 15.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("confirm_order_button")
                ) {
                    val actionLabel = if (uiState.paymentMethod == PaymentMethod.CASH_ON_DELIVERY) {
                        "Place COD Order · ${formatInr(uiState.totalInr)}"
                    } else {
                        "${stringResource(R.string.action_place_order)} · ${formatInr(uiState.totalInr)}"
                    }
                    Text(actionLabel)
                }

                TextButton(
                    onClick = { showCheckoutSheet = false },
                    modifier = Modifier.align(Alignment.CenterHorizontally)
                ) {
                    Text("Return to Bag")
                }

                Spacer(modifier = Modifier.height(16.dp))
            }
        }
    }
}

@Composable
private fun FreeShippingMeter(
    isFree: Boolean,
    standardFeeInr: Int,
    deliveryDaysText: String
) {
    Surface(
        shape = MaterialTheme.shapes.medium,
        color = MaterialTheme.colorScheme.surfaceContainerLow,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Outlined.LocalShipping,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = if (isFree) {
                        "Free standard delivery on all products ($deliveryDaysText)"
                    } else {
                        "Standard delivery ${formatInr(standardFeeInr)} ($deliveryDaysText)"
                    },
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.onSurface
                )
            }
            Spacer(modifier = Modifier.height(8.dp))
            LinearProgressIndicator(
                progress = { 1f },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(6.dp)
                    .clip(RoundedCornerShape(50)),
                color = MaterialTheme.colorScheme.primary,
                trackColor = MaterialTheme.colorScheme.outline
            )
        }
    }
}

@Composable
private fun BagItemCard(
    item: BagLineItem,
    canOpenDetail: Boolean,
    onProductClick: () -> Unit,
    onIncrement: () -> Unit,
    onDecrement: () -> Unit,
    onRemove: () -> Unit
) {
    Surface(
        shape = MaterialTheme.shapes.medium,
        color = MaterialTheme.colorScheme.surfaceContainerLowest,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("bag_item_${item.entityId}")
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .width(84.dp)
                    .height(108.dp)
                    .clip(MaterialTheme.shapes.small)
                    .background(MaterialTheme.colorScheme.surfaceContainerLow)
                    .then(
                        if (canOpenDetail) {
                            Modifier.clickable { onProductClick() }
                        } else {
                            Modifier
                        }
                    ),
                contentAlignment = Alignment.Center
            ) {
                when {
                    item.imageRes != null -> {
                        FastCachedDrawableImage(
                            drawableResId = item.imageRes,
                            contentDescription = item.title,
                            maxWidthPx = 200,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize()
                        )
                    }
                    !item.imageBase64.isNullOrBlank() -> {
                        FastCachedBase64Image(
                            dataUrl = item.imageBase64,
                            contentDescription = item.title,
                            maxWidthPx = 200,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize(),
                            fallbackContent = {
                                Icon(
                                    imageVector = Icons.Outlined.Image,
                                    contentDescription = item.title,
                                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.size(28.dp)
                                )
                            }
                        )
                    }
                    else -> {
                        Icon(
                            imageVector = Icons.Outlined.Image,
                            contentDescription = item.title,
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(28.dp)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.width(12.dp))

            Column(modifier = Modifier.weight(1f)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.Top
                ) {
                    Text(
                        text = item.title,
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier
                            .weight(1f)
                            .then(
                                if (canOpenDetail) {
                                    Modifier.clickable { onProductClick() }
                                } else {
                                    Modifier
                                }
                            )
                    )
                    IconButton(
                        onClick = onRemove,
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .testTag("bag_remove_${item.entityId}")
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.DeleteOutline,
                            contentDescription = "Remove item",
                            tint = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                Text(
                    text = "${item.colorName} · Size ${item.size}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                Spacer(modifier = Modifier.height(10.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Surface(
                        shape = RoundedCornerShape(50),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                        color = MaterialTheme.colorScheme.surfaceContainerLow
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            IconButton(
                                onClick = onDecrement,
                                modifier = Modifier
                                    .size(40.dp)
                                    .minimumInteractiveComponentSize()
                                    .testTag("bag_dec_${item.entityId}")
                            ) {
                                Icon(
                                    imageVector = Icons.Outlined.Remove,
                                    contentDescription = "Decrease quantity",
                                    modifier = Modifier.size(16.dp)
                                )
                            }
                            Text(
                                text = item.quantity.toString(),
                                style = MaterialTheme.typography.labelLarge,
                                modifier = Modifier.padding(horizontal = 6.dp)
                            )
                            IconButton(
                                onClick = onIncrement,
                                modifier = Modifier
                                    .size(40.dp)
                                    .minimumInteractiveComponentSize()
                                    .testTag("bag_inc_${item.entityId}")
                            ) {
                                Icon(
                                    imageVector = Icons.Outlined.Add,
                                    contentDescription = "Increase quantity",
                                    modifier = Modifier.size(16.dp)
                                )
                            }
                        }
                    }

                    Text(
                        text = formatInr(item.lineTotalInr),
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }
            }
        }
    }
}

@Composable
private fun SummaryRow(label: String, value: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Text(
            text = value,
            style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold),
            color = MaterialTheme.colorScheme.onSurface
        )
    }
}

@Composable
private fun OrderConfirmationView(
    appName: String,
    confirmation: OrderConfirmation,
    onViewOrders: () -> Unit,
    onContinueShopping: () -> Unit
) {
    val resolvedName = appName.ifBlank { "Zenvy" }
    Box(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        contentAlignment = Alignment.Center
    ) {
        Surface(
            shape = MaterialTheme.shapes.large,
            color = MaterialTheme.colorScheme.surfaceContainerLowest,
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
            modifier = Modifier
                .fillMaxWidth()
                .testTag("order_confirmation_card")
        ) {
            Column(
                modifier = Modifier.padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                CutePandaAnimation(
                    isRunning = false,
                    modifier = Modifier.size(116.dp)
                )
                Surface(
                    shape = CircleShape,
                    color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.65f)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.CheckCircle,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(16.dp)
                        )
                        Text(
                            text = "Order Placed",
                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                }
                Text(
                    text = "Order Placed!",
                    style = MaterialTheme.typography.headlineLarge,
                    color = MaterialTheme.colorScheme.onSurface,
                    textAlign = TextAlign.Center
                )
                Text(
                    text = "Thank you, ${confirmation.customerName}. Your $resolvedName order ${confirmation.orderNumber} has been placed.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center
                )
                HorizontalDivider(color = MaterialTheme.colorScheme.outline)
                SummaryRow("Status", "Order Placed")
                SummaryRow("Pieces Reserved", "${confirmation.itemCount}")
                SummaryRow("Delivery", confirmation.deliveryLabel)
                SummaryRow("Payment", confirmation.paymentMethod.title)
                SummaryRow(
                    label = if (confirmation.paymentMethod == PaymentMethod.CASH_ON_DELIVERY) {
                        "Payable on Delivery"
                    } else {
                        "Total Paid"
                    },
                    value = formatInr(confirmation.totalPayableInr)
                )
                Spacer(modifier = Modifier.height(8.dp))
                Button(
                    onClick = onViewOrders,
                    shape = RoundedCornerShape(50),
                    contentPadding = PaddingValues(horizontal = 26.dp, vertical = 13.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("confirmation_view_orders_button")
                ) {
                    Text("View My Orders")
                }
                OutlinedButton(
                    onClick = onContinueShopping,
                    shape = RoundedCornerShape(50),
                    contentPadding = PaddingValues(horizontal = 26.dp, vertical = 13.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("confirmation_continue_button")
                ) {
                    Text("Continue Exploring")
                }
            }
        }
    }
}
