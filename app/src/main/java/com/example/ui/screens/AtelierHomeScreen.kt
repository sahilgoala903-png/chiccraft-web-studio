package com.example.ui.screens

import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowForward
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.Verified
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.model.FashionCategory
import com.example.data.model.FashionProduct
import com.example.data.model.FirestoreProduct
import com.example.ui.components.CategoryFilterRow
import com.example.ui.components.ComplimentaryShippingTicker
import com.example.ui.components.EditorialMasthead
import com.example.ui.components.EditorialProductCard
import com.example.ui.components.LiveFirestoreProductCard
import com.example.ui.viewmodel.StorefrontUiState

@Composable
fun AtelierHomeScreen(
    uiState: StorefrontUiState,
    onSearchClick: () -> Unit,
    onBagClick: () -> Unit,
    onAdminClick: () -> Unit,
    onExploreCollectionClick: (FashionCategory) -> Unit,
    onOpenLookbookClick: () -> Unit,
    onProductClick: (FashionProduct) -> Unit,
    onToggleWishlist: (String) -> Unit,
    onRequestDeleteFirestoreProduct: (FirestoreProduct) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current

    Column(modifier = modifier.fillMaxSize()) {
        EditorialMasthead(
            bagCount = uiState.bagItemCount,
            onSearchClick = onSearchClick,
            onBagClick = onBagClick,
            isAdminLoggedIn = uiState.isAdminLoggedIn,
            onAdminClick = onAdminClick
        )

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(bottom = 28.dp)
        ) {
            item {
                ComplimentaryShippingTicker()
            }

            // Editorial Hero Campaign Banner
            item {
                HeroEditorialBanner(
                    onExploreClick = { onExploreCollectionClick(FashionCategory.ALL) },
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 16.dp)
                )
            }

            // Shop by Silhouette Pills
            item {
                Column(modifier = Modifier.padding(top = 6.dp)) {
                    Text(
                        text = stringResource(R.string.section_categories),
                        style = MaterialTheme.typography.headlineMedium,
                        color = MaterialTheme.colorScheme.onBackground,
                        modifier = Modifier.padding(horizontal = 20.dp)
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    CategoryFilterRow(
                        selectedCategory = uiState.selectedCategory,
                        onCategorySelected = { cat -> onExploreCollectionClick(cat) }
                    )
                }
            }

            // Curated Arrivals Header
            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(start = 20.dp, end = 20.dp, top = 24.dp, bottom = 14.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.Bottom
                ) {
                    Column {
                        Text(
                            text = "SEASONAL EDIT",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.secondary
                        )
                        Text(
                            text = stringResource(R.string.section_curated),
                            style = MaterialTheme.typography.headlineLarge,
                            color = MaterialTheme.colorScheme.onBackground
                        )
                    }
                    Text(
                        text = "View All",
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.primary,
                        modifier = Modifier
                            .clickable { onExploreCollectionClick(FashionCategory.ALL) }
                            .padding(vertical = 8.dp, horizontal = 4.dp)
                            .testTag("home_view_all_link")
                    )
                }
            }

            // Live Firestore Products in Curated Arrivals
            if (uiState.firestoreProducts.isNotEmpty()) {
                item {
                    BoxWithConstraints(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(start = 16.dp, end = 16.dp, bottom = 22.dp)
                    ) {
                        val columns = if (maxWidth >= 600.dp) 3 else 2
                        val rows = uiState.firestoreProducts.chunked(columns)
                        Column(verticalArrangement = Arrangement.spacedBy(20.dp)) {
                            rows.forEach { rowItems ->
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(14.dp)
                                ) {
                                    rowItems.forEach { remoteProduct ->
                                        LiveFirestoreProductCard(
                                            product = remoteProduct,
                                            isAdminLoggedIn = uiState.isAdminLoggedIn,
                                            onOrderWhatsAppClick = {
                                                val message = "Hi Zenvy, I want to order this: ${remoteProduct.name} (Rs ${remoteProduct.price})"
                                                val url = "https://wa.me/918638687951?text=${Uri.encode(message)}"
                                                val intent = Intent(Intent.ACTION_VIEW, Uri.parse(url))
                                                context.startActivity(intent)
                                            },
                                            onDeleteClick = { onRequestDeleteFirestoreProduct(remoteProduct) },
                                            modifier = Modifier.weight(1f)
                                        )
                                    }
                                    repeat(columns - rowItems.size) {
                                        Spacer(modifier = Modifier.weight(1f))
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // Responsive 2-col or 3-col Grid of Featured Products
            item {
                val arrivals = uiState.featuredProducts.ifEmpty { uiState.products.take(4) }
                BoxWithConstraints(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp)
                ) {
                    val columns = if (maxWidth >= 600.dp) 3 else 2
                    val rows = arrivals.chunked(columns)
                    Column(verticalArrangement = Arrangement.spacedBy(20.dp)) {
                        rows.forEach { rowItems ->
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(14.dp)
                            ) {
                                rowItems.forEach { product ->
                                    EditorialProductCard(
                                        product = product,
                                        isWishlisted = uiState.wishlistIds.contains(product.id),
                                        onProductClick = { onProductClick(product) },
                                        onWishlistToggle = { onToggleWishlist(product.id) },
                                        modifier = Modifier.weight(1f)
                                    )
                                }
                                repeat(columns - rowItems.size) {
                                    Spacer(modifier = Modifier.weight(1f))
                                }
                            }
                        }
                    }
                }
            }

            // Editorial Lookbook Magazine Feature Card
            item {
                LookbookEditorialTeaser(
                    onOpenLookbook = onOpenLookbookClick,
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 28.dp)
                )
            }

            // Boutique Craftsmanship Footer
            item {
                AtelierPromiseFooter(
                    modifier = Modifier.padding(horizontal = 16.dp)
                )
            }
        }
    }
}

@Composable
private fun HeroEditorialBanner(
    onExploreClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(340.dp)
            .clip(MaterialTheme.shapes.large)
            .clickable { onExploreClick() }
            .testTag("hero_banner_card")
    ) {
        Image(
            painter = painterResource(id = R.drawable.img_hero_editorial_1797268872408),
            contentDescription = "Autumn winter silk trench editorial campaign",
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize()
        )

        // Warm editorial vignette scrim
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        colors = listOf(
                            Color.Black.copy(alpha = 0.08f),
                            Color.Black.copy(alpha = 0.25f),
                            Color(0xFF1F1114).copy(alpha = 0.82f)
                        )
                    )
                )
        )

        Column(
            modifier = Modifier
                .align(Alignment.BottomStart)
                .padding(22.dp)
        ) {
            Surface(
                color = MaterialTheme.colorScheme.secondary.copy(alpha = 0.92f),
                shape = RoundedCornerShape(50)
            ) {
                Text(
                    text = stringResource(R.string.hero_kicker),
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSecondary,
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp)
                )
            }

            Spacer(modifier = Modifier.height(10.dp))

            Text(
                text = stringResource(R.string.hero_title),
                style = MaterialTheme.typography.displayMedium.copy(color = Color.White)
            )

            Spacer(modifier = Modifier.height(6.dp))

            Text(
                text = "Bias-cut mulberry silk, Belgian flax tailoring, and Florentine calfskin crafted in limited runs.",
                style = MaterialTheme.typography.bodyMedium.copy(color = Color.White.copy(alpha = 0.88f))
            )

            Spacer(modifier = Modifier.height(16.dp))

            Button(
                onClick = onExploreClick,
                colors = ButtonDefaults.buttonColors(
                    containerColor = Color.White,
                    contentColor = Color(0xFF281416)
                ),
                shape = RoundedCornerShape(50),
                contentPadding = PaddingValues(horizontal = 22.dp, vertical = 12.dp),
                modifier = Modifier.testTag("hero_explore_button")
            ) {
                Text(
                    text = stringResource(R.string.hero_cta),
                    style = MaterialTheme.typography.labelLarge
                )
                Spacer(modifier = Modifier.width(8.dp))
                Icon(
                    imageVector = Icons.AutoMirrored.Outlined.ArrowForward,
                    contentDescription = null,
                    modifier = Modifier.size(16.dp)
                )
            }
        }
    }
}

