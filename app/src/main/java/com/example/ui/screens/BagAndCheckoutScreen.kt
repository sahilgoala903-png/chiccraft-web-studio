package com.example.ui.screens

import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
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
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.Check
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.ContentCopy
import androidx.compose.material.icons.outlined.CreditCard
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.Image
import androidx.compose.material.icons.outlined.LocalShipping
import androidx.compose.material.icons.outlined.Payments
import androidx.compose.material.icons.outlined.QrCode2
import androidx.compose.material.icons.outlined.Remove
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.R
import com.example.data.model.BagLineItem
import com.example.data.model.CheckoutValidationErrors
import com.example.data.model.CheckoutValidator
import com.example.data.model.FashionProduct
import com.example.data.model.buildUpiPaymentUri
import com.example.data.model.formatEstimatedDeliveryDate
import com.example.data.model.formatInr
import com.example.ui.components.CutePandaAnimation
import com.example.ui.components.EditorialMasthead
import com.example.ui.components.FastCachedBase64Image
import com.example.ui.components.FastCachedDrawableImage
import com.example.ui.viewmodel.DeliveryTier
import com.example.ui.viewmodel.OrderConfirmation
import com.example.ui.viewmodel.PaymentMethod
import com.example.ui.viewmodel.StorefrontUiState
import com.example.util.QrCodeUtil
import kotlinx.coroutines.delay

