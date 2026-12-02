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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.seasalemobile.config.OdooServerConfig
import com.example.seasalemobile.ui.components.ProductMedia
import com.example.seasalemobile.ui.components.PulsingStatusDot
import com.example.seasalemobile.ui.icons.AppIcons
import com.example.seasalemobile.ui.model.CartItem
import com.example.seasalemobile.ui.model.SalesOrderItem
import com.example.seasalemobile.ui.model.formatVnd
import com.example.seasalemobile.ui.theme.SeaMobileColors

@Composable
fun CartQuotationScreen(
    cartItems: List<CartItem>,
    promoApplied: Boolean,
    draftOrderNumber: String? = null,
    isSyncingDraft: Boolean = false,
    onUpdateQuantity: (productId: String, variant: String, delta: Int) -> Unit,
    onProceedToCheckout: () -> Unit,
    onBrowseProducts: () -> Unit,
    onRefreshDraft: () -> Unit = {},
    modifier: Modifier = Modifier,
) {
    val subtotal = cartItems.sumOf { it.product.priceVnd * it.quantity }
    val discount = if (promoApplied) (subtotal * 0.20).toLong() else 0L
    val total = (subtotal - discount).coerceAtLeast(0L)

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(SeaMobileColors.Surface),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = if (draftOrderNumber != null) "Draft $draftOrderNumber" else "Draft Quotation",
                        style = MaterialTheme.typography.headlineLarge,
                        color = SeaMobileColors.OnSurface,
                    )
                    Text(
                        text = when {
                            isSyncingDraft -> "Syncing draft quotation with Odoo 20..."
                            draftOrderNumber != null -> "Newest draft sale.order ($draftOrderNumber) • Ready to checkout"
                            else -> "Odoo sale.order • Ready to checkout"
                        },
                        style = MaterialTheme.typography.bodySmall,
                        color = if (isSyncingDraft) SeaMobileColors.Primary else SeaMobileColors.OnSurfaceVariant,
                    )
                }
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    if (promoApplied) {
                        Surface(
                            color = SeaMobileColors.Emerald50,
                            shape = RoundedCornerShape(999.dp),
                            border = BorderStroke(1.dp, SeaMobileColors.EmeraldBorder),
                        ) {
                            Text(
                                text = "ODOO20SALE (-20%)",
                                style = MaterialTheme.typography.labelSmall,
                                color = SeaMobileColors.Emerald700,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                            )
                        }
                    }
                    Box(
                        modifier = Modifier
                            .size(36.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .background(SeaMobileColors.SurfaceContainerLow)
                            .clickable(enabled = !isSyncingDraft, onClick = onRefreshDraft),
                        contentAlignment = Alignment.Center,
                    ) {
                        if (isSyncingDraft) {
                            CircularProgressIndicator(
                                color = SeaMobileColors.Primary,
                                strokeWidth = 2.dp,
                                modifier = Modifier.size(16.dp),
                            )
                        } else {
                            Icon(
                                imageVector = AppIcons.Sync,
                                contentDescription = "Refresh Draft Quotation",
                                tint = SeaMobileColors.Primary,
                                modifier = Modifier.size(18.dp),
                            )
                        }
                    }
                }
            }
        }

        if (cartItems.isEmpty()) {
            item {
                Surface(
                    color = SeaMobileColors.SurfaceContainerLowest,
                    shape = RoundedCornerShape(16.dp),
                    border = BorderStroke(1.dp, SeaMobileColors.HairlineBorder),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Column(
                        modifier = Modifier.padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        Icon(
                            imageVector = AppIcons.ShoppingCart,
                            contentDescription = null,
                            tint = SeaMobileColors.Outline,
                            modifier = Modifier.size(36.dp),
                        )
                        Text(
                            text = if (isSyncingDraft) "Loading Draft Quotation..." else "Quotation cart is empty",
                            style = MaterialTheme.typography.headlineSmall,
                            color = SeaMobileColors.OnSurface,
                        )
                        if (draftOrderNumber != null && !isSyncingDraft) {
                            Text(
                                text = "Draft $draftOrderNumber currently has no line items.",
                                style = MaterialTheme.typography.bodySmall,
                                color = SeaMobileColors.OnSurfaceVariant,
                            )
                        }
                        Surface(
                            color = SeaMobileColors.Primary,
                            shape = RoundedCornerShape(8.dp),
                            modifier = Modifier
                                .clip(RoundedCornerShape(8.dp))
                                .clickable(onClick = onBrowseProducts),
                        ) {
                            Text(
                                text = "Browse Catalog",
                                style = MaterialTheme.typography.labelLarge,
                                color = SeaMobileColors.OnPrimary,
                                modifier = Modifier.padding(horizontal = 18.dp, vertical = 10.dp),
                            )
                        }
                    }
                }
            }
        } else {
            items(cartItems, key = { "${it.product.id}_${it.selectedVariant}" }) { item ->
                Surface(
                    color = SeaMobileColors.SurfaceContainerLowest,
                    shape = RoundedCornerShape(16.dp),
                    border = BorderStroke(1.dp, SeaMobileColors.HairlineBorder),
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        ProductMedia(
                            product = item.product,
                            modifier = Modifier
                                .size(64.dp)
                                .clip(RoundedCornerShape(10.dp)),
                        )
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = item.product.name,
                                style = MaterialTheme.typography.labelLarge,
                                color = SeaMobileColors.OnSurface,
                            )
                            if (item.selectedVariant.isNotBlank()) {
                                Text(
                                    text = item.selectedVariant,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = SeaMobileColors.OnSurfaceVariant,
                                )
                            }
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = formatVnd(item.product.priceVnd * item.quantity),
                                style = MaterialTheme.typography.labelLarge,
                                color = SeaMobileColors.Primary,
                                fontWeight = FontWeight.Bold,
                            )
                        }
                        Surface(
                            color = SeaMobileColors.SurfaceContainer,
                            shape = RoundedCornerShape(8.dp),
                        ) {
                            Row(
                                modifier = Modifier.padding(4.dp),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(28.dp)
                                        .clip(RoundedCornerShape(6.dp))
                                        .background(SeaMobileColors.SurfaceContainerLowest)
                                        .clickable { onUpdateQuantity(item.product.id, item.selectedVariant, -1) },
                                    contentAlignment = Alignment.Center,
                                ) {
                                    Icon(
                                        imageVector = AppIcons.Remove,
                                        contentDescription = "Decrease",
                                        tint = SeaMobileColors.OnSurface,
                                        modifier = Modifier.size(14.dp),
                                    )
                                }
                                Text(
                                    text = item.quantity.toString(),
                                    style = MaterialTheme.typography.labelLarge,
                                    color = SeaMobileColors.OnSurface,
                                    modifier = Modifier.padding(horizontal = 10.dp),
                                )
                                Box(
                                    modifier = Modifier
                                        .size(28.dp)
                                        .clip(RoundedCornerShape(6.dp))
                                        .background(SeaMobileColors.SurfaceContainerLowest)
                                        .clickable { onUpdateQuantity(item.product.id, item.selectedVariant, 1) },
                                    contentAlignment = Alignment.Center,
                                ) {
                                    Icon(
                                        imageVector = AppIcons.Add,
                                        contentDescription = "Increase",
                                        tint = SeaMobileColors.OnSurface,
                                        modifier = Modifier.size(14.dp),
                                    )
                                }
                            }
                        }
                    }
                }
            }

            item {
                Surface(
                    color = SeaMobileColors.SurfaceContainerLowest,
                    shape = RoundedCornerShape(16.dp),
                    border = BorderStroke(1.dp, SeaMobileColors.HairlineBorder),
                ) {
                    Column(
                        modifier = Modifier.fillMaxWidth().padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                        ) {
                            Text("Subtotal", style = MaterialTheme.typography.bodySmall, color = SeaMobileColors.OnSurfaceVariant)
                            Text(formatVnd(subtotal), style = MaterialTheme.typography.labelMedium, color = SeaMobileColors.OnSurface)
                        }
                        if (discount > 0) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                            ) {
                                Text("Promo (ODOO20SALE)", style = MaterialTheme.typography.bodySmall, color = SeaMobileColors.Emerald700)
                                Text("-${formatVnd(discount)}", style = MaterialTheme.typography.labelMedium, color = SeaMobileColors.Emerald700)
                            }
                        }
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                        ) {
                            Text("Total (VAT included)", style = MaterialTheme.typography.headlineSmall, color = SeaMobileColors.OnSurface)
                            Text(formatVnd(total), style = MaterialTheme.typography.headlineSmall, color = SeaMobileColors.Primary, fontWeight = FontWeight.Bold)
                        }
                        Spacer(modifier = Modifier.height(6.dp))
                        Surface(
                            color = SeaMobileColors.Primary,
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp)
                                .clip(RoundedCornerShape(10.dp))
                                .clickable(onClick = onProceedToCheckout),
                        ) {
                            Row(
                                modifier = Modifier.fillMaxSize(),
                                horizontalArrangement = Arrangement.Center,
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Text(
                                    text = "Proceed to Checkout",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = SeaMobileColors.OnPrimary,
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Icon(
                                    imageVector = AppIcons.ArrowForward,
                                    contentDescription = null,
                                    tint = SeaMobileColors.OnPrimary,
                                    modifier = Modifier.size(18.dp),
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun OrdersScreen(
    orders: List<SalesOrderItem>,
    onOrderClick: (SalesOrderItem) -> Unit = {},
    modifier: Modifier = Modifier,
) {
    val nonDraftOrders = remember(orders) {
        orders.filterNot { it.status.equals("Draft", ignoreCase = true) }
    }
    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(SeaMobileColors.Surface),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        item {
            Column {
                Text(
                    text = "Sales Orders",
                    style = MaterialTheme.typography.headlineLarge,
                    color = SeaMobileColors.OnSurface,
                )
                Text(
                    text = "Non-draft orders from Odoo 20 sale.order • Tap an order for details",
                    style = MaterialTheme.typography.bodySmall,
                    color = SeaMobileColors.OnSurfaceVariant,
                )
            }
        }

        if (nonDraftOrders.isEmpty()) {
            item {
                Surface(
                    color = SeaMobileColors.SurfaceContainerLowest,
                    shape = RoundedCornerShape(16.dp),
                    border = BorderStroke(1.dp, SeaMobileColors.HairlineBorder),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Column(
                        modifier = Modifier.padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Icon(
                            imageVector = AppIcons.ReceiptLong,
                            contentDescription = null,
                            tint = SeaMobileColors.Outline,
                            modifier = Modifier.size(34.dp),
                        )
                        Text(
                            text = "No confirmed or non-draft orders yet",
                            style = MaterialTheme.typography.headlineSmall,
                            color = SeaMobileColors.OnSurface,
                        )
                        Text(
                            text = "Confirm an order from Cart or tap Sync to refresh.",
                            style = MaterialTheme.typography.bodySmall,
                            color = SeaMobileColors.OnSurfaceVariant,
                        )
                    }
                }
            }
        } else {
            items(nonDraftOrders, key = { "${it.id}_${it.orderNumber}" }) { order ->
                val (badgeBg, badgeText, badgeBorder) = when (order.status) {
                    "Confirmed" -> Triple(SeaMobileColors.Emerald50, SeaMobileColors.Emerald700, SeaMobileColors.EmeraldBorder)
                    "Delivered" -> Triple(SeaMobileColors.SurfaceContainerHigh, SeaMobileColors.Primary, SeaMobileColors.PrimaryFixed)
                    "Cancelled" -> Triple(SeaMobileColors.Rose50, SeaMobileColors.Rose700, SeaMobileColors.RoseBorder)
                    else -> Triple(SeaMobileColors.Amber50, SeaMobileColors.Amber700, SeaMobileColors.AmberBorder)
                }
                Surface(
                    color = SeaMobileColors.SurfaceContainerLowest,
                    shape = RoundedCornerShape(16.dp),
                    border = BorderStroke(1.dp, SeaMobileColors.HairlineBorder),
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(16.dp))
                        .clickable { onOrderClick(order) },
                ) {
                    Column(
                        modifier = Modifier.fillMaxWidth().padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Text(
                                text = order.orderNumber,
                                style = MaterialTheme.typography.headlineSmall,
                                color = SeaMobileColors.Primary,
                                fontWeight = FontWeight.Bold,
                            )
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                            ) {
                                Surface(
                                    color = badgeBg,
                                    shape = RoundedCornerShape(999.dp),
                                    border = BorderStroke(1.dp, badgeBorder),
                                ) {
                                    Text(
                                        text = order.status,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = badgeText,
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 3.dp),
                                    )
                                }
                                Icon(
                                    imageVector = AppIcons.ChevronRight,
                                    contentDescription = "View details",
                                    tint = SeaMobileColors.Outline,
                                    modifier = Modifier.size(18.dp),
                                )
                            }
                        }
                        Text(
                            text = order.customerName,
                            style = MaterialTheme.typography.labelLarge,
                            color = SeaMobileColors.OnSurface,
                        )
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                        ) {
                            Text(
                                text = "${order.itemCount} items • ${order.updatedAt}",
                                style = MaterialTheme.typography.bodySmall,
                                color = SeaMobileColors.OnSurfaceVariant,
                            )
                            Text(
                                text = formatVnd(order.totalVnd),
                                style = MaterialTheme.typography.labelLarge,
                                color = SeaMobileColors.OnSurface,
                                fontWeight = FontWeight.Bold,
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun ProfileScreen(
    config: OdooServerConfig,
    sessionUid: Int? = null,
    onSignOut: () -> Unit,
    modifier: Modifier = Modifier,
) {
    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(SeaMobileColors.Surface),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        item {
            Surface(
                color = SeaMobileColors.SurfaceContainerLowest,
                shape = RoundedCornerShape(16.dp),
                border = BorderStroke(1.dp, SeaMobileColors.HairlineBorder),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(14.dp),
                ) {
                    Box(
                        modifier = Modifier
                            .size(56.dp)
                            .clip(CircleShape)
                            .background(SeaMobileColors.PrimaryContainer),
                        contentAlignment = Alignment.Center,
                    ) {
                        Text(
                            text = config.username.take(2).uppercase().ifBlank { "AD" },
                            style = MaterialTheme.typography.headlineMedium,
                            color = SeaMobileColors.OnPrimary,
                        )
                    }
                    Column {
                        Text(
                            text = config.username,
                            style = MaterialTheme.typography.headlineSmall,
                            color = SeaMobileColors.OnSurface,
                        )
                        Text(
                            text = "Senior Sales Executive • Odoo 20",
                            style = MaterialTheme.typography.bodySmall,
                            color = SeaMobileColors.OnSurfaceVariant,
                        )
                    }
                }
            }
        }

        item {
            Surface(
                color = SeaMobileColors.SurfaceContainerLowest,
                shape = RoundedCornerShape(16.dp),
                border = BorderStroke(1.dp, SeaMobileColors.HairlineBorder),
            ) {
                Column(
                    modifier = Modifier.fillMaxWidth().padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        PulsingStatusDot(size = 8.dp)
                        Text(
                            text = "Active Odoo Connection",
                            style = MaterialTheme.typography.headlineSmall,
                            color = SeaMobileColors.OnSurface,
                        )
                    }
                    InfoLine("Server URL", config.normalizedServerUrl)
                    InfoLine("Database", config.database)
                    InfoLine("Account", config.username)
                    if (sessionUid != null && sessionUid > 0) {
                        InfoLine("Session UID", "#$sessionUid")
                    }
                }
            }
        }

        item {
            Surface(
                color = SeaMobileColors.Rose50,
                shape = RoundedCornerShape(12.dp),
                border = BorderStroke(1.dp, SeaMobileColors.RoseBorder),
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .clickable(onClick = onSignOut),
            ) {
                Box(
                    modifier = Modifier.padding(vertical = 14.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        text = "Sign Out & Switch Server",
                        style = MaterialTheme.typography.labelLarge,
                        color = SeaMobileColors.Rose700,
                    )
                }
            }
        }
    }
}

@Composable
private fun InfoLine(label: String, value: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        Text(text = label, style = MaterialTheme.typography.bodySmall, color = SeaMobileColors.OnSurfaceVariant)
        Spacer(modifier = Modifier.width(12.dp))
        Text(
            text = value,
            style = MaterialTheme.typography.labelMedium,
            fontFamily = FontFamily.Monospace,
            color = SeaMobileColors.OnSurface,
        )
    }
}
