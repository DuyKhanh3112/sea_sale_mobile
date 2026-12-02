package com.example.seasalemobile.ui.components

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.seasalemobile.network.decodeOdooBase64Image
import com.example.seasalemobile.ui.icons.AppIcons
import com.example.seasalemobile.ui.model.ProductItem
import com.example.seasalemobile.ui.model.ProductVisualType
import com.example.seasalemobile.ui.model.StockStatus
import com.example.seasalemobile.ui.model.formatVnd
import com.example.seasalemobile.ui.theme.SeaMobileColors

enum class MainTab(val label: String) {
    HOME("Home"),
    PRODUCTS("Products"),
    CART("Cart"),
    ORDERS("Orders"),
    PROFILE("Profile"),
}

@Composable
fun SeaMobileLogoMark(
    modifier: Modifier = Modifier,
) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height

        drawRoundRect(
            brush = Brush.linearGradient(
                colors = listOf(SeaMobileColors.PrimaryContainer, SeaMobileColors.SecondaryAccent),
            ),
            topLeft = Offset(w * 0.08f, h * 0.08f),
            size = Size(w * 0.84f, h * 0.84f),
            cornerRadius = CornerRadius(w * 0.24f, w * 0.24f),
        )

        val wave = Path().apply {
            moveTo(w * 0.22f, h * 0.62f)
            cubicTo(w * 0.36f, h * 0.44f, w * 0.48f, h * 0.72f, w * 0.64f, h * 0.50f)
            cubicTo(w * 0.70f, h * 0.42f, w * 0.76f, h * 0.44f, w * 0.80f, h * 0.48f)
        }
        drawPath(
            path = wave,
            color = Color.White,
            style = Stroke(width = w * 0.09f, cap = StrokeCap.Round),
        )

        val upperWave = Path().apply {
            moveTo(w * 0.24f, h * 0.38f)
            cubicTo(w * 0.38f, h * 0.25f, w * 0.52f, h * 0.46f, w * 0.72f, h * 0.30f)
        }
        drawPath(
            path = upperWave,
            color = Color.White.copy(alpha = 0.78f),
            style = Stroke(width = w * 0.075f, cap = StrokeCap.Round),
        )
    }
}

@Composable
fun PulsingStatusDot(
    color: Color = SeaMobileColors.Emerald500,
    size: Dp = 8.dp,
    modifier: Modifier = Modifier,
) {
    val transition = rememberInfiniteTransition()
    val alpha by transition.animateFloat(
        initialValue = 1f,
        targetValue = 0.35f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1000, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse,
        ),
    )
    Box(
        modifier = modifier
            .size(size)
            .clip(CircleShape)
            .background(color.copy(alpha = alpha)),
    )
}

