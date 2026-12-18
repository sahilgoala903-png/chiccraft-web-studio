package com.example

import android.content.Context
import android.net.Uri
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Checkroom
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.ReceiptLong
import androidx.compose.material.icons.filled.ShoppingBag
import androidx.compose.material.icons.outlined.Checkroom
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.ReceiptLong
import androidx.compose.material.icons.outlined.ShoppingBag
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SnackbarResult
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import kotlinx.coroutines.launch
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.size
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import com.example.ui.components.ZenvyPandaLogoMark
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.data.model.FashionProduct
import com.example.data.model.FirestoreProduct
import com.example.data.model.toDetailModel
import com.example.ui.components.AdminAlertDialog
import com.example.ui.components.AdminPanelSheet
import com.example.ui.components.AdminPinDialog
import com.example.ui.components.DeleteProductConfirmDialog
import com.example.ui.components.WelcomePopupOverlay
import com.example.ui.components.ZenvySplashScreen
import com.example.ui.navigation.StorefrontRoutes
import com.example.ui.screens.AtelierHomeScreen
import com.example.ui.screens.BagAndCheckoutScreen
import com.example.ui.screens.CollectionsScreen
import com.example.ui.screens.LookbookScreen
import com.example.ui.screens.OrdersScreen
import com.example.ui.screens.ProductDetailScreen
import com.example.ui.screens.SavedScreen
import com.example.ui.theme.MaisonEliseTheme
import com.example.ui.viewmodel.StorefrontViewModel
import kotlinx.coroutines.delay

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            MaisonEliseTheme(darkTheme = false) {
                val sharedViewModel: StorefrontViewModel = viewModel()
                val liveUiState by sharedViewModel.uiState.collectAsStateWithLifecycle()
                val prefs = remember {
                    getSharedPreferences("zenvy_admin_prefs", Context.MODE_PRIVATE)
                }
                val cachedAppName = remember { prefs.getString("cached_brand_app_name", "ZENVY") ?: "ZENVY" }
                val cachedLogoBase64 = remember { prefs.getString("cached_brand_logo_base64", "") ?: "" }

                var showSplash by rememberSaveable { mutableStateOf(true) }
                var welcomeDismissed by rememberSaveable { mutableStateOf(false) }

                LaunchedEffect(showSplash) {
                    if (showSplash) {
                        delay(2500)
                        showSplash = false
                    }
                }

                Crossfade(
                    targetState = showSplash,
                    animationSpec = tween(durationMillis = 180),
                    label = "splash_transition"
                ) { splashVisible ->
                    if (splashVisible) {
                        val splashAppName = liveUiState.storeConfig.appName.ifBlank { cachedAppName }
                        val splashLogo = liveUiState.storeConfig.logoImageBase64.ifBlank { cachedLogoBase64 }
                        ZenvySplashScreen(
                            appName = splashAppName,
                            logoImageBase64 = splashLogo
                        )
                    } else {
                        MaisonEliseApp(
                            showWelcomePopup = !welcomeDismissed,
                            onDismissWelcomePopup = { welcomeDismissed = true },
                            viewModel = sharedViewModel
                        )
                    }
                }
            }
        }
    }
}

private sealed interface PendingDeleteTarget {
    data class FirestoreItem(val product: FirestoreProduct) : PendingDeleteTarget
    data class SampleItem(val product: FashionProduct) : PendingDeleteTarget
}

private data class TopLevelDestination(
    val route: String,
    val labelRes: Int,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
    val testTag: String
)