private data class PendingUpiCheckoutAddress(
    val customerName: String,
    val phone: String,
    val street: String,
    val city: String,
    val stateName: String,
    val pinCode: String
)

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
    onPlaceOrder: (
        customerName: String,
        phone: String,
        address: String,
        city: String,
        state: String,
        pinCode: String,
        onSheetClose: () -> Unit
    ) -> Unit,
    onDismissConfirmation: () -> Unit,
    modifier: Modifier = Modifier
) {
    var showCheckoutSheet by remember { mutableStateOf(false) }
    var showUpiPaymentScreen by remember { mutableStateOf(false) }
    var pendingUpiAddress by remember { mutableStateOf<PendingUpiCheckoutAddress?>(null) }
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
            LaunchedEffect(confirmation.orderNumber) {
                delay(1800)
                onDismissConfirmation()
                onViewOrdersClick()
            }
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
                                value = uiState.paymentMethod?.title ?: "Select at checkout"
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
                                    text = "Cash on Delivery & Pay Online (UPI) accepted at checkout",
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
        val savedDetails = uiState.savedCustomerDetails
        var fullName by remember(showCheckoutSheet) {
            mutableStateOf(pendingUpiAddress?.customerName ?: savedDetails.customerName)
        }
        var phone by remember(showCheckoutSheet) {
            mutableStateOf(pendingUpiAddress?.phone ?: savedDetails.phone)
        }
        var street by remember(showCheckoutSheet) {
            mutableStateOf(pendingUpiAddress?.street ?: savedDetails.address)
        }
        var city by remember(showCheckoutSheet) {
            mutableStateOf(pendingUpiAddress?.city ?: savedDetails.city)
        }
        var stateName by remember(showCheckoutSheet) {
            mutableStateOf(pendingUpiAddress?.stateName ?: savedDetails.state)
        }
        var pinCode by remember(showCheckoutSheet) {
            mutableStateOf(pendingUpiAddress?.pinCode ?: savedDetails.pinCode)
        }
        var validationErrors by remember { mutableStateOf(CheckoutValidationErrors()) }
        var paymentMethodError by remember { mutableStateOf<String?>(null) }

        ModalBottomSheet(
            onDismissRequest = { if (!uiState.isPlacingOrder) showCheckoutSheet = false },
            sheetState = sheetState,
            containerColor = MaterialTheme.colorScheme.surface
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 20.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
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
                    onValueChange = {
                        fullName = it
                        if (validationErrors.nameError != null) {
                            validationErrors = validationErrors.copy(nameError = CheckoutValidator.validateName(it))
                        }
                    },
                    label = { Text("Recipient Full Name") },
                    isError = validationErrors.nameError != null,
                    supportingText = validationErrors.nameError?.let { err -> { Text(err) } },
                    singleLine = true,
                    enabled = !uiState.isPlacingOrder,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("checkout_name_input")
                )
                OutlinedTextField(
                    value = phone,
                    onValueChange = {
                        phone = it
                        if (validationErrors.phoneError != null) {
                            validationErrors = validationErrors.copy(phoneError = CheckoutValidator.validatePhone(it))
                        }
                    },
                    label = { Text("Phone Number (10 digits)") },
                    isError = validationErrors.phoneError != null,
                    supportingText = validationErrors.phoneError?.let { err -> { Text(err) } },
                    singleLine = true,
                    enabled = !uiState.isPlacingOrder,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("checkout_phone_input")
                )
                OutlinedTextField(
                    value = street,
                    onValueChange = {
                        street = it
                        if (validationErrors.addressError != null) {
                            validationErrors = validationErrors.copy(addressError = CheckoutValidator.validateAddress(it))
                        }
                    },
                    label = { Text("Full Address (House No., Street & Area)") },
                    isError = validationErrors.addressError != null,
                    supportingText = validationErrors.addressError?.let { err -> { Text(err) } },
                    minLines = 2,
                    maxLines = 3,
                    enabled = !uiState.isPlacingOrder,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("checkout_street_input")
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    OutlinedTextField(
                        value = city,
                        onValueChange = {
                            city = it
                            if (validationErrors.cityError != null) {
                                validationErrors = validationErrors.copy(cityError = CheckoutValidator.validateCity(it))
                            }
                        },
                        label = { Text("City") },
                        isError = validationErrors.cityError != null,
                        supportingText = validationErrors.cityError?.let { err -> { Text(err) } },
                        singleLine = true,
                        enabled = !uiState.isPlacingOrder,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("checkout_city_input")
                    )
                    OutlinedTextField(
                        value = stateName,
                        onValueChange = {
                            stateName = it
                            if (validationErrors.stateError != null) {
                                validationErrors = validationErrors.copy(stateError = CheckoutValidator.validateState(it))
                            }
                        },
                        label = { Text("State") },
                        isError = validationErrors.stateError != null,
                        supportingText = validationErrors.stateError?.let { err -> { Text(err) } },
                        singleLine = true,
                        enabled = !uiState.isPlacingOrder,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("checkout_state_input")
                    )
                }
                OutlinedTextField(
                    value = pinCode,
                    onValueChange = {
                        pinCode = it
                        if (validationErrors.pinCodeError != null) {
                            validationErrors = validationErrors.copy(pinCodeError = CheckoutValidator.validatePinCode(it))
                        }
                    },
                    label = { Text("PIN Code (6 digits)") },
                    isError = validationErrors.pinCodeError != null,
                    supportingText = validationErrors.pinCodeError?.let { err -> { Text(err) } },
                    singleLine = true,
                    enabled = !uiState.isPlacingOrder,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("checkout_pincode_input")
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
                            width = if (selected || paymentMethodError != null) 1.5.dp else 1.dp,
                            color = when {
                                selected -> MaterialTheme.colorScheme.primary
                                paymentMethodError != null -> MaterialTheme.colorScheme.error
                                else -> MaterialTheme.colorScheme.outline
                            }
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable {
                                paymentMethodError = null
                                onSelectPaymentMethod(method)
                            }
                            .testTag("payment_method_${method.name.lowercase()}")
                    ) {
                        Row(
                            modifier = Modifier.padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            RadioButton(
                                selected = selected,
                                onClick = {
                                    paymentMethodError = null
                                    onSelectPaymentMethod(method)
                                }
                            )
                            Icon(
                                imageVector = if (method == PaymentMethod.CASH_ON_DELIVERY) {
                                    Icons.Outlined.Payments
                                } else {
                                    Icons.Outlined.QrCode2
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

                if (paymentMethodError != null) {
                    Text(
                        text = paymentMethodError.orEmpty(),
                        style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.SemiBold),
                        color = MaterialTheme.colorScheme.error,
                        modifier = Modifier.testTag("checkout_payment_error")
                    )
                }

                if (uiState.paymentMethod == PaymentMethod.CASH_ON_DELIVERY) {
                    Surface(
                        shape = MaterialTheme.shapes.small,
                        color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.6f),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = "Cash on Delivery selected — please keep ${formatInr(uiState.totalInr)} ready when our courier arrives.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSecondaryContainer,
                            modifier = Modifier.padding(12.dp)
                        )
                    }
                } else if (uiState.paymentMethod == PaymentMethod.PAY_ONLINE_UPI) {
                    Surface(
                        shape = MaterialTheme.shapes.small,
                        color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = if (uiState.paymentSettings.upiId.isNotBlank()) {
                                "Pay Online (UPI) selected — proceed to scan QR code or pay directly via your UPI app."
                            } else {
                                "Online UPI ID is not configured yet. Please select Cash on Delivery or configure UPI in Admin."
                            },
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier.padding(12.dp)
                        )
                    }
                }

                Button(
                    onClick = {
                        val errors = CheckoutValidator.validateAll(
                            name = fullName,
                            phone = phone,
                            address = street,
                            city = city,
                            state = stateName,
                            pinCode = pinCode
                        )
                        validationErrors = errors
                        val chosenMethod = uiState.paymentMethod
                        if (chosenMethod == null) {
                            paymentMethodError = "Please select a payment option"
                        } else if (chosenMethod == PaymentMethod.PAY_ONLINE_UPI &&
                            uiState.paymentSettings.upiId.isBlank()
                        ) {
                            paymentMethodError = "Online UPI is not set up by store admin yet. Please select Cash on Delivery."
                        } else {
                            paymentMethodError = null
                        }

                        if (!errors.hasAnyError && chosenMethod != null && paymentMethodError == null) {
                            if (chosenMethod == PaymentMethod.CASH_ON_DELIVERY) {
                                onPlaceOrder(
                                    fullName.trim(),
                                    phone.trim(),
                                    street.trim(),
                                    city.trim(),
                                    stateName.trim(),
                                    pinCode.trim()
                                ) {
                                    pendingUpiAddress = null
                                    showCheckoutSheet = false
                                }
                            } else {
                                pendingUpiAddress = PendingUpiCheckoutAddress(
                                    customerName = fullName.trim(),
                                    phone = phone.trim(),
                                    street = street.trim(),
                                    city = city.trim(),
                                    stateName = stateName.trim(),
                                    pinCode = pinCode.trim()
                                )
                                showCheckoutSheet = false
                                showUpiPaymentScreen = true
                            }
                        }
                    },
                    enabled = !uiState.isPlacingOrder,
                    shape = RoundedCornerShape(50),
                    contentPadding = PaddingValues(vertical = 15.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("confirm_order_button")
                ) {
                    if (uiState.isPlacingOrder) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(18.dp),
                            strokeWidth = 2.dp,
                            color = MaterialTheme.colorScheme.onPrimary
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Placing Order...")
                    } else {
                        val actionLabel = when (uiState.paymentMethod) {
                            PaymentMethod.CASH_ON_DELIVERY -> "Place COD Order · ${formatInr(uiState.totalInr)}"
                            PaymentMethod.PAY_ONLINE_UPI -> "Proceed to UPI Payment · ${formatInr(uiState.totalInr)}"
                            null -> "Continue · ${formatInr(uiState.totalInr)}"
                        }
                        Text(actionLabel)
                    }
                }

                TextButton(
                    onClick = { showCheckoutSheet = false },
                    enabled = !uiState.isPlacingOrder,
                    modifier = Modifier.align(Alignment.CenterHorizontally)
                ) {
                    Text("Return to Bag")
                }

                Spacer(modifier = Modifier.height(16.dp))
            }
        }
    }

    val upiAddr = pendingUpiAddress
    if (showUpiPaymentScreen && upiAddr != null) {
        Dialog(
            onDismissRequest = {
                if (!uiState.isPlacingOrder) {
                    showUpiPaymentScreen = false
                    showCheckoutSheet = true
                }
            },
            properties = DialogProperties(usePlatformDefaultWidth = false)
        ) {
            UpiPaymentFullScreen(
                totalAmountInr = uiState.totalInr,
                adminUpiId = uiState.paymentSettings.upiId,
                merchantName = uiState.paymentSettings.merchantName,
                isPlacingOrder = uiState.isPlacingOrder,
                onBackClick = {
                    if (!uiState.isPlacingOrder) {
                        showUpiPaymentScreen = false
                        showCheckoutSheet = true
                    }
                },
                onIHavePaidClick = {
                    onPlaceOrder(
                        upiAddr.customerName,
                        upiAddr.phone,
                        upiAddr.street,
                        upiAddr.city,
                        upiAddr.stateName,
                        upiAddr.pinCode
                    ) {
                        pendingUpiAddress = null
                        showUpiPaymentScreen = false
                    }
                }
            )
        }
    }
}

