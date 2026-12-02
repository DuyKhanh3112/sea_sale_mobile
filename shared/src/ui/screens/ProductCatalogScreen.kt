package com.example.seasalemobile.ui.screens

import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import com.example.seasalemobile.ui.components.ProductGridCard
import com.example.seasalemobile.ui.components.PulsingStatusDot
import com.example.seasalemobile.ui.icons.AppIcons
import com.example.seasalemobile.ui.model.CategoryItem
import com.example.seasalemobile.ui.model.ProductItem
import com.example.seasalemobile.ui.theme.SeaMobileColors
import kotlinx.coroutines.delay

private enum class CatalogSort(val label: String) {
    RECOMMENDED("Odoo Default"),
    PRICE_LOW("Price: Low to High"),
    PRICE_HIGH("Price: High to Low"),
}

@Composable
fun ProductCatalogScreen(
    allProducts: List<ProductItem>,
    categories: List<CategoryItem>,
    totalProductCount: Int,
    activeRemoteQuery: String,
    activeSource: String?,
    hasMoreProducts: Boolean,
    isLoadingProducts: Boolean,
    initialQuery: String,
    initialCategory: String,
    favoriteIds: Set<String>,
    justAddedProductId: String?,
    onSelectSource: (String?) -> Unit,
    onSearchOdoo: (String) -> Unit,
    onLoadMore: () -> Unit,
    onProductClick: (ProductItem) -> Unit,
    onToggleFavorite: (String) -> Unit,
    onAddToCart: (ProductItem) -> Unit,
    modifier: Modifier = Modifier,
) {
    var searchQuery by remember(initialQuery) { mutableStateOf(initialQuery) }
    var selectedCategory by remember(initialCategory) { mutableStateOf(initialCategory) }
    var inStockOnly by remember { mutableStateOf(false) }
    var sortMode by remember { mutableStateOf(CatalogSort.RECOMMENDED) }

    LaunchedEffect(searchQuery) {
        if (searchQuery.trim() != activeRemoteQuery.trim()) {
            delay(380)
            onSearchOdoo(searchQuery.trim())
        }
    }

    val filteredProducts = remember(allProducts, searchQuery, selectedCategory, inStockOnly, sortMode) {
        allProducts
            .filter { product ->
                val matchesCat = selectedCategory == "All" || product.category.equals(selectedCategory, ignoreCase = true)
                val matchesStock = !inStockOnly || product.stockQty > 0
                val q = searchQuery.trim()
                val matchesQuery = q.isEmpty() ||
                    product.name.contains(q, ignoreCase = true) ||
                    product.sku.contains(q, ignoreCase = true) ||
                    product.barcode.contains(q, ignoreCase = true) ||
                    product.category.contains(q, ignoreCase = true)
                matchesCat && matchesStock && matchesQuery
            }
            .let { list ->
                when (sortMode) {
                    CatalogSort.RECOMMENDED -> list
                    CatalogSort.PRICE_LOW -> list.sortedBy { it.priceVnd }
                    CatalogSort.PRICE_HIGH -> list.sortedByDescending { it.priceVnd }
                }
            }
    }

    val productRows = remember(filteredProducts) { filteredProducts.chunked(2) }
    val activeFilterCount = (if (inStockOnly) 1 else 0) + (if (selectedCategory != "All") 1 else 0)

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(SeaMobileColors.Surface),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        // 1. Live Sync Micro-Banner
        item {
            Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                Surface(
                    color = SeaMobileColors.SurfaceContainerLow,
                    shape = RoundedCornerShape(999.dp),
                    shadowElevation = 1.dp,
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        Icon(
                            imageVector = AppIcons.Sync,
                            contentDescription = null,
                            tint = SeaMobileColors.Secondary,
                            modifier = Modifier.size(13.dp),
                        )
                        Text(
                            text = if (isLoadingProducts) {
                                "Fetching products from Odoo 20..."
                            } else {
                                "Odoo 20 Live Sync • ${allProducts.size} / $totalProductCount loaded"
                            },
                            style = MaterialTheme.typography.labelSmall,
                            color = SeaMobileColors.Secondary,
                        )
                    }
                }
            }
        }

        // 2. Header Title & ERP Count Meta
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Bottom,
            ) {
                Column {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Text(
                            text = "Products",
                            style = MaterialTheme.typography.headlineLarge,
                            color = SeaMobileColors.OnSurface,
                        )
                        Surface(
                            color = SeaMobileColors.PrimaryFixed,
                            shape = RoundedCornerShape(999.dp),
                        ) {
                            Text(
                                text = "Live",
                                style = MaterialTheme.typography.labelSmall,
                                color = SeaMobileColors.OnPrimaryFixed,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp),
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(3.dp))
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(5.dp),
                    ) {
                        Icon(
                            imageVector = AppIcons.Database,
                            contentDescription = null,
                            tint = SeaMobileColors.Primary,
                            modifier = Modifier.size(14.dp),
                        )
                        Text(
                            text = if (!activeSource.isNullOrBlank()) {
                                "$totalProductCount Products (Source: $activeSource)"
                            } else {
                                "$totalProductCount Products in Odoo product.template"
                            },
                            style = MaterialTheme.typography.labelMedium,
                            color = SeaMobileColors.OnSurfaceVariant,
                        )
                    }
                }

                Surface(
                    color = SeaMobileColors.SurfaceContainer,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.size(38.dp),
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        if (isLoadingProducts) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(18.dp),
                                strokeWidth = 2.dp,
                                color = SeaMobileColors.Primary,
                            )
                        } else {
                            Icon(
                                imageVector = AppIcons.GridView,
                                contentDescription = "Grid View",
                                tint = SeaMobileColors.OnSurfaceVariant,
                                modifier = Modifier.size(18.dp),
                            )
                        }
                    }
                }
            }
        }

        // 3. Search & Barcode Action
        item {
            Surface(
                color = SeaMobileColors.SurfaceContainerLowest,
                shape = RoundedCornerShape(12.dp),
                shadowElevation = 2.dp,
                border = BorderStroke(1.dp, SeaMobileColors.HairlineBorder),
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(46.dp)
                        .padding(start = 12.dp, end = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Icon(
                        imageVector = AppIcons.Search,
                        contentDescription = null,
                        tint = SeaMobileColors.OnSurfaceVariant,
                        modifier = Modifier.size(19.dp),
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Box(modifier = Modifier.weight(1f)) {
                        if (searchQuery.isEmpty()) {
                            Text(
                                text = "Search Odoo SKU, name, barcode...",
                                style = MaterialTheme.typography.bodyMedium,
                                color = SeaMobileColors.Outline,
                            )
                        }
                        BasicTextField(
                            value = searchQuery,
                            onValueChange = { searchQuery = it },
                            singleLine = true,
                            cursorBrush = SolidColor(SeaMobileColors.Primary),
                            textStyle = MaterialTheme.typography.bodyMedium.copy(color = SeaMobileColors.OnSurface),
                            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                            keyboardActions = KeyboardActions(onSearch = { onSearchOdoo(searchQuery.trim()) }),
                            modifier = Modifier.fillMaxWidth(),
                        )
                    }
                    if (searchQuery.isNotEmpty()) {
                        Box(
                            modifier = Modifier
                                .size(28.dp)
                                .clip(CircleShape)
                                .clickable {
                                    searchQuery = ""
                                    onSearchOdoo("")
                                },
                            contentAlignment = Alignment.Center,
                        ) {
                            Icon(
                                imageVector = AppIcons.Close,
                                contentDescription = "Clear search",
                                tint = SeaMobileColors.OnSurfaceVariant,
                                modifier = Modifier.size(16.dp),
                            )
                        }
                    }
                    Spacer(modifier = Modifier.width(4.dp))
                    Box(
                        modifier = Modifier
                            .size(34.dp)
                            .clip(RoundedCornerShape(8.dp))
                            .background(SeaMobileColors.SurfaceContainerHigh)
                            .clickable { onSearchOdoo(searchQuery.trim()) },
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(
                            imageVector = AppIcons.Search,
                            contentDescription = "Search Odoo",
                            tint = SeaMobileColors.Primary,
                            modifier = Modifier.size(18.dp),
                        )
                    }
                }
            }
        }

        // 4. Filter & Sort Bar
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Surface(
                    color = if (inStockOnly) SeaMobileColors.Primary else SeaMobileColors.PrimaryContainer,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .clip(RoundedCornerShape(12.dp))
                        .clickable { inStockOnly = !inStockOnly },
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        Icon(
                            imageVector = AppIcons.Tune,
                            contentDescription = null,
                            tint = SeaMobileColors.OnPrimary,
                            modifier = Modifier.size(16.dp),
                        )
                        Text(
                            text = "In Stock (>0)",
                            style = MaterialTheme.typography.labelMedium,
                            color = SeaMobileColors.OnPrimary,
                        )
                        if (activeFilterCount > 0) {
                            Box(
                                modifier = Modifier
                                    .size(18.dp)
                                    .clip(CircleShape)
                                    .background(SeaMobileColors.SecondaryContainer),
                                contentAlignment = Alignment.Center,
                            ) {
                                Text(
                                    text = activeFilterCount.toString(),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = SeaMobileColors.OnSecondaryContainer,
                                )
                            }
                        }
                    }
                }

                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Surface(
                        color = SeaMobileColors.SurfaceContainerLow,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .clip(RoundedCornerShape(12.dp))
                            .clickable {
                                val next = (sortMode.ordinal + 1) % CatalogSort.entries.size
                                sortMode = CatalogSort.entries[next]
                            },
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp),
                        ) {
                            Text(
                                text = "Sort: ${sortMode.label}",
                                style = MaterialTheme.typography.labelMedium,
                                color = SeaMobileColors.OnSurface,
                            )
                        }
                    }
                }
            }
        }

        // 5. Source & Category Pills (Real Odoo sources + categories)
        item {
            val sources = listOf<Pair<String, String?>>(
                "Haravan" to "Haravan",
                "All Sources" to null,
                "Odoo" to "Odoo",
                "Shopee" to "Shopee",
            )
            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                items(sources, key = { it.first }) { (label, sourceValue) ->
                    val selected = activeSource.equals(sourceValue, ignoreCase = true) ||
                        (activeSource == null && sourceValue == null)
                    Surface(
                        color = if (selected) SeaMobileColors.Secondary else SeaMobileColors.SurfaceContainerLow,
                        shape = RoundedCornerShape(999.dp),
                        modifier = Modifier
                            .clip(RoundedCornerShape(999.dp))
                            .clickable(enabled = !isLoadingProducts) { onSelectSource(sourceValue) },
                    ) {
                        Text(
                            text = "Source: $label",
                            style = MaterialTheme.typography.labelMedium,
                            color = if (selected) SeaMobileColors.OnSecondary else SeaMobileColors.OnSurfaceVariant,
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 7.dp),
                        )
                    }
                }
            }
        }

        if (categories.isNotEmpty()) {
            item {
                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    items(categories, key = { it.id }) { cat ->
                        val selected = selectedCategory.equals(cat.name, ignoreCase = true)
                        Surface(
                            color = if (selected) SeaMobileColors.Primary else SeaMobileColors.SurfaceContainerLow,
                            shape = RoundedCornerShape(999.dp),
                            modifier = Modifier
                                .clip(RoundedCornerShape(999.dp))
                                .clickable { selectedCategory = cat.name },
                        ) {
                            Text(
                                text = "${cat.name} (${cat.itemCount})",
                                style = MaterialTheme.typography.labelMedium,
                                color = if (selected) SeaMobileColors.OnPrimary else SeaMobileColors.OnSurfaceVariant,
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 7.dp),
                            )
                        }
                    }
                }
            }
        }

        // 6. Active Filter Badges
        if (activeFilterCount > 0 || searchQuery.isNotEmpty()) {
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    Text(
                        text = "ACTIVE:",
                        style = MaterialTheme.typography.labelSmall,
                        color = SeaMobileColors.OnSurfaceVariant,
                    )
                    if (inStockOnly) {
                        ActiveFilterChip(
                            label = "In Stock (>0)",
                            onRemove = { inStockOnly = false },
                        )
                    }
                    if (selectedCategory != "All") {
                        ActiveFilterChip(
                            label = selectedCategory,
                            onRemove = { selectedCategory = "All" },
                        )
                    }
                    Text(
                        text = "Reset",
                        style = MaterialTheme.typography.labelSmall,
                        color = SeaMobileColors.Secondary,
                        textDecoration = TextDecoration.Underline,
                        modifier = Modifier
                            .padding(start = 4.dp)
                            .clickable {
                                inStockOnly = false
                                selectedCategory = "All"
                                searchQuery = ""
                                onSearchOdoo("")
                            },
                    )
                }
            }
        }

        // 7. Product Grid (2 columns)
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
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Text(
                            text = if (isLoadingProducts) "Loading Odoo 20 products..." else "No matching products",
                            style = MaterialTheme.typography.headlineSmall,
                            color = SeaMobileColors.OnSurface,
                        )
                        Text(
                            text = if (inStockOnly) {
                                "Current Odoo products have 0 on-hand stock. Disable 'In Stock (>0)' to view orderable items."
                            } else {
                                "Try clearing filters or searching another SKU or product name."
                            },
                            style = MaterialTheme.typography.bodySmall,
                            color = SeaMobileColors.OnSurfaceVariant,
                        )
                        if (inStockOnly || selectedCategory != "All" || searchQuery.isNotEmpty()) {
                            Surface(
                                color = SeaMobileColors.Primary,
                                shape = RoundedCornerShape(8.dp),
                                modifier = Modifier
                                    .clip(RoundedCornerShape(8.dp))
                                    .clickable {
                                        inStockOnly = false
                                        selectedCategory = "All"
                                        searchQuery = ""
                                        onSearchOdoo("")
                                    },
                            ) {
                                Text(
                                    text = "Show All Products",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = SeaMobileColors.OnPrimary,
                                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
                                )
                            }
                        }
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
                            showSkuBadge = true,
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

        // 8. Pagination & ERP Backend Context Bar
        item {
            Surface(
                color = SeaMobileColors.SurfaceContainerLow,
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        PulsingStatusDot(color = SeaMobileColors.SecondaryContainer, size = 8.dp)
                        Text(
                            text = "Showing ${filteredProducts.size} of $totalProductCount total in Odoo",
                            style = MaterialTheme.typography.labelMedium,
                            color = SeaMobileColors.OnSurface,
                            fontWeight = FontWeight.Medium,
                        )
                    }
                    Text(
                        text = "Odoo product.template • Live JSON-RPC",
                        style = MaterialTheme.typography.bodySmall,
                        color = SeaMobileColors.OnSurfaceVariant,
                    )
                    if (hasMoreProducts) {
                        Spacer(modifier = Modifier.height(2.dp))
                        Surface(
                            color = SeaMobileColors.SurfaceContainer,
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .clip(RoundedCornerShape(12.dp))
                                .clickable(enabled = !isLoadingProducts, onClick = onLoadMore),
                        ) {
                            Text(
                                text = if (isLoadingProducts) {
                                    "Loading..."
                                } else {
                                    "Load More from Odoo (${allProducts.size}/$totalProductCount)"
                                },
                                style = MaterialTheme.typography.labelMedium,
                                color = SeaMobileColors.Primary,
                                modifier = Modifier.padding(horizontal = 16.dp, vertical = 9.dp),
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ActiveFilterChip(
    label: String,
    onRemove: () -> Unit,
) {
    Surface(
        color = SeaMobileColors.SurfaceContainerHigh,
        shape = RoundedCornerShape(8.dp),
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = SeaMobileColors.OnSurface,
            )
            Icon(
                imageVector = AppIcons.Close,
                contentDescription = "Remove $label",
                tint = SeaMobileColors.OnSurfaceVariant,
                modifier = Modifier
                    .size(13.dp)
                    .clickable(onClick = onRemove),
            )
        }
    }
}
