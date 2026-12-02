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
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.seasalemobile.network.OdooSaleOrderDetailDto
import com.example.seasalemobile.ui.components.PulsingStatusDot
import com.example.seasalemobile.ui.components.SeaMobileLogoMark
import com.example.seasalemobile.ui.icons.AppIcons
import com.example.seasalemobile.ui.model.SalesOrderItem
import com.example.seasalemobile.ui.model.formatVnd
import com.example.seasalemobile.ui.theme.SeaMobileColors
import kotlinx.coroutines.launch
import kotlin.math.roundToLong

@Composable
fun OrderDetailsScreen(
    orderSummary: SalesOrderItem,
    orderDetail: OdooSaleOrderDetailDto?,
    isLoading: Boolean,
    errorMessage: String?,
    onBack: () -> Unit,
    onRefresh: () -> Unit,
    onConfirmOrder: suspend (Int) -> Result<Boolean>,
) {
    val coroutineScope = rememberCoroutineScope()
    var isConfirming by remember { mutableStateOf(false) }
    var actionError by remember { mutableStateOf<String?>(null) }

    val displayOrderNumber = orderDetail?.name ?: orderSummary.orderNumber
    val displayStatus = when (orderDetail?.state) {
        "sale" -> "Confirmed"
        "sent" -> "Quotation Sent"
        "done" -> "Delivered"
        "cancel" -> "Cancelled"
        "draft" -> "Draft"
        else -> orderSummary.status
    }
    val (badgeBg, badgeText, badgeBorder) = when (displayStatus) {
        "Confirmed" -> Triple(SeaMobileColors.Emerald50, SeaMobileColors.Emerald700, SeaMobileColors.EmeraldBorder)
        "Delivered" -> Triple(SeaMobileColors.SurfaceContainerHigh, SeaMobileColors.Primary, SeaMobileColors.PrimaryFixed)
        "Cancelled" -> Triple(SeaMobileColors.Rose50, SeaMobileColors.Rose700, SeaMobileColors.RoseBorder)
        else -> Triple(SeaMobileColors.Amber50, SeaMobileColors.Amber700, SeaMobileColors.AmberBorder)
    }

    val canConfirm = orderDetail != null && (orderDetail.state == "draft" || orderDetail.state == "sent")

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
                        Column {
                            Text(
                                text = displayOrderNumber,
                                style = MaterialTheme.typography.headlineSmall,
                                color = SeaMobileColors.OnSurface,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(5.dp),
                            ) {
                                PulsingStatusDot(size = 6.dp)
                                Text(
                                    text = "Odoo 20 • sale.order",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = SeaMobileColors.OnSurfaceVariant,
                                )
                            }
                        }
                    }

                    Box(
                        modifier = Modifier
                            .size(38.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .background(SeaMobileColors.SurfaceContainerLow)
                            .clickable(enabled = !isLoading, onClick = onRefresh),
                        contentAlignment = Alignment.Center,
                    ) {
                        if (isLoading) {
                            CircularProgressIndicator(
                                color = SeaMobileColors.Primary,
                                strokeWidth = 2.dp,
                                modifier = Modifier.size(16.dp),
                            )
                        } else {
                            Icon(
                                imageVector = AppIcons.Sync,
                                contentDescription = "Refresh Order",
                                tint = SeaMobileColors.Primary,
                                modifier = Modifier.size(18.dp),
                            )
                        }
                    }
                }
            }
        },
        bottomBar = {
            if (canConfirm) {
                Surface(
                    color = SeaMobileColors.SurfaceContainerLowest.copy(alpha = 0.98f),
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
                                text = "Order Total",
                                style = MaterialTheme.typography.labelSmall,
                                color = SeaMobileColors.OnSurfaceVariant,
                            )
                            Text(
                                text = formatVnd(orderDetail.amountTotal.roundToLong()),
                                style = MaterialTheme.typography.headlineSmall,
                                color = SeaMobileColors.Primary,
                                fontWeight = FontWeight.Bold,
                            )
                        }

                        Surface(
                            color = SeaMobileColors.Primary,
                            shape = RoundedCornerShape(10.dp),
                            shadowElevation = 3.dp,
                            modifier = Modifier
                                .height(46.dp)
                                .clip(RoundedCornerShape(10.dp))
                                .clickable(enabled = !isConfirming) {
                                    actionError = null
                                    isConfirming = true
                                    coroutineScope.launch {
                                        val res = onConfirmOrder(orderDetail.id)
                                        isConfirming = false
                                        res.onFailure { err ->
                                            actionError = err.message ?: "Failed to confirm order"
                                        }
                                    }
                                },
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 18.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                            ) {
                                if (isConfirming) {
                                    CircularProgressIndicator(
                                        color = SeaMobileColors.OnPrimary,
                                        strokeWidth = 2.dp,
                                        modifier = Modifier.size(16.dp),
                                    )
                                    Text(
                                        text = "Confirming...",
                                        style = MaterialTheme.typography.labelLarge,
                                        color = SeaMobileColors.OnPrimary,
                                    )
                                } else {
                                    Icon(
                                        imageVector = AppIcons.VerifiedUser,
                                        contentDescription = null,
                                        tint = SeaMobileColors.OnPrimary,
                                        modifier = Modifier.size(18.dp),
                                    )
                                    Text(
                                        text = "Confirm Order",
                                        style = MaterialTheme.typography.labelLarge,
                                        color = SeaMobileColors.OnPrimary,
                                    )
                                }
                            }
                        }
                    }
                }
            }
        },
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            if (isLoading && orderDetail == null) {
                item {
                    Surface(
                        color = SeaMobileColors.SurfaceContainerLowest,
                        shape = RoundedCornerShape(16.dp),
                        border = BorderStroke(1.dp, SeaMobileColors.HairlineBorder),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Row(
                            modifier = Modifier.padding(24.dp),
                            horizontalArrangement = Arrangement.Center,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            CircularProgressIndicator(
                                color = SeaMobileColors.Primary,
                                strokeWidth = 2.5.dp,
                                modifier = Modifier.size(22.dp),
                            )
                            Spacer(modifier = Modifier.width(12.dp))
                            Text(
                                text = "Loading order details from Odoo 20...",
                                style = MaterialTheme.typography.bodyMedium,
                                color = SeaMobileColors.OnSurfaceVariant,
                            )
                        }
                    }
                }
            }

            if (errorMessage != null) {
                item {
                    Surface(
                        color = SeaMobileColors.Rose50,
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(1.dp, SeaMobileColors.RoseBorder),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(14.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Text(
                                text = errorMessage,
                                style = MaterialTheme.typography.bodySmall,
                                color = SeaMobileColors.Rose700,
                                modifier = Modifier.weight(1f),
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "Retry",
                                style = MaterialTheme.typography.labelMedium,
                                color = SeaMobileColors.Primary,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.clickable(onClick = onRefresh),
                            )
                        }
                    }
                }
            }

            if (actionError != null) {
                item {
                    Surface(
                        color = SeaMobileColors.Rose50,
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(1.dp, SeaMobileColors.RoseBorder),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Text(
                            text = actionError!!,
                            style = MaterialTheme.typography.bodySmall,
                            color = SeaMobileColors.Rose700,
                            modifier = Modifier.padding(14.dp),
                        )
                    }
                }
            }

            // 1. Order Overview Card
            item {
                Surface(
                    color = SeaMobileColors.SurfaceContainerLowest,
                    shape = RoundedCornerShape(16.dp),
                    border = BorderStroke(1.dp, SeaMobileColors.HairlineBorder),
                ) {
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
                            Column {
                                Text(
                                    text = displayOrderNumber,
                                    style = MaterialTheme.typography.headlineMedium,
                                    color = SeaMobileColors.Primary,
                                    fontWeight = FontWeight.Bold,
                                )
                                if (orderDetail != null) {
                                    Text(
                                        text = "Odoo ID #${orderDetail.id}",
                                        style = MaterialTheme.typography.labelSmall,
                                        fontFamily = FontFamily.Monospace,
                                        color = SeaMobileColors.OnSurfaceVariant,
                                    )
                                }
                            }
                            Surface(
                                color = badgeBg,
                                shape = RoundedCornerShape(999.dp),
                                border = BorderStroke(1.dp, badgeBorder),
                            ) {
                                Text(
                                    text = displayStatus,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = badgeText,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                                )
                            }
                        }

                        HorizontalDivider(color = SeaMobileColors.HairlineBorder)

                        OrderMetaRow(
                            "Order Date",
                            orderDetail?.dateOrder?.take(19)?.ifBlank { orderSummary.updatedAt } ?: orderSummary.updatedAt,
                        )
                        orderDetail?.validityDate?.takeIf { it.isNotBlank() }?.let {
                            OrderMetaRow("Expiration", it)
                        }
                        orderDetail?.salespersonName?.takeIf { it.isNotBlank() }?.let {
                            OrderMetaRow("Salesperson", it)
                        }
                        orderDetail?.clientOrderRef?.takeIf { it.isNotBlank() }?.let {
                            OrderMetaRow("Reference", it)
                        }
                    }
                }
            }

            // 2. Customer / Partner Card
            item {
                Surface(
                    color = SeaMobileColors.SurfaceContainerLowest,
                    shape = RoundedCornerShape(16.dp),
                    border = BorderStroke(1.dp, SeaMobileColors.HairlineBorder),
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(30.dp)
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(SeaMobileColors.SurfaceContainerLow),
                                contentAlignment = Alignment.Center,
                            ) {
                                Icon(
                                    imageVector = AppIcons.Person,
                                    contentDescription = null,
                                    tint = SeaMobileColors.Primary,
                                    modifier = Modifier.size(17.dp),
                                )
                            }
                            Text(
                                text = "Customer Information",
                                style = MaterialTheme.typography.headlineSmall,
                                color = SeaMobileColors.OnSurface,
                            )
                        }

                        OrderMetaRow("Partner", orderDetail?.partnerName ?: orderSummary.customerName)
                        orderDetail?.partnerPhone?.takeIf { it.isNotBlank() }?.let {
                            OrderMetaRow("Phone", it)
                        }
                        orderDetail?.partnerAddress?.takeIf { it.isNotBlank() }?.let {
                            OrderMetaRow("Address", it)
                        }
                        orderDetail?.shippingAddress?.takeIf { it.isNotBlank() }?.let {
                            OrderMetaRow("Delivery Address", it)
                        }
                    }
                }
            }

            // 3. Order Lines
            if (orderDetail != null) {
                item {
                    Text(
                        text = "Order Lines (${orderDetail.lines.size})",
                        style = MaterialTheme.typography.headlineSmall,
                        color = SeaMobileColors.OnSurface,
                    )
                }

                if (orderDetail.lines.isEmpty()) {
                    item {
                        Surface(
                            color = SeaMobileColors.SurfaceContainerLowest,
                            shape = RoundedCornerShape(14.dp),
                            border = BorderStroke(1.dp, SeaMobileColors.HairlineBorder),
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            Text(
                                text = "No order lines on this sales order.",
                                style = MaterialTheme.typography.bodySmall,
                                color = SeaMobileColors.OnSurfaceVariant,
                                modifier = Modifier.padding(16.dp),
                            )
                        }
                    }
                } else {
                    items(orderDetail.lines, key = { it.id }) { line ->
                        Surface(
                            color = SeaMobileColors.SurfaceContainerLowest,
                            shape = RoundedCornerShape(14.dp),
                            border = BorderStroke(1.dp, SeaMobileColors.HairlineBorder),
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(14.dp),
                                verticalArrangement = Arrangement.spacedBy(6.dp),
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.Top,
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = line.productName,
                                            style = MaterialTheme.typography.labelLarge,
                                            color = SeaMobileColors.OnSurface,
                                        )
                                        if (line.description.isNotBlank() && line.description != line.productName) {
                                            Text(
                                                text = line.description,
                                                style = MaterialTheme.typography.bodySmall,
                                                color = SeaMobileColors.OnSurfaceVariant,
                                                maxLines = 2,
                                                overflow = TextOverflow.Ellipsis,
                                            )
                                        }
                                    }
                                    Spacer(modifier = Modifier.width(10.dp))
                                    Text(
                                        text = formatVnd(line.priceTotal.roundToLong()),
                                        style = MaterialTheme.typography.labelLarge,
                                        color = SeaMobileColors.Primary,
                                        fontWeight = FontWeight.Bold,
                                    )
                                }

                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    Text(
                                        text = "${formatQty(line.quantity)} ${line.uomName} × ${formatVnd(line.priceUnit.roundToLong())}",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = SeaMobileColors.OnSurfaceVariant,
                                    )
                                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                        if (line.discount > 0.0) {
                                            Surface(
                                                color = SeaMobileColors.Emerald50,
                                                shape = RoundedCornerShape(6.dp),
                                                border = BorderStroke(1.dp, SeaMobileColors.EmeraldBorder),
                                            ) {
                                                Text(
                                                    text = "-${formatQty(line.discount)}%",
                                                    style = MaterialTheme.typography.labelSmall,
                                                    color = SeaMobileColors.Emerald700,
                                                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                                                )
                                            }
                                        }
                                        if (line.qtyDelivered > 0.0) {
                                            Surface(
                                                color = SeaMobileColors.SurfaceContainerLow,
                                                shape = RoundedCornerShape(6.dp),
                                            ) {
                                                Text(
                                                    text = "Delivered ${formatQty(line.qtyDelivered)}",
                                                    style = MaterialTheme.typography.labelSmall,
                                                    color = SeaMobileColors.Primary,
                                                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                // 4. Financial Totals
                item {
                    Surface(
                        color = SeaMobileColors.SurfaceContainerLowest,
                        shape = RoundedCornerShape(16.dp),
                        border = BorderStroke(1.dp, SeaMobileColors.HairlineBorder),
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            OrderMetaRow("Untaxed Amount", formatVnd(orderDetail.amountUntaxed.roundToLong()))
                            OrderMetaRow("Taxes", formatVnd(orderDetail.amountTax.roundToLong()))
                            HorizontalDivider(color = SeaMobileColors.HairlineBorder)
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                            ) {
                                Text(
                                    text = "Total",
                                    style = MaterialTheme.typography.headlineSmall,
                                    color = SeaMobileColors.OnSurface,
                                )
                                Text(
                                    text = formatVnd(orderDetail.amountTotal.roundToLong()),
                                    style = MaterialTheme.typography.headlineSmall,
                                    color = SeaMobileColors.Primary,
                                    fontWeight = FontWeight.Bold,
                                )
                            }
                        }
                    }
                }

                // 5. Terms / Order Note
                if (!orderDetail.note.isNullOrBlank()) {
                    item {
                        Surface(
                            color = SeaMobileColors.SurfaceContainerLowest,
                            shape = RoundedCornerShape(16.dp),
                            border = BorderStroke(1.dp, SeaMobileColors.HairlineBorder),
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(16.dp),
                                verticalArrangement = Arrangement.spacedBy(6.dp),
                            ) {
                                Text(
                                    text = "Order Note / Terms",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = SeaMobileColors.OnSurface,
                                )
                                Text(
                                    text = orderDetail.note,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = SeaMobileColors.OnSurfaceVariant,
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
private fun OrderMetaRow(label: String, value: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodySmall,
            color = SeaMobileColors.OnSurfaceVariant,
        )
        Spacer(modifier = Modifier.width(12.dp))
        Text(
            text = value,
            style = MaterialTheme.typography.labelMedium,
            color = SeaMobileColors.OnSurface,
            fontWeight = FontWeight.Medium,
        )
    }
}

private fun formatQty(value: Double): String {
    val asLong = value.roundToLong()
    return if (kotlin.math.abs(value - asLong.toDouble()) < 0.0001) {
        asLong.toString()
    } else {
        value.toString()
    }
}