@Composable
private fun UpiPaymentFullScreen(
    totalAmountInr: Int,
    adminUpiId: String,
    merchantName: String,
    isPlacingOrder: Boolean,
    onBackClick: () -> Unit,
    onIHavePaidClick: () -> Unit
) {
    val context = LocalContext.current
    @Suppress("DEPRECATION")
    val clipboardManager = LocalClipboardManager.current
    var copiedUpi by remember { mutableStateOf(false) }
    var upiLaunchError by remember { mutableStateOf<String?>(null) }

    LaunchedEffect(copiedUpi) {
        if (copiedUpi) {
            delay(2000)
            copiedUpi = false
        }
    }

    val upiUri = remember(adminUpiId, totalAmountInr) {
        buildUpiPaymentUri(upiId = adminUpiId, totalAmountInr = totalAmountInr)
    }
    val qrBitmap = remember(upiUri) {
        QrCodeUtil.generateQrBitmap(upiUri, sizePx = 560)
    }

    Surface(
        modifier = Modifier
            .fillMaxSize()
            .testTag("upi_payment_screen"),
        color = MaterialTheme.colorScheme.background
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
        ) {
            Surface(
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(0.75.dp, MaterialTheme.colorScheme.outline)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    OutlinedButton(
                        onClick = onBackClick,
                        enabled = !isPlacingOrder,
                        shape = RoundedCornerShape(50),
                        contentPadding = PaddingValues(horizontal = 14.dp, vertical = 8.dp),
                        modifier = Modifier.testTag("upi_back_button")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Outlined.ArrowBack,
                            contentDescription = "Back",
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Back", style = MaterialTheme.typography.labelLarge)
                    }

                    Text(
                        text = "Pay Online (UPI)",
                        style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                        color = MaterialTheme.colorScheme.onSurface
                    )

                    Spacer(modifier = Modifier.width(64.dp))
                }
            }

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(20.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Surface(
                    shape = MaterialTheme.shapes.large,
                    color = MaterialTheme.colorScheme.surfaceContainerLowest,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(20.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(
                            text = "TOTAL AMOUNT",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Text(
                            text = formatInr(totalAmountInr),
                            style = MaterialTheme.typography.displayMedium.copy(fontWeight = FontWeight.Bold),
                            color = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.testTag("upi_total_amount_text")
                        )
                        if (merchantName.isNotBlank()) {
                            Text(
                                text = "Paying to $merchantName",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }

                Surface(
                    shape = MaterialTheme.shapes.large,
                    color = MaterialTheme.colorScheme.surfaceContainerLowest,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(20.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Surface(
                            shape = MaterialTheme.shapes.medium,
                            color = Color.White,
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                            modifier = Modifier
                                .size(220.dp)
                                .testTag("upi_qr_code_box")
                        ) {
                            Box(
                                contentAlignment = Alignment.Center,
                                modifier = Modifier
                                    .fillMaxSize()
                                    .padding(12.dp)
                            ) {
                                if (qrBitmap != null) {
                                    Image(
                                        bitmap = qrBitmap,
                                        contentDescription = "UPI QR Code for $adminUpiId",
                                        contentScale = ContentScale.Fit,
                                        modifier = Modifier.fillMaxSize()
                                    )
                                } else {
                                    Icon(
                                        imageVector = Icons.Outlined.QrCode2,
                                        contentDescription = "UPI QR Code",
                                        tint = Color.Black,
                                        modifier = Modifier.size(96.dp)
                                    )
                                }
                            }
                        }

                        Text(
                            text = "Scan QR with GPay, PhonePe, Paytm, or any UPI app",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            textAlign = TextAlign.Center
                        )

                        HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.6f))

                        Text(
                            text = "UPI ID",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Text(
                            text = adminUpiId,
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                            color = MaterialTheme.colorScheme.onSurface,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.testTag("upi_id_display")
                        )

                        OutlinedButton(
                            onClick = {
                                clipboardManager.setText(AnnotatedString(adminUpiId))
                                copiedUpi = true
                            },
                            shape = RoundedCornerShape(50),
                            contentPadding = PaddingValues(horizontal = 20.dp, vertical = 10.dp),
                            modifier = Modifier.testTag("upi_copy_id_button")
                        ) {
                            Icon(
                                imageVector = if (copiedUpi) Icons.Outlined.Check else Icons.Outlined.ContentCopy,
                                contentDescription = null,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = if (copiedUpi) "UPI ID Copied" else "Copy UPI ID",
                                style = MaterialTheme.typography.labelLarge
                            )
                        }
                    }
                }

                Button(
                    onClick = {
                        upiLaunchError = null
                        try {
                            val upiIntent = Intent(Intent.ACTION_VIEW, Uri.parse(upiUri))
                            context.startActivity(Intent.createChooser(upiIntent, "Pay with UPI"))
                        } catch (_: Exception) {
                            upiLaunchError = "No UPI app found on this device. Please scan the QR code or copy the UPI ID."
                        }
                    },
                    enabled = !isPlacingOrder,
                    shape = RoundedCornerShape(50),
                    contentPadding = PaddingValues(vertical = 16.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("upi_pay_now_button")
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Payments,
                        contentDescription = null,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "Pay Now · ${formatInr(totalAmountInr)}",
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                    )
                }

                if (upiLaunchError != null) {
                    Text(
                        text = upiLaunchError.orEmpty(),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.error,
                        textAlign = TextAlign.Center
                    )
                }

                Button(
                    onClick = onIHavePaidClick,
                    enabled = !isPlacingOrder,
                    shape = RoundedCornerShape(50),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color(0xFF15803D),
                        contentColor = Color.White
                    ),
                    contentPadding = PaddingValues(vertical = 15.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("upi_i_have_paid_button")
                ) {
                    if (isPlacingOrder) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(18.dp),
                            strokeWidth = 2.dp,
                            color = Color.White
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Saving Order...")
                    } else {
                        Icon(
                            imageVector = Icons.Outlined.CheckCircle,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "I Have Paid",
                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold)
                        )
                    }
                }

                Surface(
                    shape = MaterialTheme.shapes.small,
                    color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.5f),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = "After payment, press I Have Paid and send payment screenshot on WhatsApp",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSecondaryContainer,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.padding(14.dp)
                    )
                }

                Spacer(modifier = Modifier.height(12.dp))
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

                val bagMeta = if (item.colorName.isNotBlank()) {
                    "Colour: ${item.colorName} · Size ${item.size}"
                } else {
                    "Size ${item.size}"
                }
                Text(
                    text = bagMeta,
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
                SummaryRow(
                    "Estimated Delivery",
                    formatEstimatedDeliveryDate(confirmation.orderedAtMillis)
                )
                SummaryRow("Delivery", confirmation.deliveryLabel)
                SummaryRow("Payment", confirmation.paymentMethod.title)
                SummaryRow(
                    label = if (confirmation.paymentMethod == PaymentMethod.CASH_ON_DELIVERY) {
                        "Payable on Delivery"
                    } else {
                        "Total (UPI Verification Pending)"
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
