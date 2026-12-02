package com.example.seasalemobile.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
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
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.seasalemobile.config.OdooServerConfig
import com.example.seasalemobile.network.OdooPartnerDto
import com.example.seasalemobile.network.OdooSaleOrderDto
import com.example.seasalemobile.ui.components.ProductMedia
import com.example.seasalemobile.ui.components.PulsingStatusDot
import com.example.seasalemobile.ui.components.SeaMobileLogoMark
import com.example.seasalemobile.ui.icons.AppIcons
import com.example.seasalemobile.ui.model.CartItem
import com.example.seasalemobile.ui.model.formatVnd
import com.example.seasalemobile.ui.theme.SeaMobileColors
import kotlinx.coroutines.launch
import kotlin.math.roundToLong

@Composable
fun CheckoutScreen(
    cartItems: List<CartItem>,
    promoApplied: Boolean,
    config: OdooServerConfig,
    customers: List<OdooPartnerDto>,
    selectedPartner: OdooPartnerDto?,
    currentUserPartner: OdooPartnerDto? = null,
    draftOrderNumber: String? = null,
    isLoadingCustomers: Boolean,
    onSelectPartner: (OdooPartnerDto) -> Unit,
    onSearchCustomers: (String) -> Unit,
    onCreateCustomer: suspend (name: String, phone: String?, street: String?) -> Result<OdooPartnerDto>,
    onPlaceOrder: suspend (
        partnerId: Int,
        confirmImmediately: Boolean,
        note: String?,
        clientOrderRef: String?,
    ) -> Result<OdooSaleOrderDto>,
    onBack: () -> Unit,
    onViewOrderDetail: (OdooSaleOrderDto) -> Unit = {},
    onViewOrders: () -> Unit,
    onContinueShopping: () -> Unit,
) {
    val coroutineScope = rememberCoroutineScope()

    var showCustomerPicker by remember { mutableStateOf(false) }
    var customerSearchQuery by remember { mutableStateOf("") }
    var showNewCustomerForm by remember { mutableStateOf(false) }
    var newCustomerName by remember { mutableStateOf("") }
    var newCustomerPhone by remember { mutableStateOf("") }
    var newCustomerStreet by remember { mutableStateOf("") }
    var isCreatingCustomer by remember { mutableStateOf(false) }
    var customerFormError by remember { mutableStateOf<String?>(null) }

    var clientOrderRef by remember { mutableStateOf("") }
    var orderNote by remember { mutableStateOf("") }
    var confirmImmediately by remember { mutableStateOf(true) }

    var isSubmitting by remember { mutableStateOf(false) }
    var submitError by remember { mutableStateOf<String?>(null) }
    var placedOrder by remember { mutableStateOf<OdooSaleOrderDto?>(null) }

    val subtotal = cartItems.sumOf { it.product.priceVnd * it.quantity }
    val discount = if (promoApplied) (subtotal * 0.20).toLong() else 0L
    val total = (subtotal - discount).coerceAtLeast(0L)
    val totalQty = cartItems.sumOf { it.quantity }

    val inputColors = OutlinedTextFieldDefaults.colors(
        focusedBorderColor = SeaMobileColors.SecondaryAccent,
        unfocusedBorderColor = SeaMobileColors.OutlineVariant,
        focusedContainerColor = SeaMobileColors.SurfaceContainerLowest,
        unfocusedContainerColor = SeaMobileColors.SurfaceContainerLowest,
        focusedTextColor = SeaMobileColors.OnSurface,
        unfocusedTextColor = SeaMobileColors.OnSurface,
    )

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
                                .clickable(enabled = !isSubmitting) {
                                    if (placedOrder != null) onViewOrders() else onBack()
                                },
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
                                text = if (placedOrder != null) "Order Confirmed" else "Checkout",
                                style = MaterialTheme.typography.headlineSmall,
                                color = SeaMobileColors.OnSurface,
                            )
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(5.dp),
                            ) {
                                PulsingStatusDot(size = 6.dp)
                                Text(
                                    text = "Odoo 20 (${config.database}) • sale.order",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = SeaMobileColors.OnSurfaceVariant,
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
                            text = config.username.take(2).uppercase().ifBlank { "AD" },
                            style = MaterialTheme.typography.labelSmall,
                            color = SeaMobileColors.OnPrimary,
                            fontWeight = FontWeight.Bold,
                        )
                    }
                }
            }
        },
        bottomBar = {
            if (placedOrder == null) {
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
                                text = "Total ($totalQty items)",
                                style = MaterialTheme.typography.labelSmall,
                                color = SeaMobileColors.OnSurfaceVariant,
                            )
                            Text(
                                text = formatVnd(total),
                                style = MaterialTheme.typography.headlineSmall,
                                color = SeaMobileColors.Primary,
                                fontWeight = FontWeight.Bold,
                            )
                        }

                        val canSubmit = !isSubmitting && cartItems.isNotEmpty() && selectedPartner != null
                        Surface(
                            color = if (canSubmit) SeaMobileColors.Primary else SeaMobileColors.OutlineVariant,
                            shape = RoundedCornerShape(10.dp),
                            shadowElevation = if (canSubmit) 3.dp else 0.dp,
                            modifier = Modifier
                                .height(48.dp)
                                .clip(RoundedCornerShape(10.dp))
                                .clickable(enabled = canSubmit) {
                                    val partner = selectedPartner ?: return@clickable
                                    submitError = null
                                    isSubmitting = true
                                    coroutineScope.launch {
                                        val result = onPlaceOrder(
                                            partner.id,
                                            confirmImmediately,
                                            orderNote.trim().takeIf { it.isNotEmpty() },
                                            clientOrderRef.trim().takeIf { it.isNotEmpty() },
                                        )
                                        isSubmitting = false
                                        result.onSuccess { created ->
                                            placedOrder = created
                                        }.onFailure { err ->
                                            submitError = err.message ?: "Failed to create sale.order on Odoo 20"
                                        }
                                    }
                                },
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 18.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                            ) {
                                if (isSubmitting) {
                                    CircularProgressIndicator(
                                        color = SeaMobileColors.OnPrimary,
                                        strokeWidth = 2.dp,
                                        modifier = Modifier.size(18.dp),
                                    )
                                    Text(
                                        text = "Placing on Odoo...",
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
                                        text = if (confirmImmediately) "Confirm & Order" else "Save Quotation",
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
        val confirmed = placedOrder
        if (confirmed != null) {
            OrderPlacedSuccessView(
                order = confirmed,
                onViewOrderDetail = { onViewOrderDetail(confirmed) },
                onViewOrders = onViewOrders,
                onContinueShopping = onContinueShopping,
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding),
            )
        } else {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp),
            ) {
                // 1. Customer (res.partner) Card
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
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(32.dp)
                                            .clip(RoundedCornerShape(8.dp))
                                            .background(SeaMobileColors.SurfaceContainerLow),
                                        contentAlignment = Alignment.Center,
                                    ) {
                                        Icon(
                                            imageVector = AppIcons.Person,
                                            contentDescription = null,
                                            tint = SeaMobileColors.Primary,
                                            modifier = Modifier.size(18.dp),
                                        )
                                    }
                                    Column {
                                        Text(
                                            text = "Customer (Odoo Partner)",
                                            style = MaterialTheme.typography.headlineSmall,
                                            color = SeaMobileColors.OnSurface,
                                        )
                                        Text(
                                            text = "res.partner • Required for sale.order",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = SeaMobileColors.OnSurfaceVariant,
                                        )
                                    }
                                }

                                Surface(
                                    color = SeaMobileColors.SurfaceContainerLow,
                                    shape = RoundedCornerShape(8.dp),
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(8.dp))
                                        .clickable { showCustomerPicker = !showCustomerPicker },
                                ) {
                                    Text(
                                        text = if (showCustomerPicker) "Done" else "Change",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = SeaMobileColors.Primary,
                                        fontWeight = FontWeight.SemiBold,
                                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                                    )
                                }
                            }

                            if (selectedPartner != null) {
                                Surface(
                                    color = SeaMobileColors.SurfaceContainerLow,
                                    shape = RoundedCornerShape(12.dp),
                                    border = BorderStroke(1.dp, SeaMobileColors.PrimaryFixed),
                                ) {
                                    Column(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(12.dp),
                                        verticalArrangement = Arrangement.spacedBy(4.dp),
                                    ) {
                                        val isLoggedInUserPartner = currentUserPartner != null && selectedPartner.id == currentUserPartner.id
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically,
                                        ) {
                                            Text(
                                                text = selectedPartner.name,
                                                style = MaterialTheme.typography.labelLarge,
                                                color = SeaMobileColors.OnSurface,
                                                modifier = Modifier.weight(1f),
                                            )
                                            if (isLoggedInUserPartner) {
                                                Surface(
                                                    color = SeaMobileColors.Emerald50,
                                                    shape = RoundedCornerShape(999.dp),
                                                    border = BorderStroke(1.dp, SeaMobileColors.EmeraldBorder),
                                                ) {
                                                    Text(
                                                        text = "User Partner",
                                                        style = MaterialTheme.typography.labelSmall,
                                                        color = SeaMobileColors.Emerald700,
                                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp),
                                                    )
                                                }
                                                Spacer(modifier = Modifier.width(6.dp))
                                            }
                                            Text(
                                                text = "#${selectedPartner.id}",
                                                style = MaterialTheme.typography.labelSmall,
                                                fontFamily = FontFamily.Monospace,
                                                color = SeaMobileColors.Primary,
                                            )
                                        }
                                        val details = listOfNotNull(
                                            selectedPartner.phone?.takeIf { it.isNotBlank() },
                                            selectedPartner.email?.takeIf { it.isNotBlank() },
                                            selectedPartner.street?.takeIf { it.isNotBlank() },
                                            selectedPartner.city?.takeIf { it.isNotBlank() },
                                        ).joinToString(" • ")
                                        if (details.isNotBlank()) {
                                            Text(
                                                text = details,
                                                style = MaterialTheme.typography.bodySmall,
                                                color = SeaMobileColors.OnSurfaceVariant,
                                            )
                                        }
                                        if (!isLoggedInUserPartner && currentUserPartner != null) {
                                            Text(
                                                text = "Use logged-in user partner (${currentUserPartner.name})",
                                                style = MaterialTheme.typography.labelSmall,
                                                color = SeaMobileColors.SecondaryAccent,
                                                fontWeight = FontWeight.SemiBold,
                                                modifier = Modifier.clickable {
                                                    onSelectPartner(currentUserPartner)
                                                    showCustomerPicker = false
                                                },
                                            )
                                        }
                                    }
                                }
                            } else if (isLoadingCustomers) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                ) {
                                    CircularProgressIndicator(
                                        strokeWidth = 2.dp,
                                        color = SeaMobileColors.Primary,
                                        modifier = Modifier.size(16.dp),
                                    )
                                    Text(
                                        text = "Loading customers from Odoo 20...",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = SeaMobileColors.OnSurfaceVariant,
                                    )
                                }
                            } else {
                                Surface(
                                    color = SeaMobileColors.Amber50,
                                    shape = RoundedCornerShape(10.dp),
                                    border = BorderStroke(1.dp, SeaMobileColors.AmberBorder),
                                ) {
                                    Text(
                                        text = "Tap Change to select or create an Odoo customer.",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = SeaMobileColors.Amber700,
                                        modifier = Modifier.padding(10.dp),
                                    )
                                }
                            }

                            AnimatedVisibility(
                                visible = showCustomerPicker,
                                enter = expandVertically() + fadeIn(),
                                exit = shrinkVertically() + fadeOut(),
                            ) {
                                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                    HorizontalDivider(color = SeaMobileColors.HairlineBorder)

                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                    ) {
                                        OutlinedTextField(
                                            value = customerSearchQuery,
                                            onValueChange = { customerSearchQuery = it },
                                            placeholder = {
                                                Text("Search name, phone, address...", style = MaterialTheme.typography.bodySmall)
                                            },
                                            singleLine = true,
                                            shape = RoundedCornerShape(8.dp),
                                            colors = inputColors,
                                            modifier = Modifier.weight(1f),
                                        )
                                        Surface(
                                            color = SeaMobileColors.Primary,
                                            shape = RoundedCornerShape(8.dp),
                                            modifier = Modifier
                                                .height(52.dp)
                                                .clip(RoundedCornerShape(8.dp))
                                                .clickable { onSearchCustomers(customerSearchQuery) },
                                        ) {
                                            Box(
                                                modifier = Modifier.padding(horizontal = 14.dp),
                                                contentAlignment = Alignment.Center,
                                            ) {
                                                Icon(
                                                    imageVector = AppIcons.Search,
                                                    contentDescription = "Search Customers",
                                                    tint = SeaMobileColors.OnPrimary,
                                                    modifier = Modifier.size(18.dp),
                                                )
                                            }
                                        }
                                    }

                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically,
                                    ) {
                                        Text(
                                            text = if (isLoadingCustomers) "Refreshing..." else "${customers.size} customers",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = SeaMobileColors.OnSurfaceVariant,
                                        )
                                        Surface(
                                            color = SeaMobileColors.Emerald50,
                                            shape = RoundedCornerShape(8.dp),
                                            border = BorderStroke(1.dp, SeaMobileColors.EmeraldBorder),
                                            modifier = Modifier
                                                .clip(RoundedCornerShape(8.dp))
                                                .clickable {
                                                    customerFormError = null
                                                    showNewCustomerForm = !showNewCustomerForm
                                                },
                                        ) {
                                            Row(
                                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.spacedBy(4.dp),
                                            ) {
                                                Icon(
                                                    imageVector = if (showNewCustomerForm) AppIcons.Close else AppIcons.Add,
                                                    contentDescription = null,
                                                    tint = SeaMobileColors.Emerald700,
                                                    modifier = Modifier.size(14.dp),
                                                )
                                                Text(
                                                    text = if (showNewCustomerForm) "Cancel" else "New Customer",
                                                    style = MaterialTheme.typography.labelSmall,
                                                    color = SeaMobileColors.Emerald700,
                                                    fontWeight = FontWeight.SemiBold,
                                                )
                                            }
                                        }
                                    }

                                    AnimatedVisibility(visible = showNewCustomerForm) {
                                        Surface(
                                            color = SeaMobileColors.Surface,
                                            shape = RoundedCornerShape(12.dp),
                                            border = BorderStroke(1.dp, SeaMobileColors.HairlineBorder),
                                        ) {
                                            Column(
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .padding(12.dp),
                                                verticalArrangement = Arrangement.spacedBy(8.dp),
                                            ) {
                                                Text(
                                                    text = "Create Partner on Odoo 20",
                                                    style = MaterialTheme.typography.labelLarge,
                                                    color = SeaMobileColors.OnSurface,
                                                )
                                                OutlinedTextField(
                                                    value = newCustomerName,
                                                    onValueChange = { newCustomerName = it },
                                                    label = { Text("Customer Name *") },
                                                    singleLine = true,
                                                    shape = RoundedCornerShape(8.dp),
                                                    colors = inputColors,
                                                    modifier = Modifier.fillMaxWidth(),
                                                )
                                                OutlinedTextField(
                                                    value = newCustomerPhone,
                                                    onValueChange = { newCustomerPhone = it },
                                                    label = { Text("Phone Number") },
                                                    singleLine = true,
                                                    shape = RoundedCornerShape(8.dp),
                                                    colors = inputColors,
                                                    modifier = Modifier.fillMaxWidth(),
                                                )
                                                OutlinedTextField(
                                                    value = newCustomerStreet,
                                                    onValueChange = { newCustomerStreet = it },
                                                    label = { Text("Delivery Address") },
                                                    singleLine = true,
                                                    shape = RoundedCornerShape(8.dp),
                                                    colors = inputColors,
                                                    modifier = Modifier.fillMaxWidth(),
                                                )
                                                if (customerFormError != null) {
                                                    Text(
                                                        text = customerFormError!!,
                                                        style = MaterialTheme.typography.bodySmall,
                                                        color = SeaMobileColors.Rose700,
                                                    )
                                                }
                                                Surface(
                                                    color = SeaMobileColors.Primary,
                                                    shape = RoundedCornerShape(8.dp),
                                                    modifier = Modifier
                                                        .fillMaxWidth()
                                                        .height(42.dp)
                                                        .clip(RoundedCornerShape(8.dp))
                                                        .clickable(enabled = !isCreatingCustomer) {
                                                            customerFormError = null
                                                            isCreatingCustomer = true
                                                            coroutineScope.launch {
                                                                val res = onCreateCustomer(
                                                                    newCustomerName,
                                                                    newCustomerPhone,
                                                                    newCustomerStreet,
                                                                )
                                                                isCreatingCustomer = false
                                                                res.onSuccess { created ->
                                                                    onSelectPartner(created)
                                                                    newCustomerName = ""
                                                                    newCustomerPhone = ""
                                                                    newCustomerStreet = ""
                                                                    showNewCustomerForm = false
                                                                    showCustomerPicker = false
                                                                }.onFailure { err ->
                                                                    customerFormError = err.message ?: "Failed to create customer"
                                                                }
                                                            }
                                                        },
                                                ) {
                                                    Box(contentAlignment = Alignment.Center) {
                                                        if (isCreatingCustomer) {
                                                            CircularProgressIndicator(
                                                                color = SeaMobileColors.OnPrimary,
                                                                strokeWidth = 2.dp,
                                                                modifier = Modifier.size(18.dp),
                                                            )
                                                        } else {
                                                            Text(
                                                                text = "Save & Select Customer",
                                                                style = MaterialTheme.typography.labelLarge,
                                                                color = SeaMobileColors.OnPrimary,
                                                            )
                                                        }
                                                    }
                                                }
                                            }
                                        }
                                    }

                                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                        customers.take(8).forEach { partner ->
                                            val isSelected = selectedPartner?.id == partner.id
                                            Surface(
                                                color = if (isSelected) SeaMobileColors.SurfaceContainerLow else SeaMobileColors.Surface,
                                                shape = RoundedCornerShape(10.dp),
                                                border = BorderStroke(
                                                    1.dp,
                                                    if (isSelected) SeaMobileColors.Primary else SeaMobileColors.HairlineBorder,
                                                ),
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .clip(RoundedCornerShape(10.dp))
                                                    .clickable {
                                                        onSelectPartner(partner)
                                                        showCustomerPicker = false
                                                    },
                                            ) {
                                                Row(
                                                    modifier = Modifier
                                                        .fillMaxWidth()
                                                        .padding(horizontal = 12.dp, vertical = 10.dp),
                                                    horizontalArrangement = Arrangement.SpaceBetween,
                                                    verticalAlignment = Alignment.CenterVertically,
                                                ) {
                                                    Column(modifier = Modifier.weight(1f)) {
                                                        Text(
                                                            text = partner.name,
                                                            style = MaterialTheme.typography.labelLarge,
                                                            color = SeaMobileColors.OnSurface,
                                                            maxLines = 1,
                                                            overflow = TextOverflow.Ellipsis,
                                                        )
                                                        val sub = listOfNotNull(
                                                            partner.phone?.takeIf { it.isNotBlank() },
                                                            partner.street?.takeIf { it.isNotBlank() },
                                                        ).joinToString(" • ")
                                                        if (sub.isNotBlank()) {
                                                            Text(
                                                                text = sub,
                                                                style = MaterialTheme.typography.bodySmall,
                                                                color = SeaMobileColors.OnSurfaceVariant,
                                                                maxLines = 1,
                                                                overflow = TextOverflow.Ellipsis,
                                                            )
                                                        }
                                                    }
                                                    if (isSelected) {
                                                        Icon(
                                                            imageVector = AppIcons.Check,
                                                            contentDescription = "Selected",
                                                            tint = SeaMobileColors.Primary,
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
                    }
                }

                // 2. Order Items Summary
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
                                Text(
                                    text = "Order Items ($totalQty)",
                                    style = MaterialTheme.typography.headlineSmall,
                                    color = SeaMobileColors.OnSurface,
                                )
                                Text(
                                    text = "Edit Cart",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = SeaMobileColors.SecondaryAccent,
                                    fontWeight = FontWeight.SemiBold,
                                    modifier = Modifier.clickable(enabled = !isSubmitting, onClick = onBack),
                                )
                            }

                            cartItems.forEach { item ->
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                                ) {
                                    ProductMedia(
                                        product = item.product,
                                        modifier = Modifier
                                            .size(48.dp)
                                            .clip(RoundedCornerShape(8.dp)),
                                    )
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = item.product.name,
                                            style = MaterialTheme.typography.labelMedium,
                                            color = SeaMobileColors.OnSurface,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis,
                                        )
                                        val meta = buildString {
                                            append("${item.quantity} × ${formatVnd(item.product.priceVnd)}")
                                            if (item.selectedVariant.isNotBlank()) {
                                                append(" • ${item.selectedVariant}")
                                            }
                                        }
                                        Text(
                                            text = meta,
                                            style = MaterialTheme.typography.bodySmall,
                                            color = SeaMobileColors.OnSurfaceVariant,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis,
                                        )
                                    }
                                    Text(
                                        text = formatVnd(item.product.priceVnd * item.quantity),
                                        style = MaterialTheme.typography.labelLarge,
                                        color = SeaMobileColors.OnSurface,
                                        fontWeight = FontWeight.SemiBold,
                                    )
                                }
                            }

                            HorizontalDivider(color = SeaMobileColors.HairlineBorder)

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
                                    Text("Promo ODOO20SALE (-20%)", style = MaterialTheme.typography.bodySmall, color = SeaMobileColors.Emerald700)
                                    Text("-${formatVnd(discount)}", style = MaterialTheme.typography.labelMedium, color = SeaMobileColors.Emerald700)
                                }
                            }
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                            ) {
                                Text("Grand Total", style = MaterialTheme.typography.headlineSmall, color = SeaMobileColors.OnSurface)
                                Text(
                                    text = formatVnd(total),
                                    style = MaterialTheme.typography.headlineSmall,
                                    color = SeaMobileColors.Primary,
                                    fontWeight = FontWeight.Bold,
                                )
                            }
                        }
                    }
                }

                // 3. Odoo Execution Options & Notes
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
                            verticalArrangement = Arrangement.spacedBy(12.dp),
                        ) {
                            Text(
                                text = "Odoo Order Settings",
                                style = MaterialTheme.typography.headlineSmall,
                                color = SeaMobileColors.OnSurface,
                            )

                            if (!draftOrderNumber.isNullOrBlank()) {
                                Surface(
                                    color = SeaMobileColors.SurfaceContainerLow,
                                    shape = RoundedCornerShape(8.dp),
                                    border = BorderStroke(1.dp, SeaMobileColors.PrimaryFixed),
                                ) {
                                    Text(
                                        text = if (confirmImmediately) {
                                            "Sẽ chuyển Draft Quotation $draftOrderNumber trên Odoo thành Confirmed (sale)."
                                        } else {
                                            "Sẽ cập nhật Draft Quotation $draftOrderNumber trên Odoo."
                                        },
                                        style = MaterialTheme.typography.labelSmall,
                                        color = SeaMobileColors.Primary,
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                    )
                                }
                            }

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                            ) {
                                ModeSelectCard(
                                    title = "Confirm Order",
                                    subtitle = if (!draftOrderNumber.isNullOrBlank()) {
                                        "Confirm $draftOrderNumber"
                                    } else {
                                        "Create + action_confirm"
                                    },
                                    selected = confirmImmediately,
                                    onClick = { confirmImmediately = true },
                                    modifier = Modifier.weight(1f),
                                )
                                ModeSelectCard(
                                    title = "Draft Quotation",
                                    subtitle = "Keep as draft quote",
                                    selected = !confirmImmediately,
                                    onClick = { confirmImmediately = false },
                                    modifier = Modifier.weight(1f),
                                )
                            }

                            OutlinedTextField(
                                value = clientOrderRef,
                                onValueChange = { clientOrderRef = it },
                                label = { Text("Customer Reference / PO (Optional)") },
                                placeholder = { Text("e.g. PO-2026-001") },
                                singleLine = true,
                                shape = RoundedCornerShape(8.dp),
                                colors = inputColors,
                                modifier = Modifier.fillMaxWidth(),
                            )

                            OutlinedTextField(
                                value = orderNote,
                                onValueChange = { orderNote = it },
                                label = { Text("Delivery / Terms Note (Optional)") },
                                placeholder = { Text("Delivery instructions or payment notes...") },
                                minLines = 2,
                                maxLines = 4,
                                shape = RoundedCornerShape(8.dp),
                                colors = inputColors,
                                modifier = Modifier.fillMaxWidth(),
                            )
                        }
                    }
                }

                if (submitError != null) {
                    item {
                        Surface(
                            color = SeaMobileColors.Rose50,
                            shape = RoundedCornerShape(12.dp),
                            border = BorderStroke(1.dp, SeaMobileColors.RoseBorder),
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            Row(
                                modifier = Modifier.padding(14.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                            ) {
                                Icon(
                                    imageVector = AppIcons.Block,
                                    contentDescription = null,
                                    tint = SeaMobileColors.Rose700,
                                    modifier = Modifier.size(20.dp),
                                )
                                Text(
                                    text = submitError!!,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = SeaMobileColors.Rose700,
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
private fun ModeSelectCard(
    title: String,
    subtitle: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Surface(
        color = if (selected) SeaMobileColors.SurfaceContainerLow else SeaMobileColors.Surface,
        shape = RoundedCornerShape(12.dp),
        border = BorderStroke(
            width = if (selected) 1.5.dp else 1.dp,
            color = if (selected) SeaMobileColors.Primary else SeaMobileColors.HairlineBorder,
        ),
        modifier = modifier
            .clip(RoundedCornerShape(12.dp))
            .clickable(onClick = onClick),
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.labelLarge,
                    color = if (selected) SeaMobileColors.Primary else SeaMobileColors.OnSurface,
                )
                if (selected) {
                    Icon(
                        imageVector = AppIcons.Check,
                        contentDescription = null,
                        tint = SeaMobileColors.Primary,
                        modifier = Modifier.size(16.dp),
                    )
                }
            }
            Text(
                text = subtitle,
                style = MaterialTheme.typography.labelSmall,
                color = SeaMobileColors.OnSurfaceVariant,
            )
        }
    }
}

@Composable
private fun OrderPlacedSuccessView(
    order: OdooSaleOrderDto,
    onViewOrderDetail: () -> Unit,
    onViewOrders: () -> Unit,
    onContinueShopping: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val iconScale = remember { Animatable(0.5f) }
    LaunchedEffect(order.id) {
        iconScale.animateTo(
            targetValue = 1f,
            animationSpec = spring(
                dampingRatio = Spring.DampingRatioMediumBouncy,
                stiffness = Spring.StiffnessMedium,
            ),
        )
    }

    val isConfirmed = order.state == "sale"
    val (badgeBg, badgeText, badgeBorder, statusLabel) = if (isConfirmed) {
        listOf(SeaMobileColors.Emerald50, SeaMobileColors.Emerald700, SeaMobileColors.EmeraldBorder, "Confirmed (sale)")
    } else {
        listOf(SeaMobileColors.Amber50, SeaMobileColors.Amber700, SeaMobileColors.AmberBorder, "Draft (${order.state})")
    }

    LazyColumn(
        modifier = modifier.background(SeaMobileColors.Surface),
        contentPadding = PaddingValues(20.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        item { Spacer(modifier = Modifier.height(12.dp)) }

        item {
            Box(
                modifier = Modifier
                    .size(78.dp)
                    .graphicsLayer {
                        scaleX = iconScale.value
                        scaleY = iconScale.value
                    }
                    .clip(CircleShape)
                    .background(SeaMobileColors.Emerald50)
                    .border(2.dp, SeaMobileColors.EmeraldBorder, CircleShape),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = AppIcons.Check,
                    contentDescription = "Order Placed",
                    tint = SeaMobileColors.Emerald600,
                    modifier = Modifier.size(38.dp),
                )
            }
        }

        item {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                Text(
                    text = if (isConfirmed) "Order Confirmed on Odoo 20!" else "Quotation Saved on Odoo 20!",
                    style = MaterialTheme.typography.headlineMedium,
                    color = SeaMobileColors.OnSurface,
                )
                Text(
                    text = "Synced directly to Odoo sale.order (#${order.id})",
                    style = MaterialTheme.typography.bodySmall,
                    color = SeaMobileColors.OnSurfaceVariant,
                )
            }
        }

        item {
            Surface(
                color = SeaMobileColors.SurfaceContainerLowest,
                shape = RoundedCornerShape(16.dp),
                border = BorderStroke(1.dp, SeaMobileColors.HairlineBorder),
                modifier = Modifier.fillMaxWidth(),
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
                        Text(
                            text = order.name,
                            style = MaterialTheme.typography.headlineMedium,
                            color = SeaMobileColors.Primary,
                            fontWeight = FontWeight.Bold,
                        )
                        Surface(
                            color = badgeBg as Color,
                            shape = RoundedCornerShape(999.dp),
                            border = BorderStroke(1.dp, badgeBorder as Color),
                        ) {
                            Text(
                                text = statusLabel as String,
                                style = MaterialTheme.typography.labelSmall,
                                color = badgeText as Color,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                            )
                        }
                    }

                    HorizontalDivider(color = SeaMobileColors.HairlineBorder)

                    SummaryInfoRow("Customer", order.partnerName)
                    if (!order.clientOrderRef.isNullOrBlank()) {
                        SummaryInfoRow("Reference", order.clientOrderRef)
                    }
                    SummaryInfoRow("Order Lines", "${order.orderLineCount} lines")
                    SummaryInfoRow("Order Date", order.dateOrder.take(19).ifBlank { "Just now" })
                    HorizontalDivider(color = SeaMobileColors.HairlineBorder)
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        Text(
                            text = "Odoo Total",
                            style = MaterialTheme.typography.headlineSmall,
                            color = SeaMobileColors.OnSurface,
                        )
                        Text(
                            text = formatVnd(order.amountTotal.roundToLong()),
                            style = MaterialTheme.typography.headlineSmall,
                            color = SeaMobileColors.Primary,
                            fontWeight = FontWeight.Bold,
                        )
                    }
                }
            }
        }

        item {
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Surface(
                    color = SeaMobileColors.Primary,
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .clickable(onClick = onViewOrderDetail),
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Text(
                            text = "View Order Details",
                            style = MaterialTheme.typography.labelLarge,
                            color = SeaMobileColors.OnPrimary,
                        )
                    }
                }

                Surface(
                    color = SeaMobileColors.SurfaceContainerLow,
                    shape = RoundedCornerShape(10.dp),
                    border = BorderStroke(1.dp, SeaMobileColors.PrimaryFixed),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(46.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .clickable(onClick = onViewOrders),
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Text(
                            text = "All Sales Orders",
                            style = MaterialTheme.typography.labelLarge,
                            color = SeaMobileColors.Primary,
                        )
                    }
                }

                Surface(
                    color = SeaMobileColors.SurfaceContainerLowest,
                    shape = RoundedCornerShape(10.dp),
                    border = BorderStroke(1.dp, SeaMobileColors.OutlineVariant),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(46.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .clickable(onClick = onContinueShopping),
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Text(
                            text = "Continue Shopping",
                            style = MaterialTheme.typography.labelLarge,
                            color = SeaMobileColors.OnSurface,
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun SummaryInfoRow(label: String, value: String) {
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