@Composable
private fun LookbookEditorialTeaser(
    onOpenLookbook: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = MaterialTheme.shapes.large,
        color = MaterialTheme.colorScheme.surfaceContainerLow,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
        modifier = modifier
            .fillMaxWidth()
            .clip(MaterialTheme.shapes.large)
            .clickable { onOpenLookbook() }
            .testTag("home_lookbook_teaser")
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Image(
                painter = painterResource(id = R.drawable.img_silk_gown_1797268871905),
                contentDescription = "The Zenvy Lookbook preview",
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .width(132.dp)
                    .height(188.dp)
            )

            Column(
                modifier = Modifier
                    .weight(1f)
                    .padding(18.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Outlined.AutoAwesome,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.secondary,
                        modifier = Modifier.size(14.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "ISSUE NO. 04",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.secondary
                    )
                }

                Spacer(modifier = Modifier.height(6.dp))

                Text(
                    text = stringResource(R.string.section_editorial),
                    style = MaterialTheme.typography.headlineMedium,
                    color = MaterialTheme.colorScheme.onSurface
                )

                Spacer(modifier = Modifier.height(6.dp))

                Text(
                    text = "Four curated silhouettes styled by our studio directors — shop every piece straight from the page.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                Spacer(modifier = Modifier.height(12.dp))

                OutlinedButton(
                    onClick = onOpenLookbook,
                    shape = RoundedCornerShape(50),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary),
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                    modifier = Modifier.testTag("open_lookbook_button")
                ) {
                    Text(
                        text = "Read Lookbook",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
            }
        }
    }
}

@Composable
private fun AtelierPromiseFooter(modifier: Modifier = Modifier) {
    Surface(
        shape = MaterialTheme.shapes.medium,
        color = MaterialTheme.colorScheme.surfaceContainerLowest,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
        modifier = modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Outlined.Verified,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "The Zenvy Promise",
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold),
                    color = MaterialTheme.colorScheme.onSurface
                )
            }
            Text(
                text = "“Every garment is cut in small batches from traceable mills and wrapped in keepsake linen ribbon.”",
                style = MaterialTheme.typography.bodyMedium.copy(fontStyle = FontStyle.Italic),
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Text(
                text = "Complimentary 30-day exchanges · Use code ZENVY15 at checkout for 15% welcome privilege.",
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.secondary
            )
        }
    }
}