private val topLevelDestinations = listOf(
    TopLevelDestination(
        route = StorefrontRoutes.ROUTE_ATELIER,
        labelRes = R.string.nav_storefront,
        selectedIcon = Icons.Filled.Home,
        unselectedIcon = Icons.Outlined.Home,
        testTag = "nav_atelier"
    ),
    TopLevelDestination(
        route = StorefrontRoutes.ROUTE_COLLECTIONS,
        labelRes = R.string.nav_catalog,
        selectedIcon = Icons.Filled.Checkroom,
        unselectedIcon = Icons.Outlined.Checkroom,
        testTag = "nav_collections"
    ),
    TopLevelDestination(
        route = StorefrontRoutes.ROUTE_ORDERS,
        labelRes = R.string.nav_orders,
        selectedIcon = Icons.Filled.ReceiptLong,
        unselectedIcon = Icons.Outlined.ReceiptLong,
        testTag = "nav_orders"
    ),
    TopLevelDestination(
        route = StorefrontRoutes.ROUTE_SAVED,
        labelRes = R.string.nav_saved,
        selectedIcon = Icons.Filled.Favorite,
        unselectedIcon = Icons.Outlined.FavoriteBorder,
        testTag = "nav_saved"
    ),
    TopLevelDestination(
        route = StorefrontRoutes.ROUTE_BAG,
        labelRes = R.string.nav_bag,
        selectedIcon = Icons.Filled.ShoppingBag,
        unselectedIcon = Icons.Outlined.ShoppingBag,
        testTag = "nav_bag"
    )
)

