package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Checkroom
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.ShoppingBag
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.Checkroom
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material.icons.outlined.Home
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
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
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
import com.example.data.model.FirestoreProduct
import com.example.ui.components.AdminAlertDialog
import com.example.ui.components.AdminPanelSheet
import com.example.ui.components.AdminPinDialog
import com.example.ui.components.DeleteProductConfirmDialog
import com.example.ui.navigation.StorefrontRoutes
import com.example.ui.screens.AtelierHomeScreen
import com.example.ui.screens.BagAndCheckoutScreen
import com.example.ui.screens.CollectionsScreen
import com.example.ui.screens.LookbookScreen
import com.example.ui.screens.ProductDetailScreen
import com.example.ui.screens.SavedScreen
import com.example.ui.theme.MaisonEliseTheme
import com.example.ui.viewmodel.StorefrontViewModel

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            MaisonEliseTheme {
                MaisonEliseApp()
            }
        }
    }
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
        route = StorefrontRoutes.ROUTE_LOOKBOOK,
        labelRes = R.string.nav_lookbook,
        selectedIcon = Icons.Filled.AutoAwesome,
        unselectedIcon = Icons.Outlined.AutoAwesome,
        testTag = "nav_lookbook"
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
fun MaisonEliseApp(viewModel: StorefrontViewModel = viewModel()) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val navController = rememberNavController()
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentDestination = backStackEntry?.destination

    var showPinPrompt by remember { mutableStateOf(false) }
    var adminAlertMessage by remember { mutableStateOf<String?>(null) }
    var pendingDeleteProduct by remember { mutableStateOf<FirestoreProduct?>(null) }

    val isTopLevelRoute = topLevelDestinations.any { dest ->
        currentDestination?.hierarchy?.any { it.route == dest.route } == true
    }

    fun navigateTopLevel(route: String) {
        navController.navigate(route) {
            popUpTo(navController.graph.findStartDestination().id) {
                saveState = true
            }
            launchSingleTop = true
            restoreState = true
        }
    }

    fun handleAdminButtonClick() {
        if (uiState.isAdminLoggedIn) {
            viewModel.openAdminPanel()
        } else {
            showPinPrompt = true
        }
    }

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val useRail = maxWidth >= 600.dp

        Scaffold(
            contentWindowInsets = WindowInsets.safeDrawing,
            containerColor = MaterialTheme.colorScheme.background,
            bottomBar = {
                if (isTopLevelRoute && !useRail) {
                    NavigationBar(
                        containerColor = MaterialTheme.colorScheme.surface,
                        tonalElevation = 2.dp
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
                                        style = MaterialTheme.typography.labelSmall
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
                                        style = MaterialTheme.typography.labelSmall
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
                    modifier = Modifier.weight(1f)
                ) {
                    composable(StorefrontRoutes.ROUTE_ATELIER) {
                        AtelierHomeScreen(
                            uiState = uiState,
                            onSearchClick = { navigateTopLevel(StorefrontRoutes.ROUTE_COLLECTIONS) },
                            onBagClick = { navigateTopLevel(StorefrontRoutes.ROUTE_BAG) },
                            onAdminClick = ::handleAdminButtonClick,
                            onExploreCollectionClick = { category ->
                                viewModel.selectCategory(category)
                                navigateTopLevel(StorefrontRoutes.ROUTE_COLLECTIONS)
                            },
                            onOpenLookbookClick = { navigateTopLevel(StorefrontRoutes.ROUTE_LOOKBOOK) },
                            onProductClick = { product ->
                                navController.navigate(StorefrontRoutes.productDetail(product.id))
                            },
                            onToggleWishlist = viewModel::toggleWishlist,
                            onRequestDeleteFirestoreProduct = { remoteProduct ->
                                pendingDeleteProduct = remoteProduct
                            }
                        )
                    }

                    composable(StorefrontRoutes.ROUTE_COLLECTIONS) {
                        CollectionsScreen(
                            uiState = uiState,
                            onBagClick = { navigateTopLevel(StorefrontRoutes.ROUTE_BAG) },
                            onAdminClick = ::handleAdminButtonClick,
                            onSearchQueryChange = viewModel::updateSearchQuery,
                            onCategorySelected = viewModel::selectCategory,
                            onSortOptionSelected = viewModel::selectSortOption,
                            onProductClick = { product ->
                                navController.navigate(StorefrontRoutes.productDetail(product.id))
                            },
                            onToggleWishlist = viewModel::toggleWishlist
                        )
                    }

                    composable(StorefrontRoutes.ROUTE_LOOKBOOK) {
                        LookbookScreen(
                            uiState = uiState,
                            onSearchClick = { navigateTopLevel(StorefrontRoutes.ROUTE_COLLECTIONS) },
                            onBagClick = { navigateTopLevel(StorefrontRoutes.ROUTE_BAG) },
                            onAdminClick = ::handleAdminButtonClick,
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
                            onAdminClick = ::handleAdminButtonClick,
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

                    composable(StorefrontRoutes.ROUTE_BAG) {
                        BagAndCheckoutScreen(
                            uiState = uiState,
                            onSearchClick = { navigateTopLevel(StorefrontRoutes.ROUTE_COLLECTIONS) },
                            onAdminClick = ::handleAdminButtonClick,
                            onBrowseCollectionsClick = { navigateTopLevel(StorefrontRoutes.ROUTE_COLLECTIONS) },
                            onProductClick = { product ->
                                navController.navigate(StorefrontRoutes.productDetail(product.id))
                            },
                            onIncrementItem = viewModel::incrementBagItem,
                            onDecrementItem = viewModel::decrementBagItem,
                            onRemoveItem = viewModel::removeBagItem,
                            onPromoInputChange = viewModel::updatePromoCodeInput,
                            onApplyPromo = viewModel::applyPromoCode,
                            onClearPromo = viewModel::clearPromoCode,
                            onSelectDeliveryTier = viewModel::selectDeliveryTier,
                            onSelectPaymentMethod = viewModel::selectPaymentMethod,
                            onPlaceOrder = viewModel::placeOrder,
                            onDismissConfirmation = viewModel::dismissOrderConfirmation
                        )
                    }

                    composable(
                        route = StorefrontRoutes.ROUTE_PRODUCT_DETAIL,
                        arguments = listOf(navArgument("productId") { type = NavType.StringType })
                    ) { entry ->
                        val productId = entry.arguments?.getString("productId").orEmpty()
                        val product = viewModel.findProduct(productId) ?: uiState.products.first()
                        ProductDetailScreen(
                            product = product,
                            isWishlisted = uiState.wishlistIds.contains(product.id),
                            onBackClick = { navController.popBackStack() },
                            onToggleWishlist = { viewModel.toggleWishlist(product.id) },
                            onAddToBag = { size, colorName ->
                                viewModel.addToBag(product.id, size, colorName)
                            },
                            onOpenBagClick = {
                                navController.popBackStack()
                                navigateTopLevel(StorefrontRoutes.ROUTE_BAG)
                            }
                        )
                    }
                }
            }
        }
    }

    if (showPinPrompt) {
        AdminPinDialog(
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
            onDismiss = viewModel::closeAdminPanel,
            onLogout = viewModel::logoutAdmin,
            onAddProduct = { uri, name, price, size, resetForm ->
                viewModel.addFirestoreProduct(
                    photoUri = uri,
                    name = name,
                    price = price,
                    size = size,
                    onSuccess = {
                        resetForm()
                        adminAlertMessage = "Done! Product added."
                    },
                    onError = { errorMsg ->
                        adminAlertMessage = errorMsg
                    }
                )
            }
        )
    }

    val productToDelete = pendingDeleteProduct
    if (productToDelete != null) {
        DeleteProductConfirmDialog(
            onConfirm = {
                pendingDeleteProduct = null
                viewModel.deleteFirestoreProduct(productToDelete.id) { err ->
                    adminAlertMessage = err
                }
            },
            onDismiss = { pendingDeleteProduct = null }
        )
    }

    val alertMsg = adminAlertMessage
    if (alertMsg != null) {
        AdminAlertDialog(
            message = alertMsg,
            onDismiss = { adminAlertMessage = null }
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
