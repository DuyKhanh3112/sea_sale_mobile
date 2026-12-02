package com.example.seasalemobile.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.seasalemobile.ui.components.ProductGridCard
import com.example.seasalemobile.ui.components.PulsingStatusDot
import com.example.seasalemobile.ui.icons.AppIcons
import com.example.seasalemobile.ui.model.CategoryItem
import com.example.seasalemobile.ui.model.ProductItem
import com.example.seasalemobile.ui.model.formatVnd
import com.example.seasalemobile.ui.theme.SeaMobileColors

@Composable
fun HomeScreen(
    username: String,
    activeSource: String?,
    categories: List<CategoryItem>,
    featuredProducts: List<ProductItem>,
    totalProductCount: Int,
    isSyncing: Boolean,
    favoriteIds: Set<String>,
    justAddedProductId: String?,
    cartItemCount: Int,
    cartTotalVnd: Long,
    onSearchSubmit: (String) -> Unit,
    onCategoryClick: (String) -> Unit,
    onViewAllCategories: () -> Unit,
    onApplyPromoClick: () -> Unit,
    onProductClick: (ProductItem) -> Unit,
    onToggleFavorite: (String) -> Unit,
    onAddToCart: (ProductItem) -> Unit,
    onReviewQuoteClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    var searchText by remember { mutableStateOf("") }
    val homeCategories = remember(categories) { categories.filter { it.id != "all" } }
    val productRows = remember(featuredProducts) { featuredProducts.chunked(2) }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(SeaMobileColors.Surface),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(18.dp),
    ) {
        // 1. Top Executive Profile & Notification Card
        item {
            Surface(
                color = SeaMobileColors.SurfaceContainerLowest,
                shape = RoundedCornerShape(16.dp),
                border = BorderStroke(1.dp, SeaMobileColors.HairlineBorder),
                shadowElevation = 2.dp,
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        modifier = Modifier.weight(1f),
                    ) {
                        Box(modifier = Modifier.size(48.dp)) {
                            Box(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .clip(CircleShape)
                                    .background(SeaMobileColors.PrimaryContainer),
                                contentAlignment = Alignment.Center,
                            ) {
                                Text(
                                    text = username.take(2).uppercase().ifBlank { "AD" },
                                    style = MaterialTheme.typography.headlineSmall,
                                    color = SeaMobileColors.OnPrimary,
                                )
                            }
                            Box(
                                modifier = Modifier
                                    .align(Alignment.BottomEnd)
                                    .size(14.dp)
                                    .clip(CircleShape)
                                    .background(SeaMobileColors.Emerald500)
                                    .border(2.dp, SeaMobileColors.SurfaceContainerLowest, CircleShape),
                            )
                        }

                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Hello, ${username.replaceFirstChar { it.uppercase() }}",
                                style = MaterialTheme.typography.headlineSmall,
                                color = SeaMobileColors.OnSurface,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                            Text(
                                text = "Senior Sales Executive • North Region",
                                style = MaterialTheme.typography.labelSmall,
                                color = SeaMobileColors.OnSurfaceVariant,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                    }

                    Surface(
                        color = SeaMobileColors.SurfaceContainer,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.size(40.dp),
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = AppIcons.Notifications,
                                contentDescription = "Notifications",
                                tint = SeaMobileColors.OnSurfaceVariant,
                                modifier = Modifier.size(20.dp),
                            )
                            Box(
                                modifier = Modifier
                                    .align(Alignment.TopEnd)
                                    .offset(x = (-8).dp, y = 8.dp)
                                    .size(8.dp)
                                    .clip(CircleShape)
                                    .background(SeaMobileColors.Error),
                            )
                        }
                    }
                }
            }
        }

        // 2. Realtime Sync Pill
        item {
            Surface(
                color = SeaMobileColors.SurfaceContainerLow,
                shape = RoundedCornerShape(10.dp),
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp, vertical = 8.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        PulsingStatusDot(size = 8.dp)
                        Text(
                            text = "Odoo 20 Live Database",
                            style = MaterialTheme.typography.labelSmall,
                            color = SeaMobileColors.OnSurfaceVariant,
                        )
                    }
                    Text(
                        text = if (isSyncing) "Syncing..." else "● $totalProductCount ${activeSource ?: "Odoo"} products",
                        style = MaterialTheme.typography.labelSmall,
                        color = SeaMobileColors.Primary,
                        fontWeight = FontWeight.SemiBold,
                    )
                }
            }
        }

        // 3. Hero Section & Scanner Search Bar
        item {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Column {
                    Text(
                        text = "Discover Products",
                        style = MaterialTheme.typography.headlineLarge,
                        color = SeaMobileColors.OnSurface,
                    )
                    Text(
                        text = "Find the products you need & create quotes in seconds",
                        style = MaterialTheme.typography.bodySmall,
                        color = SeaMobileColors.OnSurfaceVariant,
                    )
                }

                Surface(
                    color = SeaMobileColors.SurfaceContainerLowest,
                    shape = RoundedCornerShape(12.dp),
                    shadowElevation = 2.dp,
                    border = BorderStroke(1.dp, SeaMobileColors.HairlineBorder),
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .padding(start = 14.dp, end = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Icon(
                            imageVector = AppIcons.Search,
                            contentDescription = "Search",
                            tint = SeaMobileColors.OnSurfaceVariant,
                            modifier = Modifier.size(20.dp),
                        )
                        Spacer(modifier = Modifier.width(10.dp))
                        Box(modifier = Modifier.weight(1f)) {
                            if (searchText.isEmpty()) {
                                Text(
                                    text = "Search by product name, SKU, or barcode...",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = SeaMobileColors.Outline,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                            }
                            BasicTextField(
                                value = searchText,
                                onValueChange = { searchText = it },
                                singleLine = true,
                                cursorBrush = SolidColor(SeaMobileColors.Primary),
                                textStyle = MaterialTheme.typography.bodySmall.copy(color = SeaMobileColors.OnSurface),
                                modifier = Modifier.fillMaxWidth(),
                            )
                        }
                        if (searchText.isNotEmpty()) {
                            Box(
                                modifier = Modifier
                                    .size(32.dp)
                                    .clip(RoundedCornerShape(8.dp))
                                    .clickable { onSearchSubmit(searchText) },
                                contentAlignment = Alignment.Center,
                            ) {
                                Icon(
                                    imageVector = AppIcons.ArrowForward,
                                    contentDescription = "Go",
                                    tint = SeaMobileColors.Primary,
                                    modifier = Modifier.size(18.dp),
                                )
                            }
                        }
                        Spacer(modifier = Modifier.width(4.dp))
                        Box(
                            modifier = Modifier
                                .size(36.dp)
                                .clip(RoundedCornerShape(8.dp))
                                .background(SeaMobileColors.SurfaceContainerHigh)
                                .clickable { onSearchSubmit(searchText) },
                            contentAlignment = Alignment.Center,
                        ) {
                            Icon(
                                imageVector = AppIcons.Barcode,
                                contentDescription = "Barcode Scanner",
                                tint = SeaMobileColors.Primary,
                                modifier = Modifier.size(18.dp),
                            )
                        }
                    }
                }
            }
        }

        // 4. Horizontal Categories
        item {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        Icon(
                            imageVector = AppIcons.Category,
                            contentDescription = null,
                            tint = SeaMobileColors.Primary,
                            modifier = Modifier.size(18.dp),
                        )
                        Text(
                            text = "Categories",
                            style = MaterialTheme.typography.headlineSmall,
                            color = SeaMobileColors.OnSurface,
                        )
                    }
                    Text(
                        text = "View all",
                        style = MaterialTheme.typography.labelMedium,
                        color = SeaMobileColors.Secondary,
                        modifier = Modifier.clickable(onClick = onViewAllCategories),
                    )
                }

                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    items(homeCategories, key = { it.id }) { category ->
                        CategoryTile(
                            category = category,
                            onClick = { onCategoryClick(category.name) },
                        )
                    }
                }
            }
        }

        // 5. Promotions Banner Card
        item {
            Surface(
                color = SeaMobileColors.Primary,
                shape = RoundedCornerShape(16.dp),
                shadowElevation = 4.dp,
            ) {
                Box(modifier = Modifier.fillMaxWidth()) {
                    Box(
                        modifier = Modifier
                            .align(Alignment.BottomEnd)
                            .offset(x = 24.dp, y = 24.dp)
                            .size(120.dp)
                            .clip(CircleShape)
                            .background(SeaMobileColors.SecondaryContainer.copy(alpha = 0.2f)),
                    )

                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Surface(
                                color = SeaMobileColors.SecondaryContainer,
                                shape = RoundedCornerShape(999.dp),
                            ) {
                                Text(
                                    text = "SPECIAL OFFER",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = SeaMobileColors.OnSecondaryContainer,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                                )
                            }

                            Surface(
                                color = SeaMobileColors.OnPrimary.copy(alpha = 0.14f),
                                shape = RoundedCornerShape(6.dp),
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                                ) {
                                    Icon(
                                        imageVector = AppIcons.Schedule,
                                        contentDescription = null,
                                        tint = SeaMobileColors.OnPrimary,
                                        modifier = Modifier.size(13.dp),
                                    )
                                    Text(
                                        text = "Expires in 2 days",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = SeaMobileColors.OnPrimary,
                                    )
                                }
                            }
                        }

                        Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                            Text(
                                text = "Up to 20% OFF Enterprise Hardware",
                                style = MaterialTheme.typography.headlineSmall,
                                color = SeaMobileColors.OnPrimary,
                                fontWeight = FontWeight.Bold,
                            )
                            Text(
                                text = "Equip commercial workstations with verified Odoo bulk tier pricing.",
                                style = MaterialTheme.typography.bodySmall,
                                color = SeaMobileColors.PrimaryFixedDim,
                            )
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Surface(
                                color = SeaMobileColors.OnPrimary.copy(alpha = 0.15f),
                                shape = RoundedCornerShape(8.dp),
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                                ) {
                                    Text(
                                        text = "CODE",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = SeaMobileColors.PrimaryFixed,
                                    )
                                    Text(
                                        text = "ODOO20SALE",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = SeaMobileColors.OnPrimary,
                                        fontWeight = FontWeight.Bold,
                                    )
                                }
                            }

                            Surface(
                                color = SeaMobileColors.SurfaceContainerLowest,
                                shape = RoundedCornerShape(8.dp),
                                modifier = Modifier
                                    .clip(RoundedCornerShape(8.dp))
                                    .clickable(onClick = onApplyPromoClick),
                            ) {
                                Text(
                                    text = "Apply to Quote",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = SeaMobileColors.Primary,
                                    fontWeight = FontWeight.SemiBold,
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                                )
                            }
                        }
                    }
                }
            }
        }

        // 6. Featured Products Header
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    Icon(
                        imageVector = AppIcons.Inventory,
                        contentDescription = null,
                        tint = SeaMobileColors.Primary,
                        modifier = Modifier.size(18.dp),
                    )
                    Text(
                        text = if (!activeSource.isNullOrBlank()) "Odoo 20 • $activeSource" else "Odoo 20 Products",
                        style = MaterialTheme.typography.headlineSmall,
                        color = SeaMobileColors.OnSurface,
                    )
                }
                Text(
                    text = if (totalProductCount > 0) "View all ($totalProductCount)" else "${featuredProducts.size} items",
                    style = MaterialTheme.typography.labelSmall,
                    color = SeaMobileColors.Secondary,
                    modifier = Modifier.clickable(onClick = onViewAllCategories),
                )
            }
        }

        // 7. Featured 2-Column Product Rows
        if (productRows.isEmpty()) {
            item {
                Surface(
                    color = SeaMobileColors.SurfaceContainerLow,
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Column(
                        modifier = Modifier.padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        Text(
                            text = if (isSyncing) "Loading products from Odoo 20..." else "No products loaded yet",
                            style = MaterialTheme.typography.headlineSmall,
                            color = SeaMobileColors.OnSurface,
                        )
                        Text(
                            text = "Tap the Sync icon at the top to refresh product.template from Odoo.",
                            style = MaterialTheme.typography.bodySmall,
                            color = SeaMobileColors.OnSurfaceVariant,
                        )
                    }
                }
            }
        } else {
            items(productRows) { rowProducts ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    rowProducts.forEach { product ->
                        ProductGridCard(
                            product = product,
                            isFavorite = product.id in favoriteIds,
                            isJustAdded = justAddedProductId == product.id,
                            showSkuBadge = false,
                            onCardClick = { onProductClick(product) },
                            onFavoriteClick = { onToggleFavorite(product.id) },
                            onAddClick = { onAddToCart(product) },
                            modifier = Modifier.weight(1f),
                        )
                    }
                    if (rowProducts.size == 1) {
                        Spacer(modifier = Modifier.weight(1f))
                    }
                }
            }
        }

        // 8. Bottom Quick-Quote Action Strip
        item {
            Surface(
                color = SeaMobileColors.SurfaceContainerHighest,
                shape = RoundedCornerShape(16.dp),
                shadowElevation = 2.dp,
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(14.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        modifier = Modifier.weight(1f),
                    ) {
                        Box(
                            modifier = Modifier
                                .size(38.dp)
                                .clip(RoundedCornerShape(10.dp))
                                .background(SeaMobileColors.Primary),
                            contentAlignment = Alignment.Center,
                        ) {
                            Icon(
                                imageVector = AppIcons.RequestQuote,
                                contentDescription = null,
                                tint = SeaMobileColors.OnPrimary,
                                modifier = Modifier.size(20.dp),
                            )
                        }
                        Column {
                            Text(
                                text = "Active Draft Quotation",
                                style = MaterialTheme.typography.labelMedium,
                                color = SeaMobileColors.OnSurface,
                                fontWeight = FontWeight.SemiBold,
                            )
                            Text(
                                text = "$cartItemCount items • Total: ${formatVnd(cartTotalVnd)}",
                                style = MaterialTheme.typography.labelSmall,
                                color = SeaMobileColors.OnSurfaceVariant,
                            )
                        }
                    }

                    Surface(
                        color = SeaMobileColors.Primary,
                        shape = RoundedCornerShape(8.dp),
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .clickable(onClick = onReviewQuoteClick),
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp),
                        ) {
                            Text(
                                text = "Review",
                                style = MaterialTheme.typography.labelMedium,
                                color = SeaMobileColors.OnPrimary,
                                fontWeight = FontWeight.SemiBold,
                            )
                            Icon(
                                imageVector = AppIcons.ArrowForward,
                                contentDescription = null,
                                tint = SeaMobileColors.OnPrimary,
                                modifier = Modifier.size(15.dp),
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun CategoryTile(
    category: CategoryItem,
    onClick: () -> Unit,
) {
    val icon = when (category.id) {
        "electronics" -> AppIcons.Inventory
        "office" -> AppIcons.RequestQuote
        "furniture" -> AppIcons.Warehouse
        "accessories" -> AppIcons.Category
        else -> AppIcons.Tune
    }

    Surface(
        color = SeaMobileColors.SurfaceContainerLowest,
        shape = RoundedCornerShape(14.dp),
        border = BorderStroke(1.dp, SeaMobileColors.HairlineBorder),
        shadowElevation = 2.dp,
        modifier = Modifier
            .width(96.dp)
            .clip(RoundedCornerShape(14.dp))
            .clickable(onClick = onClick),
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .clip(CircleShape)
                    .background(SeaMobileColors.SurfaceContainerHigh),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = category.name,
                    tint = SeaMobileColors.Primary,
                    modifier = Modifier.size(20.dp),
                )
            }
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = category.name,
                style = MaterialTheme.typography.labelMedium,
                color = SeaMobileColors.OnSurface,
                fontWeight = FontWeight.SemiBold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Text(
                text = "${category.itemCount} items",
                style = MaterialTheme.typography.labelSmall,
                color = SeaMobileColors.OnSurfaceVariant,
            )
        }
    }
}