@Composable
fun MaisonEliseApp(
    showWelcomePopup: Boolean = false,
    onDismissWelcomePopup: () -> Unit = {},
    viewModel: StorefrontViewModel = viewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val navController = rememberNavController()
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentDestination = backStackEntry?.destination

    val context = LocalContext.current
    var showPinPrompt by remember { mutableStateOf(false) }
    var adminAlertMessage by remember { mutableStateOf<String?>(null) }
    var customerAlertMessage by remember { mutableStateOf<String?>(null) }
    var pendingDeleteTarget by remember { mutableStateOf<PendingDeleteTarget?>(null) }
    var pendingBuyNowCheckout by remember { mutableStateOf(false) }
    val snackbarHostState = remember { SnackbarHostState() }
    val coroutineScope = rememberCoroutineScope()

    val isTopLevelRoute = topLevelDestinations.any { dest ->
        currentDestination?.hierarchy?.any { it.route == dest.route } == true
    } || currentDestination?.hierarchy?.any { it.route == StorefrontRoutes.ROUTE_LOOKBOOK } == true

    fun navigateTopLevel(route: String) {
        navController.navigate(route) {
            popUpTo(navController.graph.findStartDestination().id) {
                saveState = true
            }
            launchSingleTop = true
            restoreState = true
        }
    }

    fun showCartAddedSnackbar(itemName: String) {
        coroutineScope.launch {
            snackbarHostState.currentSnackbarData?.dismiss()
            val result = snackbarHostState.showSnackbar(
                message = "$itemName added to cart",
                actionLabel = "View Bag",
                duration = SnackbarDuration.Short
            )
            if (result == SnackbarResult.ActionPerformed) {
                navigateTopLevel(StorefrontRoutes.ROUTE_BAG)
            }
        }
    }

    fun handleSecretAdminTrigger() {
        showPinPrompt = true
    }

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val useRail = maxWidth >= 600.dp

        Scaffold(
            contentWindowInsets = WindowInsets.safeDrawing,
            snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
            containerColor = MaterialTheme.colorScheme.background,
            bottomBar = {
                if (isTopLevelRoute && !useRail) {
                    NavigationBar(
                        containerColor = MaterialTheme.colorScheme.surface,
                        tonalElevation = 0.dp
                    ) {
                        topLevelDestinations.forEach { dest ->
                            val selected = currentDestination?.hierarchy?.any { it.route == dest.route } == true
                            NavigationBarItem(
                                selected = selected,
                                onClick = { navigateTopLevel(dest.route) },
                                icon = {
                                    DestinationIcon(
                                        dest = dest,
                                        selected = selected,
                                        bagCount = uiState.bagItemCount,
                                        savedCount = uiState.savedProducts.size
                                    )
                                },
                                label = {
                                    Text(
                                        text = stringResource(dest.labelRes),
                                        style = MaterialTheme.typography.labelSmall,
                                        maxLines = 1,
                                        softWrap = false,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                },
                                modifier = Modifier.testTag(dest.testTag)
                            )
                        }
                    }
                }
            }
        ) { innerPadding ->
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            ) {
                if (isTopLevelRoute && useRail) {
                    NavigationRail(
                        containerColor = MaterialTheme.colorScheme.surface
                    ) {
                        topLevelDestinations.forEach { dest ->
                            val selected = currentDestination?.hierarchy?.any { it.route == dest.route } == true
                            NavigationRailItem(
                                selected = selected,
                                onClick = { navigateTopLevel(dest.route) },
                                icon = {
                                    DestinationIcon(
                                        dest = dest,
                                        selected = selected,
                                        bagCount = uiState.bagItemCount,
                                        savedCount = uiState.savedProducts.size
                                    )
                                },
                                label = {
                                    Text(
                                        text = stringResource(dest.labelRes),
                                        style = MaterialTheme.typography.labelSmall,
                                        maxLines = 1,
                                        softWrap = false,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                },
                                modifier = Modifier.testTag(dest.testTag)
                            )
                        }
                    }
                }

                NavHost(
                    navController = navController,
                    startDestination = StorefrontRoutes.ROUTE_ATELIER,
                    enterTransition = { fadeIn(animationSpec = tween(120)) },
                    exitTransition = { fadeOut(animationSpec = tween(90)) },
                    popEnterTransition = { fadeIn(animationSpec = tween(120)) },
                    popExitTransition = { fadeOut(animationSpec = tween(90)) },
                    modifier = Modifier.weight(1f)
                ) {
                    composable(StorefrontRoutes.ROUTE_ATELIER) {
                        AtelierHomeScreen(
                            uiState = uiState,
                            onSearchClick = { navigateTopLevel(StorefrontRoutes.ROUTE_COLLECTIONS) },
                            onBagClick = { navigateTopLevel(StorefrontRoutes.ROUTE_BAG) },
                            onSecretAdminTrigger = ::handleSecretAdminTrigger,
                            onExploreCollectionClick = { categoryName ->
                                viewModel.selectCategoryName(categoryName)
                                navigateTopLevel(StorefrontRoutes.ROUTE_COLLECTIONS)
                            },
                            onOpenLookbookClick = { navigateTopLevel(StorefrontRoutes.ROUTE_LOOKBOOK) },
                            onProductClick = { product ->
                                navController.navigate(StorefrontRoutes.productDetail(product.id))
                            },
                            onFirestoreProductClick = { remoteProduct ->
                                navController.navigate(StorefrontRoutes.firestoreProductDetail(remoteProduct.id))
                            },
                            onToggleWishlist = viewModel::toggleWishlist,
                            onAddFirestoreToCart = { remoteProduct ->
                                if (remoteProduct.colors.isNotEmpty()) {
                                    navController.navigate(StorefrontRoutes.firestoreProductDetail(remoteProduct.id))
                                } else {
                                    viewModel.addFirestoreProductToBag(remoteProduct)
                                    showCartAddedSnackbar(remoteProduct.name)
                                }
                            },
                            onAddSampleToCart = { product ->
                                viewModel.addToBag(
                                    productId = product.id,
                                    size = product.sizes.first(),
                                    colorName = product.swatches.first().name
                                )
                                showCartAddedSnackbar(product.title)
                            },
                            onRequestDeleteFirestoreProduct = { remoteProduct ->
                                pendingDeleteTarget = PendingDeleteTarget.FirestoreItem(remoteProduct)
                            },
                            onRequestDeleteSampleProduct = { sampleProduct ->
                                pendingDeleteTarget = PendingDeleteTarget.SampleItem(sampleProduct)
                            }
                        )
                    }

                    composable(StorefrontRoutes.ROUTE_COLLECTIONS) {
                        CollectionsScreen(
                            uiState = uiState,
                            onBagClick = { navigateTopLevel(StorefrontRoutes.ROUTE_BAG) },
                            onSecretAdminTrigger = ::handleSecretAdminTrigger,
                            onSearchQueryChange = viewModel::updateSearchQuery,
                            onCategorySelected = viewModel::selectCategoryName,
                            onSortOptionSelected = viewModel::selectSortOption,
                            onProductClick = { product ->
                                navController.navigate(StorefrontRoutes.productDetail(product.id))
                            },
                            onFirestoreProductClick = { remoteProduct ->
                                navController.navigate(StorefrontRoutes.firestoreProductDetail(remoteProduct.id))
                            },
                            onToggleWishlist = viewModel::toggleWishlist,
                            onAddFirestoreToCart = { remoteProduct ->
                                if (remoteProduct.colors.isNotEmpty()) {
                                    navController.navigate(StorefrontRoutes.firestoreProductDetail(remoteProduct.id))
                                } else {
                                    viewModel.addFirestoreProductToBag(remoteProduct)
                                    showCartAddedSnackbar(remoteProduct.name)
                                }
                            },
                            onAddSampleToCart = { product ->
                                viewModel.addToBag(
                                    productId = product.id,
                                    size = product.sizes.first(),
                                    colorName = product.swatches.first().name
                                )
                                showCartAddedSnackbar(product.title)
                            },
                            onRequestDeleteFirestoreProduct = { remoteProduct ->
                                pendingDeleteTarget = PendingDeleteTarget.FirestoreItem(remoteProduct)
                            },
                            onRequestDeleteSampleProduct = { sampleProduct ->
                                pendingDeleteTarget = PendingDeleteTarget.SampleItem(sampleProduct)
                            }
                        )
                    }

                    composable(StorefrontRoutes.ROUTE_LOOKBOOK) {
                        LookbookScreen(
                            uiState = uiState,
                            onSearchClick = { navigateTopLevel(StorefrontRoutes.ROUTE_COLLECTIONS) },
                            onBagClick = { navigateTopLevel(StorefrontRoutes.ROUTE_BAG) },
                            onSecretAdminTrigger = ::handleSecretAdminTrigger,
                            onProductClick = { product ->
                                navController.navigate(StorefrontRoutes.productDetail(product.id))
                            }
                        )
                    }

                    composable(StorefrontRoutes.ROUTE_SAVED) {
                        SavedScreen(
                            uiState = uiState,
                            onSearchClick = { navigateTopLevel(StorefrontRoutes.ROUTE_COLLECTIONS) },
                            onBagClick = { navigateTopLevel(StorefrontRoutes.ROUTE_BAG) },
                            onSecretAdminTrigger = ::handleSecretAdminTrigger,
                            onBrowseCollectionsClick = { navigateTopLevel(StorefrontRoutes.ROUTE_COLLECTIONS) },
                            onProductClick = { product ->
                                navController.navigate(StorefrontRoutes.productDetail(product.id))
                            },
                            onToggleWishlist = viewModel::toggleWishlist,
                            onQuickAddToBag = { product ->
                                viewModel.addToBag(
                                    productId = product.id,
                                    size = product.sizes.first(),
                                    colorName = product.swatches.first().name
                                )
                            }
                        )
                    }

                    composable(StorefrontRoutes.ROUTE_ORDERS) {
                        OrdersScreen(
                            uiState = uiState,
                            onSearchClick = { navigateTopLevel(StorefrontRoutes.ROUTE_COLLECTIONS) },
                            onBagClick = { navigateTopLevel(StorefrontRoutes.ROUTE_BAG) },
                            onSecretAdminTrigger = ::handleSecretAdminTrigger,
                            onBrowseCollectionsClick = { navigateTopLevel(StorefrontRoutes.ROUTE_COLLECTIONS) },
                            onOrderItemClick = { orderItem ->
                                if (orderItem.productId.startsWith("firestore_")) {
                                    val docId = orderItem.productId.removePrefix("firestore_")
                                    if (uiState.firestoreProducts.any { it.id == docId }) {
                                        navController.navigate(StorefrontRoutes.firestoreProductDetail(docId))
                                    }
                                } else if (viewModel.findProduct(orderItem.productId) != null) {
                                    navController.navigate(StorefrontRoutes.productDetail(orderItem.productId))
                                }
                            },
                            onCancelOrder = { order ->
                                viewModel.cancelCustomerOrder(
                                    order = order,
                                    onSuccess = { msg -> customerAlertMessage = msg },
                                    onError = { err -> customerAlertMessage = err }
                                )
                            },
                            onReturnOrder = { order, reason ->
                                viewModel.requestOrderReturn(
                                    order = order,
                                    reason = reason,
                                    onSuccess = { msg -> customerAlertMessage = msg },
                                    onError = { err -> customerAlertMessage = err }
                                )
                            },
                            onExchangeOrder = { order, newSize, reason ->
                                viewModel.requestOrderExchange(
                                    order = order,
                                    newSize = newSize,
                                    reason = reason,
                                    onSuccess = { msg -> customerAlertMessage = msg },
                                    onError = { err -> customerAlertMessage = err }
                                )
                            }
                        )
                    }

                    composable(StorefrontRoutes.ROUTE_BAG) {
                        BagAndCheckoutScreen(
                            uiState = uiState,
                            autoOpenCheckout = pendingBuyNowCheckout,
                            onAutoOpenCheckoutConsumed = { pendingBuyNowCheckout = false },
                            onSearchClick = { navigateTopLevel(StorefrontRoutes.ROUTE_COLLECTIONS) },
                            onSecretAdminTrigger = ::handleSecretAdminTrigger,
                            onBrowseCollectionsClick = { navigateTopLevel(StorefrontRoutes.ROUTE_COLLECTIONS) },
                            onViewOrdersClick = { navigateTopLevel(StorefrontRoutes.ROUTE_ORDERS) },
                            onProductClick = { product ->
                                navController.navigate(StorefrontRoutes.productDetail(product.id))
                            },
                            onFirestoreProductClick = { remoteId ->
                                navController.navigate(StorefrontRoutes.firestoreProductDetail(remoteId))
                            },
                            onIncrementItem = viewModel::incrementBagItem,
                            onDecrementItem = viewModel::decrementBagItem,
                            onRemoveItem = viewModel::removeBagItem,
                            onPromoInputChange = viewModel::updatePromoCodeInput,
                            onApplyPromo = viewModel::applyPromoCode,
                            onClearPromo = viewModel::clearPromoCode,
                            onSelectDeliveryTier = viewModel::selectDeliveryTier,
                            onSelectPaymentMethod = viewModel::selectPaymentMethod,
                            onPlaceOrder = { customerName, phone, address, city, stateName, pinCode, onSheetClose ->
                                viewModel.placeOrder(
                                    customerName = customerName,
                                    phone = phone,
                                    address = address,
                                    city = city,
                                    state = stateName,
                                    pinCode = pinCode,
                                    onOrderPlaced = {
                                        onSheetClose()
                                    },
                                    onError = { err ->
                                        customerAlertMessage = err
                                    }
                                )
                            },
                            onDismissConfirmation = viewModel::dismissOrderConfirmation
                        )
                    }

                    composable(
                        route = StorefrontRoutes.ROUTE_PRODUCT_DETAIL,
                        arguments = listOf(navArgument("productId") { type = NavType.StringType })
                    ) { entry ->
                        val rawArg = Uri.decode(entry.arguments?.getString("productId").orEmpty())
                        val detailModel = if (rawArg.startsWith(StorefrontRoutes.FIRESTORE_ID_PREFIX)) {
                            val docId = rawArg.removePrefix(StorefrontRoutes.FIRESTORE_ID_PREFIX)
                            uiState.firestoreProducts.find { it.id == docId }?.toDetailModel()
                        } else {
                            (viewModel.findProduct(rawArg) ?: uiState.products.firstOrNull())?.toDetailModel()
                        }
                        if (detailModel != null) {
                            val reviewsFlow = remember(detailModel.wishlistId) {
                                viewModel.observeProductReviews(detailModel.wishlistId)
                            }
                            val productReviews by reviewsFlow.collectAsStateWithLifecycle(initialValue = emptyList())
                            ProductDetailScreen(
                                product = detailModel,
                                isWishlisted = uiState.wishlistIds.contains(detailModel.wishlistId),
                                standardShippingFeeInr = uiState.standardShippingFeeInr,
                                standardDeliveryEta = uiState.standardDeliveryEta,
                                onBackClick = { navController.popBackStack() },
                                onToggleWishlist = { viewModel.toggleWishlist(detailModel.wishlistId) },
                                onAddToCart = { size, colorName, qty ->
                                    viewModel.addDetailToBag(detailModel, size, colorName, qty)
                                },
                                onBuyNow = { size, colorName, qty ->
                                    viewModel.addDetailToBag(detailModel, size, colorName, qty)
                                    pendingBuyNowCheckout = true
                                    navController.popBackStack()
                                    navigateTopLevel(StorefrontRoutes.ROUTE_BAG)
                                },
                                onOpenBagClick = {
                                    navController.popBackStack()
                                    navigateTopLevel(StorefrontRoutes.ROUTE_BAG)
                                },
                                reviews = productReviews,
                                onSubmitReview = { name, rating, comment, onSuccess, onError ->
                                    viewModel.submitProductReview(
                                        productId = detailModel.wishlistId,
                                        customerName = name,
                                        rating = rating,
                                        comment = comment,
                                        onSuccess = onSuccess,
                                        onError = onError
                                    )
                                }
                            )
                        }
                    }
                }
            }
        }
    }

    if (showPinPrompt) {
        AdminPinDialog(
            logoImageBase64 = uiState.storeConfig.logoImageBase64,
            appName = uiState.storeConfig.appName,
            onDismiss = { showPinPrompt = false },
            onSubmitPin = { enteredPin ->
                showPinPrompt = false
                if (viewModel.verifyAdminPin(enteredPin)) {
                    adminAlertMessage = "Admin panel opened"
                } else {
                    adminAlertMessage = "Wrong PIN"
                }
            }
        )
    }

    if (uiState.showAdminPanel) {
        AdminPanelSheet(
            isSubmitting = uiState.isSubmittingAdminProduct,
            storeConfig = uiState.storeConfig,
            paymentSettings = uiState.paymentSettings,
            firestoreProducts = uiState.firestoreProducts,
            sampleProducts = uiState.products,
            adminOrders = uiState.adminOrders,
            unseenOrdersCount = uiState.unseenAdminOrdersCount,
            onDismiss = viewModel::closeAdminPanel,
            onLogout = viewModel::logoutAdmin,
            onSaveProduct = { editingId, promotingSample, existingImg, existingImg2, existingImg3, photoUri, photoUri2, photoUri3, name, price, oldPrice, desc, cat, sizes, colors, inStock, resetForm ->
                viewModel.saveProductFromAdmin(
                    editingFirestoreId = editingId,
                    promotingSampleProduct = promotingSample,
                    existingImageBase64 = existingImg,
                    existingImage2Base64 = existingImg2,
                    existingImage3Base64 = existingImg3,
                    photoUri = photoUri,
                    photoUri2 = photoUri2,
                    photoUri3 = photoUri3,
                    name = name,
                    price = price,
                    oldPrice = oldPrice,
                    description = desc,
                    category = cat,
                    sizes = sizes,
                    colors = colors,
                    inStock = inStock,
                    onSuccess = { msg ->
                        resetForm()
                        adminAlertMessage = msg
                    },
                    onError = { err -> adminAlertMessage = err }
                )
            },
            onDeleteFirestoreProduct = { remote ->
                pendingDeleteTarget = PendingDeleteTarget.FirestoreItem(remote)
            },
            onDeleteSampleProduct = { sample ->
                pendingDeleteTarget = PendingDeleteTarget.SampleItem(sample)
            },
            onSaveBanner = { photoUri, existingBase64, heading, subtext, buttonText ->
                viewModel.saveBannerConfig(
                    photoUri = photoUri,
                    existingBannerBase64 = existingBase64,
                    heading = heading,
                    subtext = subtext,
                    buttonText = buttonText,
                    onSuccess = { msg -> adminAlertMessage = msg },
                    onError = { err -> adminAlertMessage = err }
                )
            },
            onSaveBrand = { photoUri, existingLogoBase64, appName ->
                viewModel.saveLogoAndNameConfig(
                    photoUri = photoUri,
                    existingLogoBase64 = existingLogoBase64,
                    appName = appName,
                    onSuccess = { msg -> adminAlertMessage = msg },
                    onError = { err -> adminAlertMessage = err }
                )
            },
            onSaveWelcome = { photoUri, existingPandaBase64, enabled, heading, text ->
                viewModel.saveWelcomePopupConfig(
                    photoUri = photoUri,
                    existingPandaBase64 = existingPandaBase64,
                    enabled = enabled,
                    heading = heading,
                    text = text,
                    onSuccess = { msg -> adminAlertMessage = msg },
                    onError = { err -> adminAlertMessage = err }
                )
            },
            onSaveCategory = { editingId, catName, photoUri, existingImg, resetForm ->
                viewModel.saveCategoryFromAdmin(
                    editingCategoryId = editingId,
                    name = catName,
                    photoUri = photoUri,
                    existingImageBase64 = existingImg,
                    onSuccess = { msg ->
                        resetForm()
                        adminAlertMessage = msg
                    },
                    onError = { err -> adminAlertMessage = err }
                )
            },
            onDeleteCategory = { cat ->
                viewModel.deleteCategoryFromAdmin(
                    categoryId = cat.id,
                    onSuccess = { msg -> adminAlertMessage = msg },
                    onError = { err -> adminAlertMessage = err }
                )
            },
            onSaveDelivery = { isFree, chargeText, daysText ->
                viewModel.saveDeliveryConfig(
                    isFree = isFree,
                    chargeText = chargeText,
                    daysText = daysText,
                    onSuccess = { msg -> adminAlertMessage = msg },
                    onError = { err -> adminAlertMessage = err }
                )
            },
            onSaveAnnouncement = { enabled, text ->
                viewModel.saveAnnouncementConfig(
                    enabled = enabled,
                    text = text,
                    onSuccess = { msg -> adminAlertMessage = msg },
                    onError = { err -> adminAlertMessage = err }
                )
            },
            onSavePaymentSettings = { upiId, merchantName ->
                viewModel.savePaymentSettingsConfig(
                    upiId = upiId,
                    merchantName = merchantName,
                    onSuccess = { msg -> adminAlertMessage = msg },
                    onError = { err -> adminAlertMessage = err }
                )
            },
            onMarkOrderSeen = viewModel::markAdminOrderSeen,
            onMarkAllOrdersSeen = viewModel::markAllAdminOrdersSeen,
            onUpdateOrderStatus = { order, newStatus ->
                viewModel.updateAdminOrderStatus(
                    order = order,
                    newStatus = newStatus,
                    onSuccess = { msg -> adminAlertMessage = msg },
                    onError = { err -> adminAlertMessage = err }
                )
            },
            onMarkPaymentReceived = { order ->
                viewModel.markAdminOrderPaymentReceived(
                    order = order,
                    onSuccess = { msg -> adminAlertMessage = msg },
                    onError = { err -> adminAlertMessage = err }
                )
            }
        )
    }

    val deleteTarget = pendingDeleteTarget
    if (deleteTarget != null) {
        DeleteProductConfirmDialog(
            onConfirm = {
                pendingDeleteTarget = null
                when (deleteTarget) {
                    is PendingDeleteTarget.FirestoreItem -> {
                        viewModel.deleteFirestoreProduct(
                            documentId = deleteTarget.product.id,
                            onSuccess = { msg -> adminAlertMessage = msg },
                            onError = { err -> adminAlertMessage = err }
                        )
                    }
                    is PendingDeleteTarget.SampleItem -> {
                        viewModel.deleteSampleProduct(
                            productId = deleteTarget.product.id,
                            onSuccess = { msg -> adminAlertMessage = msg },
                            onError = { err -> adminAlertMessage = err }
                        )
                    }
                }
            },
            onDismiss = { pendingDeleteTarget = null }
        )
    }

    val alertMsg = adminAlertMessage
    if (alertMsg != null) {
        AdminAlertDialog(
            message = alertMsg,
            logoImageBase64 = uiState.storeConfig.logoImageBase64,
            appName = uiState.storeConfig.appName,
            onDismiss = { adminAlertMessage = null }
        )
    }

    val customerMsg = customerAlertMessage
    if (customerMsg != null) {
        AlertDialog(
            onDismissRequest = { customerAlertMessage = null },
            containerColor = MaterialTheme.colorScheme.surface,
            title = {
                Row(
                    verticalAlignment = androidx.compose.ui.Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    ZenvyPandaLogoMark(
                        logoImageBase64 = uiState.storeConfig.logoImageBase64,
                        contentDescription = "${uiState.storeConfig.appName} logo",
                        modifier = Modifier.size(34.dp)
                    )
                    Text(uiState.storeConfig.appName.ifBlank { "ZENVY" })
                }
            },
            text = { Text(customerMsg) },
            confirmButton = {
                Button(
                    onClick = { customerAlertMessage = null },
                    modifier = Modifier.testTag("customer_alert_ok")
                ) {
                    Text("OK")
                }
            }
        )
    }

    if (showWelcomePopup && uiState.storeConfig.welcomeEnabled && !uiState.showAdminPanel) {
        WelcomePopupOverlay(
            appName = uiState.storeConfig.appName,
            heading = uiState.storeConfig.welcomeHeading,
            subtext = uiState.storeConfig.welcomeText,
            logoImageBase64 = uiState.storeConfig.logoImageBase64,
            pandaImageBase64 = uiState.storeConfig.welcomePandaImageBase64,
            onShopNowClick = onDismissWelcomePopup,
            onDismiss = onDismissWelcomePopup
        )
    }
}

@Composable
private fun DestinationIcon(
    dest: TopLevelDestination,
    selected: Boolean,
    bagCount: Int,
    savedCount: Int
) {
    val iconVector = if (selected) dest.selectedIcon else dest.unselectedIcon
    val badgeCount = when (dest.route) {
        StorefrontRoutes.ROUTE_BAG -> bagCount
        StorefrontRoutes.ROUTE_SAVED -> savedCount
        else -> 0
    }

    if (badgeCount > 0) {
        BadgedBox(
            badge = {
                Badge(
                    containerColor = MaterialTheme.colorScheme.primary,
                    contentColor = MaterialTheme.colorScheme.onPrimary
                ) {
                    Text(badgeCount.toString())
                }
            }
        ) {
            Icon(
                imageVector = iconVector,
                contentDescription = stringResource(dest.labelRes)
            )
        }
    } else {
        Icon(
            imageVector = iconVector,
            contentDescription = stringResource(dest.labelRes)
        )
    }
}
