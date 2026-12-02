package com.example.seasalemobile.ui.screens

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.seasalemobile.network.OdooStockQuantDto
import com.example.seasalemobile.ui.components.ProductMedia
import com.example.seasalemobile.ui.components.PulsingStatusDot
import com.example.seasalemobile.ui.components.SeaMobileLogoMark
import com.example.seasalemobile.ui.icons.AppIcons
import com.example.seasalemobile.ui.model.ProductItem
import com.example.seasalemobile.ui.model.formatVnd
import com.example.seasalemobile.ui.theme.SeaMobileColors
import kotlinx.coroutines.delay
import kotlin.time.Duration.Companion.milliseconds

private enum class DetailSpecTab(val title: String) {
    OVERVIEW("Overview"),
    SPECS("Tech Specs"),
    STOCK("Odoo Stock"),
}

@Composable
fun ProductDetailsScreen(
    product: ProductItem,
    stockQuants: List<OdooStockQuantDto> = emptyList(),
    isLoadingDetail: Boolean = false,
    isFavorite: Boolean,
    cartCount: Int = 0,
    onBack: () -> Unit,
    onOpenCart: () -> Unit = {},
    onToggleFavorite: () -> Unit,
    onAddToCart: (quantity: Int, variantSummary: String) -> Unit,
    onBuyNowQuote: (quantity: Int, variantSummary: String) -> Unit,
) {
    var selectedSwitch by remember(product.id) { mutableStateOf(product.switchOptions.firstOrNull().orEmpty()) }
    var selectedConn by remember(product.id) { mutableStateOf(product.connectivityOptions.firstOrNull().orEmpty()) }
    var selectedFinish by remember(product.id) { mutableStateOf(product.finishes.firstOrNull()?.first.orEmpty()) }
    var quantity by remember(product.id) { mutableIntStateOf(if (product.canAddToQuote) 1 else 0) }
    var activeSpecTab by remember { mutableStateOf(DetailSpecTab.OVERVIEW) }
    val maxQty = if (product.stockQty > 0) product.stockQty else 999

    var justAdded by remember { mutableStateOf(false) }
    var lastAddedQty by remember { mutableIntStateOf(0) }
    var addPulseKey by remember { mutableIntStateOf(0) }
    val cartButtonScale = remember { Animatable(1f) }
    val cartBadgeScale = remember { Animatable(1f) }

    LaunchedEffect(addPulseKey) {
        if (addPulseKey > 0) {
            justAdded = true
            cartButtonScale.snapTo(0.90f)
            cartButtonScale.animateTo(
                targetValue = 1.07f,
                animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy, stiffness = Spring.StiffnessMedium),
            )
            cartButtonScale.animateTo(
                targetValue = 1f,
                animationSpec = spring(dampingRatio = Spring.DampingRatioNoBouncy, stiffness = Spring.StiffnessMediumLow),
            )
            delay(1300.milliseconds)
            justAdded = false
        }
    }

    LaunchedEffect(cartCount) {
        if (cartCount > 0) {
            cartBadgeScale.snapTo(0.75f)
            cartBadgeScale.animateTo(
                targetValue = 1.25f,
                animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy, stiffness = Spring.StiffnessMedium),
            )
            cartBadgeScale.animateTo(1f, animationSpec = tween(durationMillis = 160))
        }
    }

    val cartBtnBg by animateColorAsState(
        targetValue = if (justAdded) SeaMobileColors.Emerald600 else SeaMobileColors.SurfaceContainerLow,
        animationSpec = tween(durationMillis = 220),
    )
    val cartBtnContentColor by animateColorAsState(
        targetValue = if (justAdded) Color.White else SeaMobileColors.Primary,
        animationSpec = tween(durationMillis = 220),
    )

    val variantSummary = remember(selectedSwitch, selectedConn, selectedFinish) {
        listOf(selectedSwitch, selectedConn, selectedFinish)
            .filter { it.isNotBlank() }
            .joinToString(" • ")
    }

    Scaffold(
        containerColor = SeaMobileColors.Surface,
        topBar = {
            Surface(
                color = SeaMobileColors.SurfaceContainerLowest.copy(alpha = 0.96f),
                shadowElevation = 2.dp,
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .statusBarsPadding()
                        .height(58.dp)
                        .padding(horizontal = 12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Box(
                            modifier = Modifier
                                .size(40.dp)
                                .clip(RoundedCornerShape(10.dp))
                                .clickable(onClick = onBack),
                            contentAlignment = Alignment.Center,
                        ) {
                            Icon(
                                imageVector = AppIcons.ArrowBack,
                                contentDescription = "Go back",
                                tint = SeaMobileColors.OnSurface,
                                modifier = Modifier.size(22.dp),
                            )
                        }
                        SeaMobileLogoMark(modifier = Modifier.size(28.dp))
                        Text(
                            text = "Product Details",
                            style = MaterialTheme.typography.headlineSmall,
                            color = SeaMobileColors.OnSurface,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        Box(
                            modifier = Modifier
                                .size(38.dp)
                                .clip(RoundedCornerShape(10.dp))
                                .background(SeaMobileColors.SurfaceContainerLow)
                                .clickable(onClick = onOpenCart),
                            contentAlignment = Alignment.Center,
                        ) {
                            Icon(
                                imageVector = AppIcons.ShoppingCart,
                                contentDescription = "Open Cart",
                                tint = SeaMobileColors.Primary,
                                modifier = Modifier.size(20.dp),
                            )
                            if (cartCount > 0) {
                                Box(
                                    modifier = Modifier
                                        .align(Alignment.TopEnd)
                                        .offset(x = 2.dp, y = (-2).dp)
                                        .graphicsLayer {
                                            scaleX = cartBadgeScale.value
                                            scaleY = cartBadgeScale.value
                                        }
                                        .clip(CircleShape)
                                        .background(SeaMobileColors.Rose600)
                                        .padding(horizontal = 5.dp, vertical = 1.dp),
                                    contentAlignment = Alignment.Center,
                                ) {
                                    Text(
                                        text = cartCount.toString(),
                                        color = Color.White,
                                        fontSize = 9.sp,
                                        fontWeight = FontWeight.Bold,
                                        lineHeight = 10.sp,
                                    )
                                }
                            }
                        }

                        Box(
                            modifier = Modifier
                                .size(34.dp)
                                .clip(CircleShape)
                                .background(SeaMobileColors.PrimaryContainer)
                                .border(2.dp, SeaMobileColors.SurfaceContainerHigh, CircleShape),
                            contentAlignment = Alignment.Center,
                        ) {
                            Text(
                                text = "KH",
                                style = MaterialTheme.typography.labelSmall,
                                color = SeaMobileColors.OnPrimary,
                                fontWeight = FontWeight.Bold,
                            )
                        }
                    }
                }
            }
        },
        bottomBar = {
            Surface(
                color = SeaMobileColors.SurfaceContainerLowest.copy(alpha = 0.97f),
                shadowElevation = 12.dp,
                border = BorderStroke(1.dp, SeaMobileColors.HairlineBorder),
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .navigationBarsPadding()
                        .padding(horizontal = 16.dp, vertical = 12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Column(modifier = Modifier.padding(end = 12.dp)) {
                        Text(
                            text = "Subtotal",
                            style = MaterialTheme.typography.labelSmall,
                            color = SeaMobileColors.OnSurfaceVariant,
                        )
                        Text(
                            text = formatVnd(product.priceVnd * quantity.coerceAtLeast(1)),
                            style = MaterialTheme.typography.headlineSmall,
                            color = SeaMobileColors.Primary,
                            fontWeight = FontWeight.Bold,
                        )
                    }

                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Surface(
                            color = cartBtnBg,
                            shape = RoundedCornerShape(10.dp),
                            shadowElevation = if (justAdded) 4.dp else 0.dp,
                            modifier = Modifier
                                .height(46.dp)
                                .graphicsLayer {
                                    scaleX = cartButtonScale.value
                                    scaleY = cartButtonScale.value
                                }
                                .clip(RoundedCornerShape(10.dp))
                                .clickable(enabled = product.canAddToQuote) {
                                    val added = quantity.coerceAtLeast(1)
                                    lastAddedQty = added
                                    addPulseKey++
                                    onAddToCart(added, variantSummary)
                                },
                        ) {
                            AnimatedContent(
                                targetState = justAdded,
                                transitionSpec = {
                                    (fadeIn(tween(160)) + scaleIn(initialScale = 0.85f)) togetherWith
                                        (fadeOut(tween(120)) + scaleOut(targetScale = 0.85f))
                                },
                            ) { added ->
                                Row(
                                    modifier = Modifier
                                        .height(46.dp)
                                        .padding(horizontal = 14.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                                ) {
                                    Icon(
                                        imageVector = if (added) AppIcons.Check else AppIcons.ShoppingCart,
                                        contentDescription = "Add to Cart",
                                        tint = cartBtnContentColor,
                                        modifier = Modifier.size(18.dp),
                                    )
                                    Text(
                                        text = if (added) "Added!" else "Cart",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = cartBtnContentColor,
                                        fontWeight = FontWeight.SemiBold,
                                    )
                                }
                            }
                        }

                        Surface(
                            color = if (product.canAddToQuote) SeaMobileColors.Primary else SeaMobileColors.OutlineVariant,
                            shape = RoundedCornerShape(10.dp),
                            shadowElevation = 2.dp,
                            modifier = Modifier
                                .height(46.dp)
                                .clip(RoundedCornerShape(10.dp))
                                .clickable(enabled = product.canAddToQuote) {
                                    onBuyNowQuote(quantity.coerceAtLeast(1), variantSummary)
                                },
                        ) {
                            Box(
                                modifier = Modifier.padding(horizontal = 18.dp),
                                contentAlignment = Alignment.Center,
                            ) {
                                Text(
                                    text = if (product.canAddToQuote) "Order Now" else "Out of Stock",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = SeaMobileColors.OnPrimary,
                                )
                            }
                        }
                    }
                }
            }
        },
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
        ) {
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            // 1. Top Action Row
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Surface(
                        color = SeaMobileColors.SurfaceContainer,
                        shape = RoundedCornerShape(999.dp),
                        modifier = Modifier
                            .clip(RoundedCornerShape(999.dp))
                            .clickable(onClick = onBack),
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp),
                        ) {
                            Icon(
                                imageVector = AppIcons.ArrowBack,
                                contentDescription = null,
                                tint = SeaMobileColors.Primary,
                                modifier = Modifier.size(16.dp),
                            )
                            Text(
                                text = "Back",
                                style = MaterialTheme.typography.labelMedium,
                                color = SeaMobileColors.Primary,
                            )
                        }
                    }

                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Surface(
                            color = SeaMobileColors.SurfaceContainer,
                            shape = CircleShape,
                            shadowElevation = 2.dp,
                            modifier = Modifier
                                .size(40.dp)
                                .clip(CircleShape)
                                .clickable(onClick = onToggleFavorite),
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = if (isFavorite) AppIcons.FavoriteFilled else AppIcons.FavoriteOutline,
                                    contentDescription = "Favorite",
                                    tint = if (isFavorite) SeaMobileColors.Error else SeaMobileColors.OnSurfaceVariant,
                                    modifier = Modifier.size(20.dp),
                                )
                            }
                        }
                        Surface(
                            color = SeaMobileColors.SurfaceContainer,
                            shape = CircleShape,
                            shadowElevation = 2.dp,
                            modifier = Modifier.size(40.dp),
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = AppIcons.Share,
                                    contentDescription = "Share",
                                    tint = SeaMobileColors.OnSurface,
                                    modifier = Modifier.size(18.dp),
                                )
                            }
                        }
                    }
                }
            }

            // 2. Product Showcase Media
            item {
                Surface(
                    color = SeaMobileColors.SurfaceContainerLowest,
                    shape = RoundedCornerShape(16.dp),
                    shadowElevation = 4.dp,
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .aspectRatio(4f / 3f),
                    ) {
                        ProductMedia(
                            product = product,
                            dimmed = !product.canAddToQuote,
                            modifier = Modifier.fillMaxSize(),
                        )

                        Surface(
                            color = SeaMobileColors.SurfaceContainerLowest.copy(alpha = 0.92f),
                            shape = RoundedCornerShape(999.dp),
                            shadowElevation = 2.dp,
                            modifier = Modifier
                                .align(Alignment.TopStart)
                                .padding(12.dp),
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                            ) {
                                if (isLoadingDetail) {
                                    CircularProgressIndicator(
                                        modifier = Modifier.size(10.dp),
                                        strokeWidth = 1.5.dp,
                                        color = SeaMobileColors.Secondary,
                                    )
                                } else {
                                    PulsingStatusDot(color = SeaMobileColors.Secondary, size = 8.dp)
                                }
                                Text(
                                    text = if (isLoadingDetail) "Refreshing Odoo 20..." else "Odoo 20 Live",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = SeaMobileColors.OnSurface,
                                )
                            }
                        }
                    }
                }
            }

            // 3. Stock Availability Status Bar
            item {
                Surface(
                    color = SeaMobileColors.SurfaceContainerLowest,
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(1.dp, SeaMobileColors.HairlineBorder),
                    shadowElevation = 1.dp,
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(12.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            modifier = Modifier.weight(1f),
                        ) {
                            PulsingStatusDot(
                                color = when {
                                    product.stockQty > 0 -> SeaMobileColors.Secondary
                                    product.canAddToQuote -> SeaMobileColors.Amber700
                                    else -> SeaMobileColors.Error
                                },
                                size = 10.dp,
                            )
                            Text(
                                text = when {
                                    product.stockQty > 0 -> "${product.stockQty} ${product.uomName} available on-hand"
                                    !product.isStorable || product.productType == "service" ->
                                        "Orderable (${product.restockHint ?: "Non-storable"})"
                                    product.canAddToQuote -> "0 ${product.uomName} on-hand • Quote ready"
                                    else -> "Currently out of stock"
                                },
                                style = MaterialTheme.typography.labelMedium,
                                color = SeaMobileColors.OnSurface,
                                fontWeight = FontWeight.SemiBold,
                            )
                        }
                        Surface(
                            color = SeaMobileColors.SurfaceContainerHigh,
                            shape = RoundedCornerShape(999.dp),
                        ) {
                            Text(
                                text = product.uomName,
                                style = MaterialTheme.typography.labelSmall,
                                color = SeaMobileColors.Primary,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                            )
                        }
                    }
                }
            }

            // 4. SKU, Category & Identification + Title & Pricing
            item {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            Surface(
                                color = SeaMobileColors.SurfaceContainerHigh,
                                shape = RoundedCornerShape(999.dp),
                            ) {
                                Text(
                                    text = product.category,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = SeaMobileColors.OnPrimaryFixedVariant,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                                )
                            }
                            Surface(
                                color = SeaMobileColors.SurfaceContainer,
                                shape = RoundedCornerShape(999.dp),
                            ) {
                                Text(
                                    text = "SKU: ${product.sku}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = SeaMobileColors.OnSurfaceVariant,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                                )
                            }
                        }

                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp),
                        ) {
                            Icon(
                                imageVector = AppIcons.Barcode,
                                contentDescription = null,
                                tint = SeaMobileColors.OnSurfaceVariant,
                                modifier = Modifier.size(14.dp),
                            )
                            Text(
                                text = product.barcode,
                                style = MaterialTheme.typography.labelSmall,
                                color = SeaMobileColors.OnSurfaceVariant,
                            )
                        }
                    }

                    Text(
                        text = product.name,
                        style = MaterialTheme.typography.headlineLarge,
                        color = SeaMobileColors.OnSurface,
                    )

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Text(
                            text = formatVnd(product.priceVnd),
                            style = MaterialTheme.typography.headlineLarge,
                            color = SeaMobileColors.Primary,
                            fontWeight = FontWeight.Bold,
                        )
                        Surface(
                            color = SeaMobileColors.SurfaceContainer,
                            shape = RoundedCornerShape(6.dp),
                        ) {
                            Text(
                                text = "VAT 10% included (Odoo B2B list)",
                                style = MaterialTheme.typography.labelSmall,
                                color = SeaMobileColors.OnSurfaceVariant,
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 3.dp),
                            )
                        }
                    }
                }
            }

            // 5. Variant Configurations Card
            item {
                Surface(
                    color = SeaMobileColors.SurfaceContainerLowest,
                    shape = RoundedCornerShape(16.dp),
                    border = BorderStroke(1.dp, SeaMobileColors.HairlineBorder),
                    shadowElevation = 2.dp,
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(14.dp),
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            val hasOptions = product.switchOptions.isNotEmpty() ||
                                product.connectivityOptions.isNotEmpty() ||
                                product.finishes.isNotEmpty()
                            Text(
                                text = if (hasOptions) "Product Variants" else "Quotation Quantity",
                                style = MaterialTheme.typography.headlineSmall,
                                color = SeaMobileColors.OnSurface,
                            )
                            Text(
                                text = "odoo product.template",
                                style = MaterialTheme.typography.labelSmall,
                                color = SeaMobileColors.OnSurfaceVariant,
                            )
                        }

                        if (product.switchOptions.isNotEmpty()) {
                            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                Text(
                                    text = "Configuration",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = SeaMobileColors.OnSurface,
                                    fontWeight = FontWeight.SemiBold,
                                )
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                ) {
                                    product.switchOptions.forEach { option ->
                                        val selected = option == selectedSwitch
                                        Surface(
                                            color = if (selected) SeaMobileColors.Primary else SeaMobileColors.SurfaceContainerLow,
                                            shape = RoundedCornerShape(8.dp),
                                            modifier = Modifier
                                                .weight(1f)
                                                .clip(RoundedCornerShape(8.dp))
                                                .clickable { selectedSwitch = option },
                                        ) {
                                            Text(
                                                text = option,
                                                style = MaterialTheme.typography.labelMedium,
                                                color = if (selected) SeaMobileColors.OnPrimary else SeaMobileColors.OnSurface,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis,
                                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 9.dp),
                                            )
                                        }
                                    }
                                }
                            }
                        }

                        if (product.connectivityOptions.isNotEmpty()) {
                            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                Text(
                                    text = "Connectivity / Kit",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = SeaMobileColors.OnSurface,
                                    fontWeight = FontWeight.SemiBold,
                                )
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                ) {
                                    product.connectivityOptions.forEach { option ->
                                        val selected = option == selectedConn
                                        Surface(
                                            color = if (selected) SeaMobileColors.Primary else SeaMobileColors.SurfaceContainerLow,
                                            shape = RoundedCornerShape(8.dp),
                                            modifier = Modifier
                                                .weight(1f)
                                                .clip(RoundedCornerShape(8.dp))
                                                .clickable { selectedConn = option },
                                        ) {
                                            Text(
                                                text = option,
                                                style = MaterialTheme.typography.labelMedium,
                                                color = if (selected) SeaMobileColors.OnPrimary else SeaMobileColors.OnSurface,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis,
                                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 10.dp),
                                            )
                                        }
                                    }
                                }
                            }
                        }

                        if (product.finishes.isNotEmpty()) {
                            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                ) {
                                    Text(
                                        text = "Case Finish",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = SeaMobileColors.OnSurface,
                                        fontWeight = FontWeight.SemiBold,
                                    )
                                    Text(
                                        text = selectedFinish,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = SeaMobileColors.OnSurfaceVariant,
                                    )
                                }
                                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                                    product.finishes.forEach { (name, hexColor) ->
                                        val selected = name == selectedFinish
                                        val swatchColor = Color(hexColor)
                                        val isLight = hexColor == 0xFFF1F5F9L
                                        Box(
                                            modifier = Modifier
                                                .size(36.dp)
                                                .clip(CircleShape)
                                                .background(swatchColor)
                                                .border(
                                                    width = if (selected) 2.dp else 1.dp,
                                                    color = if (selected) SeaMobileColors.SecondaryAccent else SeaMobileColors.OutlineVariant,
                                                    shape = CircleShape,
                                                )
                                                .clickable { selectedFinish = name },
                                            contentAlignment = Alignment.Center,
                                        ) {
                                            if (selected) {
                                                Icon(
                                                    imageVector = AppIcons.Check,
                                                    contentDescription = name,
                                                    tint = if (isLight) SeaMobileColors.OnSurface else Color.White,
                                                    modifier = Modifier.size(16.dp),
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }

                        // Order Quantity Stepper
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Column {
                                Text(
                                    text = "Order Quantity",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = SeaMobileColors.OnSurface,
                                    fontWeight = FontWeight.SemiBold,
                                )
                                Text(
                                    text = if (product.stockQty > 0) {
                                        "On-hand: ${product.stockQty} ${product.uomName}"
                                    } else {
                                        "Unit: ${product.uomName} • Quote ready"
                                    },
                                    style = MaterialTheme.typography.labelSmall,
                                    color = SeaMobileColors.OnSurfaceVariant,
                                )
                            }

                            Surface(
                                color = SeaMobileColors.SurfaceContainer,
                                shape = RoundedCornerShape(10.dp),
                            ) {
                                Row(
                                    modifier = Modifier.padding(4.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(32.dp)
                                            .clip(RoundedCornerShape(8.dp))
                                            .background(SeaMobileColors.SurfaceContainerLowest)
                                            .clickable(enabled = quantity > 1) { quantity-- },
                                        contentAlignment = Alignment.Center,
                                    ) {
                                        Icon(
                                            imageVector = AppIcons.Remove,
                                            contentDescription = "Decrease",
                                            tint = SeaMobileColors.OnSurface,
                                            modifier = Modifier.size(16.dp),
                                        )
                                    }
                                    Text(
                                        text = quantity.toString(),
                                        style = MaterialTheme.typography.headlineSmall,
                                        color = SeaMobileColors.OnSurface,
                                        modifier = Modifier.padding(horizontal = 14.dp),
                                    )
                                    Box(
                                        modifier = Modifier
                                            .size(32.dp)
                                            .clip(RoundedCornerShape(8.dp))
                                            .background(SeaMobileColors.SurfaceContainerLowest)
                                            .clickable(enabled = quantity < maxQty && product.canAddToQuote) { quantity++ },
                                        contentAlignment = Alignment.Center,
                                    ) {
                                        Icon(
                                            imageVector = AppIcons.Add,
                                            contentDescription = "Increase",
                                            tint = SeaMobileColors.OnSurface,
                                            modifier = Modifier.size(16.dp),
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // 6. Tabbed Specifications
            item {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Surface(
                        color = SeaMobileColors.SurfaceContainer,
                        shape = RoundedCornerShape(12.dp),
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth().padding(4.dp),
                            horizontalArrangement = Arrangement.spacedBy(4.dp),
                        ) {
                            DetailSpecTab.entries.forEach { tab ->
                                val selected = tab == activeSpecTab
                                Surface(
                                    color = if (selected) SeaMobileColors.SurfaceContainerLowest else Color.Transparent,
                                    shape = RoundedCornerShape(8.dp),
                                    shadowElevation = if (selected) 1.dp else 0.dp,
                                    modifier = Modifier
                                        .weight(1f)
                                        .clip(RoundedCornerShape(8.dp))
                                        .clickable { activeSpecTab = tab },
                                ) {
                                    Box(
                                        modifier = Modifier.padding(vertical = 8.dp),
                                        contentAlignment = Alignment.Center,
                                    ) {
                                        Text(
                                            text = tab.title,
                                            style = MaterialTheme.typography.labelMedium,
                                            color = if (selected) SeaMobileColors.Primary else SeaMobileColors.OnSurfaceVariant,
                                            fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium,
                                        )
                                    }
                                }
                            }
                        }
                    }

                    Surface(
                        color = SeaMobileColors.SurfaceContainerLowest,
                        shape = RoundedCornerShape(16.dp),
                        border = BorderStroke(1.dp, SeaMobileColors.HairlineBorder),
                    ) {
                        Column(
                            modifier = Modifier.fillMaxWidth().padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp),
                        ) {
                            when (activeSpecTab) {
                                DetailSpecTab.OVERVIEW -> {
                                    product.features.forEach { feature ->
                                        Row(
                                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                                            verticalAlignment = Alignment.Top,
                                        ) {
                                            Box(
                                                modifier = Modifier
                                                    .size(32.dp)
                                                    .clip(RoundedCornerShape(8.dp))
                                                    .background(SeaMobileColors.SurfaceContainer),
                                                contentAlignment = Alignment.Center,
                                            ) {
                                                Icon(
                                                    imageVector = AppIcons.VerifiedUser,
                                                    contentDescription = null,
                                                    tint = SeaMobileColors.Primary,
                                                    modifier = Modifier.size(18.dp),
                                                )
                                            }
                                            Column {
                                                Text(
                                                    text = feature.title,
                                                    style = MaterialTheme.typography.labelLarge,
                                                    color = SeaMobileColors.OnSurface,
                                                )
                                                Text(
                                                    text = feature.description,
                                                    style = MaterialTheme.typography.bodySmall,
                                                    color = SeaMobileColors.OnSurfaceVariant,
                                                )
                                            }
                                        }
                                    }
                                }

                                DetailSpecTab.SPECS -> {
                                    product.specs.forEach { spec ->
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                        ) {
                                            Text(
                                                text = spec.label,
                                                style = MaterialTheme.typography.bodySmall,
                                                color = SeaMobileColors.OnSurfaceVariant,
                                            )
                                            Text(
                                                text = spec.value,
                                                style = MaterialTheme.typography.labelMedium,
                                                color = SeaMobileColors.OnSurface,
                                            )
                                        }
                                    }
                                }

                                DetailSpecTab.STOCK -> {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                    ) {
                                        Text(
                                            text = "Odoo stock.quant",
                                            style = MaterialTheme.typography.labelMedium,
                                            color = SeaMobileColors.OnSurface,
                                            fontWeight = FontWeight.SemiBold,
                                        )
                                        Text(
                                            text = if (product.isStorable) "Storable Product" else "Non-storable",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = SeaMobileColors.Secondary,
                                        )
                                    }

                                    if (stockQuants.isEmpty()) {
                                        Surface(
                                            color = SeaMobileColors.SurfaceContainer,
                                            shape = RoundedCornerShape(8.dp),
                                        ) {
                                            Row(
                                                modifier = Modifier.fillMaxWidth().padding(10.dp),
                                                horizontalArrangement = Arrangement.SpaceBetween,
                                            ) {
                                                Text(
                                                    text = "On-Hand / Forecast",
                                                    style = MaterialTheme.typography.bodySmall,
                                                    color = SeaMobileColors.OnSurface,
                                                )
                                                Text(
                                                    text = "${product.stockQty} / ${product.forecastQty} ${product.uomName}",
                                                    style = MaterialTheme.typography.labelMedium,
                                                    color = SeaMobileColors.Primary,
                                                    fontWeight = FontWeight.Bold,
                                                )
                                            }
                                        }
                                    } else {
                                        stockQuants.forEach { quant ->
                                            Surface(
                                                color = SeaMobileColors.SurfaceContainer,
                                                shape = RoundedCornerShape(8.dp),
                                            ) {
                                                Row(
                                                    modifier = Modifier.fillMaxWidth().padding(10.dp),
                                                    horizontalArrangement = Arrangement.SpaceBetween,
                                                ) {
                                                    Text(
                                                        text = quant.locationName,
                                                        style = MaterialTheme.typography.bodySmall,
                                                        color = SeaMobileColors.OnSurface,
                                                    )
                                                    Text(
                                                        text = "${quant.availableQuantity.toInt()} avail (${quant.quantity.toInt()} on hand)",
                                                        style = MaterialTheme.typography.labelMedium,
                                                        color = SeaMobileColors.Primary,
                                                        fontWeight = FontWeight.Bold,
                                                    )
                                                }
                                            }
                                        }
                                    }

                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                    ) {
                                        Text(
                                            text = "Standard Cost (Odoo)",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = SeaMobileColors.OnSurfaceVariant,
                                        )
                                        Text(
                                            text = formatVnd(product.costPriceVnd),
                                            style = MaterialTheme.typography.labelSmall,
                                            color = SeaMobileColors.OnSurface,
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // 7. B2B Bulk Tier Incentive Card
            item {
                Surface(
                    color = SeaMobileColors.SurfaceContainerHigh,
                    shape = RoundedCornerShape(16.dp),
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
                            Box(
                                modifier = Modifier
                                    .size(40.dp)
                                    .clip(CircleShape)
                                    .background(SeaMobileColors.Secondary),
                                contentAlignment = Alignment.Center,
                            ) {
                                Icon(
                                    imageVector = AppIcons.Loyalty,
                                    contentDescription = null,
                                    tint = SeaMobileColors.OnSecondary,
                                    modifier = Modifier.size(20.dp),
                                )
                            }
                            Column {
                                Text(
                                    text = "Odoo Tier Pricing",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = SeaMobileColors.OnSurface,
                                )
                                Text(
                                    text = "Order 5+ units for extra 8% wholesale discount",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = SeaMobileColors.OnSurfaceVariant,
                                )
                            }
                        }
                        Icon(
                            imageVector = AppIcons.ChevronRight,
                            contentDescription = null,
                            tint = SeaMobileColors.Primary,
                            modifier = Modifier.size(20.dp),
                        )
                    }
                }
            }
        }

        AnimatedVisibility(
            visible = justAdded,
            enter = slideInVertically(initialOffsetY = { it / 2 }) + fadeIn(tween(180)),
            exit = slideOutVertically(targetOffsetY = { it / 2 }) + fadeOut(tween(180)),
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(horizontal = 16.dp, vertical = 12.dp),
        ) {
            Surface(
                color = SeaMobileColors.Emerald700,
                shape = RoundedCornerShape(14.dp),
                shadowElevation = 8.dp,
                modifier = Modifier.fillMaxWidth(),
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp, vertical = 11.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.weight(1f),
                    ) {
                        Box(
                            modifier = Modifier
                                .size(24.dp)
                                .clip(CircleShape)
                                .background(Color.White.copy(alpha = 0.2f)),
                            contentAlignment = Alignment.Center,
                        ) {
                            Icon(
                                imageVector = AppIcons.Check,
                                contentDescription = null,
                                tint = Color.White,
                                modifier = Modifier.size(14.dp),
                            )
                        }
                        Text(
                            text = "Added $lastAddedQty × ${product.name}",
                            style = MaterialTheme.typography.labelMedium,
                            color = Color.White,
                            fontWeight = FontWeight.SemiBold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }

                    Surface(
                        color = Color.White.copy(alpha = 0.2f),
                        shape = RoundedCornerShape(8.dp),
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .clickable(onClick = onOpenCart),
                    ) {
                        Text(
                            text = "View Cart",
                            style = MaterialTheme.typography.labelSmall,
                            color = Color.White,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                        )
                    }
                }
            }
        }
        }
    }
}