@Composable
fun SeaTopAppBar(
    title: String,
    subtitle: String = "Odoo 20 Online • v20.0c",
    isSyncing: Boolean = false,
    onSyncClick: () -> Unit,
    onProfileClick: () -> Unit,
) {
    val rotationTransition = rememberInfiniteTransition()
    val syncRotation by rotationTransition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 900, easing = LinearEasing),
        ),
    )

    Surface(
        color = SeaMobileColors.SurfaceContainerLowest.copy(alpha = 0.96f),
        shadowElevation = 2.dp,
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .statusBarsPadding(),
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(58.dp)
                    .padding(horizontal = 16.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    SeaMobileLogoMark(modifier = Modifier.size(34.dp))
                    Column {
                        Text(
                            text = title,
                            style = MaterialTheme.typography.headlineSmall,
                            color = SeaMobileColors.OnSurface,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                        ) {
                            PulsingStatusDot(size = 6.dp)
                            Text(
                                text = subtitle,
                                style = MaterialTheme.typography.labelSmall,
                                color = SeaMobileColors.OnSurfaceVariant,
                                fontWeight = FontWeight.Medium,
                            )
                        }
                    }
                }

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Box(
                        modifier = Modifier
                            .size(40.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .clickable(onClick = onSyncClick),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(
                            imageVector = AppIcons.Sync,
                            contentDescription = "Sync ERP Status",
                            tint = if (isSyncing) SeaMobileColors.SecondaryAccent else SeaMobileColors.OnSurfaceVariant,
                            modifier = Modifier
                                .size(20.dp)
                                .graphicsLayer {
                                    rotationZ = if (isSyncing) syncRotation else 0f
                                },
                        )
                    }

                    Box(
                        modifier = Modifier
                            .size(34.dp)
                            .clip(CircleShape)
                            .background(SeaMobileColors.PrimaryContainer)
                            .border(2.dp, SeaMobileColors.SurfaceContainerHigh, CircleShape)
                            .clickable(onClick = onProfileClick),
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
    }
}

@Composable
fun SeaBottomNavBar(
    currentTab: MainTab,
    cartCount: Int,
    onSelectTab: (MainTab) -> Unit,
) {
    Surface(
        color = SeaMobileColors.SurfaceContainerLowest.copy(alpha = 0.96f),
        shadowElevation = 8.dp,
        border = BorderStroke(1.dp, Color(0xFFF1F5F9)),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .height(64.dp)
                .padding(horizontal = 6.dp),
            horizontalArrangement = Arrangement.SpaceAround,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            MainTab.entries.forEach { tab ->
                val selected = tab == currentTab
                val icon = when (tab) {
                    MainTab.HOME -> AppIcons.Home
                    MainTab.PRODUCTS -> AppIcons.GridView
                    MainTab.CART -> AppIcons.ShoppingCart
                    MainTab.ORDERS -> AppIcons.ReceiptLong
                    MainTab.PROFILE -> AppIcons.Person
                }
                val contentColor = if (selected) SeaMobileColors.Primary else SeaMobileColors.OnSurfaceVariant
                val containerColor = if (selected) SeaMobileColors.PrimaryFixed.copy(alpha = 0.45f) else Color.Transparent

                Column(
                    modifier = Modifier
                        .width(64.dp)
                        .height(50.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(containerColor)
                        .clickable { onSelectTab(tab) },
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center,
                ) {
                    Box {
                        Icon(
                            imageVector = icon,
                            contentDescription = tab.label,
                            tint = contentColor,
                            modifier = Modifier.size(21.dp),
                        )
                        if (tab == MainTab.CART && cartCount > 0) {
                            Box(
                                modifier = Modifier
                                    .align(Alignment.TopEnd)
                                    .offset(x = 8.dp, y = (-4).dp)
                                    .clip(CircleShape)
                                    .background(SeaMobileColors.Rose600)
                                    .padding(horizontal = 4.dp, vertical = 1.dp),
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
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = tab.label,
                        style = MaterialTheme.typography.labelSmall,
                        color = contentColor,
                        fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                    )
                }
            }
        }
    }
}

@Composable
fun StockStatusPill(
    product: ProductItem,
    compact: Boolean = false,
) {
    val (bg, textColor, borderColor, label) = when (product.stockStatus) {
        StockStatus.IN_STOCK -> Quad(
            SeaMobileColors.Emerald50,
            SeaMobileColors.Emerald700,
            SeaMobileColors.EmeraldBorder,
            if (compact) "● ${product.stockQty} in stock" else "${product.stockQty} units available",
        )
        StockStatus.LOW_STOCK -> Quad(
            SeaMobileColors.Amber50,
            SeaMobileColors.Amber700,
            SeaMobileColors.AmberBorder,
            "● Only ${product.stockQty} left",
        )
        StockStatus.ORDERABLE -> if (!product.isStorable || product.productType == "service") {
            Quad(
                SeaMobileColors.Emerald50,
                SeaMobileColors.Emerald700,
                SeaMobileColors.EmeraldBorder,
                if (compact) "● Orderable" else "Available (Orderable)",
            )
        } else {
            Quad(
                SeaMobileColors.Amber50,
                SeaMobileColors.Amber700,
                SeaMobileColors.AmberBorder,
                if (compact) "● 0 on hand" else "0 on hand • Quote ready",
            )
        }
        StockStatus.OUT_OF_STOCK -> Quad(
            SeaMobileColors.Rose50,
            SeaMobileColors.Rose700,
            SeaMobileColors.RoseBorder,
            if (compact) "● Out of stock" else "Out of Stock",
        )
    }

    Surface(
        color = bg,
        shape = RoundedCornerShape(999.dp),
        border = BorderStroke(1.dp, borderColor),
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = textColor,
            fontWeight = FontWeight.SemiBold,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
            maxLines = 1,
        )
    }
}

private data class Quad<A, B, C, D>(val first: A, val second: B, val third: C, val fourth: D)

@Composable
fun ProductMedia(
    product: ProductItem,
    dimmed: Boolean = false,
    modifier: Modifier = Modifier,
) {
    val decodedBitmap = remember(product.imageBase64) {
        decodeOdooBase64Image(product.imageBase64)
    }
    if (decodedBitmap != null) {
        Image(
            bitmap = decodedBitmap,
            contentDescription = product.name,
            contentScale = ContentScale.Crop,
            alpha = if (dimmed) 0.55f else 1f,
            modifier = modifier,
        )
    } else {
        ProductIllustration(
            visualType = product.visualType,
            dimmed = dimmed,
            modifier = modifier,
        )
    }
}

@Composable
fun ProductGridCard(
    product: ProductItem,
    isFavorite: Boolean,
    isJustAdded: Boolean,
    showSkuBadge: Boolean = false,
    onCardClick: () -> Unit,
    onFavoriteClick: () -> Unit,
    onAddClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val isOut = !product.canAddToQuote

    Surface(
        modifier = modifier
            .shadow(
                elevation = 2.dp,
                shape = RoundedCornerShape(16.dp),
                ambientColor = Color(0xFF0F172A).copy(alpha = 0.06f),
            )
            .clip(RoundedCornerShape(16.dp))
            .clickable(onClick = onCardClick),
        color = SeaMobileColors.SurfaceContainerLowest.copy(alpha = if (isOut) 0.92f else 1f),
        shape = RoundedCornerShape(16.dp),
        border = BorderStroke(1.dp, SeaMobileColors.HairlineBorder),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(11.dp),
            verticalArrangement = Arrangement.SpaceBetween,
        ) {
            Column {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .aspectRatio(1f)
                        .clip(RoundedCornerShape(12.dp))
                        .background(SeaMobileColors.SurfaceContainerLow),
                ) {
                    ProductMedia(
                        product = product,
                        dimmed = isOut,
                        modifier = Modifier.fillMaxSize(),
                    )

                    if (!showSkuBadge) {
                        Box(modifier = Modifier.align(Alignment.TopStart).padding(8.dp)) {
                            StockStatusPill(product = product, compact = true)
                        }
                    } else {
                        Surface(
                            modifier = Modifier.align(Alignment.BottomStart).padding(8.dp),
                            color = SeaMobileColors.SurfaceContainerLowest.copy(alpha = 0.95f),
                            shape = RoundedCornerShape(999.dp),
                        ) {
                            Text(
                                text = product.sku,
                                style = MaterialTheme.typography.labelSmall,
                                color = SeaMobileColors.OnSurface,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                            )
                        }
                    }

                    Surface(
                        modifier = Modifier
                            .align(Alignment.TopEnd)
                            .padding(8.dp)
                            .size(30.dp)
                            .clip(CircleShape)
                            .clickable(onClick = onFavoriteClick),
                        color = SeaMobileColors.SurfaceContainerLowest.copy(alpha = 0.92f),
                        shape = CircleShape,
                        shadowElevation = 2.dp,
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = if (isFavorite) AppIcons.FavoriteFilled else AppIcons.FavoriteOutline,
                                contentDescription = "Favorite",
                                tint = if (isFavorite) SeaMobileColors.Error else SeaMobileColors.Outline,
                                modifier = Modifier.size(16.dp),
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                val badgePrefix = product.source?.takeIf { it.isNotBlank() } ?: product.category
                Text(
                    text = if (showSkuBadge) badgePrefix.uppercase() else "$badgePrefix • ${product.sku}",
                    style = MaterialTheme.typography.labelSmall,
                    color = if (showSkuBadge) SeaMobileColors.Secondary else SeaMobileColors.OnSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )

                Spacer(modifier = Modifier.height(3.dp))

                Text(
                    text = product.name,
                    style = MaterialTheme.typography.labelLarge,
                    color = SeaMobileColors.OnSurface,
                    maxLines = 2,
                    minLines = 2,
                    overflow = TextOverflow.Ellipsis,
                    lineHeight = 18.sp,
                )

                if (showSkuBadge) {
                    Spacer(modifier = Modifier.height(6.dp))
                    StockStatusPill(product = product, compact = false)
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = formatVnd(product.priceVnd),
                        style = MaterialTheme.typography.headlineSmall,
                        color = if (isOut) SeaMobileColors.Outline else SeaMobileColors.Primary,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                    )
                    Text(
                        text = product.priceNote,
                        style = MaterialTheme.typography.labelSmall,
                        color = if (isOut) SeaMobileColors.Rose600 else SeaMobileColors.Outline,
                        maxLines = 1,
                    )
                }

                val buttonBg = when {
                    isOut -> SeaMobileColors.SurfaceContainerHigh
                    isJustAdded -> SeaMobileColors.Emerald600
                    else -> SeaMobileColors.PrimaryContainer
                }
                val buttonTint = if (isOut) SeaMobileColors.Outline else SeaMobileColors.OnPrimary

                Box(
                    modifier = Modifier
                        .size(36.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .background(buttonBg)
                        .let { if (!isOut) it.clickable(onClick = onAddClick) else it },
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        imageVector = when {
                            isOut -> AppIcons.Block
                            isJustAdded -> AppIcons.Check
                            showSkuBadge -> AppIcons.Add
                            else -> AppIcons.ShoppingCart
                        },
                        contentDescription = "Add to quote",
                        tint = buttonTint,
                        modifier = Modifier.size(18.dp),
                    )
                }
            }
        }
    }
}

@Composable
fun ProductIllustration(
    visualType: ProductVisualType,
    dimmed: Boolean = false,
    modifier: Modifier = Modifier,
) {
    val alphaFactor = if (dimmed) 0.55f else 1f
    val bgTop = when (visualType) {
        ProductVisualType.KEYBOARD, ProductVisualType.MONITOR, ProductVisualType.WEBCAM -> Color(0xFFE7EEFF)
        ProductVisualType.CHAIR, ProductVisualType.DESK -> Color(0xFFEBF2FA)
        ProductVisualType.DOCK, ProductVisualType.CHARGER -> Color(0xFFEDF2F7)
        ProductVisualType.MOUSE, ProductVisualType.HEADSET, ProductVisualType.SPEAKERPHONE -> Color(0xFFE4F0FF)
    }

    Canvas(
        modifier = modifier.background(
            Brush.linearGradient(listOf(bgTop, Color(0xFFF6F9FF))),
        ),
    ) {
        val w = size.width
        val h = size.height
        val slateDark = Color(0xFF1E293B).copy(alpha = alphaFactor)
        val slateMid = Color(0xFF475569).copy(alpha = alphaFactor)
        val slateLight = Color(0xFFCBD5E1).copy(alpha = alphaFactor)
        val accentBlue = SeaMobileColors.SecondaryAccent.copy(alpha = alphaFactor)
        val primaryBlue = SeaMobileColors.PrimaryContainer.copy(alpha = alphaFactor)

        // Subtle ambient studio halo
        drawCircle(
            color = primaryBlue.copy(alpha = 0.08f),
            radius = w * 0.34f,
            center = Offset(w * 0.5f, h * 0.52f),
        )

        when (visualType) {
            ProductVisualType.KEYBOARD -> {
                drawRoundRect(
                    color = slateDark,
                    topLeft = Offset(w * 0.14f, h * 0.34f),
                    size = Size(w * 0.72f, h * 0.34f),
                    cornerRadius = CornerRadius(w * 0.05f),
                )
                for (row in 0..2) {
                    for (col in 0..5) {
                        val isAccent = (row == 0 && col == 0) || (row == 2 && col == 5)
                        drawRoundRect(
                            color = if (isAccent) accentBlue else Color(0xFF334155).copy(alpha = alphaFactor),
                            topLeft = Offset(w * (0.19f + col * 0.105f), h * (0.39f + row * 0.075f)),
                            size = Size(w * 0.085f, h * 0.055f),
                            cornerRadius = CornerRadius(4f),
                        )
                    }
                }
                drawRoundRect(
                    color = accentBlue.copy(alpha = 0.45f),
                    topLeft = Offset(w * 0.24f, h * 0.61f),
                    size = Size(w * 0.52f, h * 0.035f),
                    cornerRadius = CornerRadius(4f),
                )
            }

            ProductVisualType.CHAIR -> {
                // Backrest
                drawRoundRect(
                    color = slateDark,
                    topLeft = Offset(w * 0.31f, h * 0.18f),
                    size = Size(w * 0.38f, h * 0.36f),
                    cornerRadius = CornerRadius(w * 0.08f),
                )
                drawRoundRect(
                    color = slateMid,
                    topLeft = Offset(w * 0.35f, h * 0.22f),
                    size = Size(w * 0.30f, h * 0.28f),
                    cornerRadius = CornerRadius(w * 0.05f),
                )
                // Seat
                drawRoundRect(
                    color = slateDark,
                    topLeft = Offset(w * 0.27f, h * 0.55f),
                    size = Size(w * 0.46f, h * 0.10f),
                    cornerRadius = CornerRadius(w * 0.04f),
                )
                // Stem + base
                drawLine(slateLight, Offset(w * 0.50f, h * 0.65f), Offset(w * 0.50f, h * 0.79f), strokeWidth = w * 0.05f)
                drawLine(slateMid, Offset(w * 0.28f, h * 0.80f), Offset(w * 0.72f, h * 0.80f), strokeWidth = w * 0.045f, cap = StrokeCap.Round)
            }

            ProductVisualType.MONITOR -> {
                drawRoundRect(
                    color = slateDark,
                    topLeft = Offset(w * 0.12f, h * 0.22f),
                    size = Size(w * 0.76f, h * 0.44f),
                    cornerRadius = CornerRadius(w * 0.04f),
                )
                drawRoundRect(
                    brush = Brush.linearGradient(listOf(primaryBlue, accentBlue)),
                    topLeft = Offset(w * 0.15f, h * 0.25f),
                    size = Size(w * 0.70f, h * 0.38f),
                    cornerRadius = CornerRadius(w * 0.025f),
                )
                // Dashboard bars inside screen
                drawRoundRect(
                    color = Color.White.copy(alpha = 0.25f),
                    topLeft = Offset(w * 0.20f, h * 0.31f),
                    size = Size(w * 0.26f, h * 0.14f),
                    cornerRadius = CornerRadius(6f),
                )
                drawRoundRect(
                    color = Color.White.copy(alpha = 0.35f),
                    topLeft = Offset(w * 0.50f, h * 0.31f),
                    size = Size(w * 0.28f, h * 0.24f),
                    cornerRadius = CornerRadius(6f),
                )
                drawLine(slateMid, Offset(w * 0.50f, h * 0.66f), Offset(w * 0.50f, h * 0.78f), strokeWidth = w * 0.06f)
                drawLine(slateDark, Offset(w * 0.32f, h * 0.78f), Offset(w * 0.68f, h * 0.78f), strokeWidth = w * 0.04f, cap = StrokeCap.Round)
            }

            ProductVisualType.DOCK -> {
                drawRoundRect(
                    color = slateMid,
                    topLeft = Offset(w * 0.18f, h * 0.42f),
                    size = Size(w * 0.64f, h * 0.20f),
                    cornerRadius = CornerRadius(w * 0.04f),
                )
                for (i in 0..3) {
                    drawRoundRect(
                        color = slateDark,
                        topLeft = Offset(w * (0.24f + i * 0.13f), h * 0.49f),
                        size = Size(w * 0.08f, h * 0.06f),
                        cornerRadius = CornerRadius(3f),
                    )
                }
                drawCircle(accentBlue, radius = w * 0.022f, center = Offset(w * 0.75f, h * 0.52f))
            }

            ProductVisualType.MOUSE -> {
                drawRoundRect(
                    color = slateDark,
                    topLeft = Offset(w * 0.33f, h * 0.22f),
                    size = Size(w * 0.34f, h * 0.56f),
                    cornerRadius = CornerRadius(w * 0.17f),
                )
                drawLine(
                    color = accentBlue,
                    start = Offset(w * 0.50f, h * 0.26f),
                    end = Offset(w * 0.50f, h * 0.42f),
                    strokeWidth = w * 0.045f,
                    cap = StrokeCap.Round,
                )
            }

            ProductVisualType.WEBCAM -> {
                drawRoundRect(
                    color = slateDark,
                    topLeft = Offset(w * 0.22f, h * 0.32f),
                    size = Size(w * 0.56f, h * 0.28f),
                    cornerRadius = CornerRadius(w * 0.10f),
                )
                drawCircle(slateMid, radius = w * 0.095f, center = Offset(w * 0.50f, h * 0.46f))
                drawCircle(accentBlue, radius = w * 0.045f, center = Offset(w * 0.50f, h * 0.46f))
                drawLine(slateMid, Offset(w * 0.36f, h * 0.68f), Offset(w * 0.64f, h * 0.68f), strokeWidth = w * 0.045f, cap = StrokeCap.Round)
            }

            ProductVisualType.HEADSET -> {
                drawArc(
                    color = slateDark,
                    startAngle = 180f,
                    sweepAngle = 180f,
                    useCenter = false,
                    topLeft = Offset(w * 0.25f, h * 0.22f),
                    size = Size(w * 0.50f, h * 0.46f),
                    style = Stroke(width = w * 0.06f, cap = StrokeCap.Round),
                )
                drawRoundRect(
                    color = primaryBlue,
                    topLeft = Offset(w * 0.20f, h * 0.44f),
                    size = Size(w * 0.13f, h * 0.26f),
                    cornerRadius = CornerRadius(w * 0.06f),
                )
                drawRoundRect(
                    color = primaryBlue,
                    topLeft = Offset(w * 0.67f, h * 0.44f),
                    size = Size(w * 0.13f, h * 0.26f),
                    cornerRadius = CornerRadius(w * 0.06f),
                )
                drawLine(slateMid, Offset(w * 0.26f, h * 0.65f), Offset(w * 0.48f, h * 0.76f), strokeWidth = w * 0.03f, cap = StrokeCap.Round)
            }

            ProductVisualType.DESK -> {
                drawRoundRect(
                    color = Color(0xFFD9B99B).copy(alpha = alphaFactor),
                    topLeft = Offset(w * 0.14f, h * 0.38f),
                    size = Size(w * 0.72f, h * 0.08f),
                    cornerRadius = CornerRadius(6f),
                )
                drawLine(slateDark, Offset(w * 0.24f, h * 0.46f), Offset(w * 0.24f, h * 0.76f), strokeWidth = w * 0.05f, cap = StrokeCap.Round)
                drawLine(slateDark, Offset(w * 0.76f, h * 0.46f), Offset(w * 0.76f, h * 0.76f), strokeWidth = w * 0.05f, cap = StrokeCap.Round)
            }

            ProductVisualType.CHARGER -> {
                drawRoundRect(
                    color = Color.White,
                    topLeft = Offset(w * 0.30f, h * 0.26f),
                    size = Size(w * 0.40f, h * 0.46f),
                    cornerRadius = CornerRadius(w * 0.07f),
                )
                drawRoundRect(
                    color = slateLight,
                    topLeft = Offset(w * 0.30f, h * 0.26f),
                    size = Size(w * 0.40f, h * 0.46f),
                    cornerRadius = CornerRadius(w * 0.07f),
                    style = Stroke(width = 3f),
                )
                drawRoundRect(
                    color = accentBlue,
                    topLeft = Offset(w * 0.40f, h * 0.42f),
                    size = Size(w * 0.20f, h * 0.05f),
                    cornerRadius = CornerRadius(4f),
                )
                drawRoundRect(
                    color = slateDark,
                    topLeft = Offset(w * 0.40f, h * 0.52f),
                    size = Size(w * 0.20f, h * 0.05f),
                    cornerRadius = CornerRadius(4f),
                )
            }

            ProductVisualType.SPEAKERPHONE -> {
                drawCircle(slateDark, radius = w * 0.28f, center = Offset(w * 0.50f, h * 0.50f))
                drawCircle(
                    color = accentBlue,
                    radius = w * 0.20f,
                    center = Offset(w * 0.50f, h * 0.50f),
                    style = Stroke(width = w * 0.025f),
                )
                drawCircle(slateMid, radius = w * 0.08f, center = Offset(w * 0.50f, h * 0.50f))
            }
        }
    }
}
