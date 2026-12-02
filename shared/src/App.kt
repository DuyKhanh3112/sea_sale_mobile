package com.example.seasalemobile

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.seasalemobile.config.OdooConfig
import com.example.seasalemobile.config.OdooServerConfig
import com.example.seasalemobile.network.OdooClient
import com.example.seasalemobile.network.OdooException
import com.example.seasalemobile.network.OdooPartnerDto
import com.example.seasalemobile.network.OdooSaleOrderDetailDto
import com.example.seasalemobile.network.OdooSaleOrderLineInput
import com.example.seasalemobile.network.OdooSalesApi
import com.example.seasalemobile.network.OdooStockQuantDto
import com.example.seasalemobile.network.rememberOdooSessionStore
import com.example.seasalemobile.network.toCategoryItem
import com.example.seasalemobile.network.toProductItem
import com.example.seasalemobile.network.toSalesOrderItem
import com.example.seasalemobile.ui.components.MainTab
import com.example.seasalemobile.ui.components.SeaBottomNavBar
import com.example.seasalemobile.ui.components.SeaMobileLogoMark
import com.example.seasalemobile.ui.components.SeaTopAppBar
import com.example.seasalemobile.ui.model.CartItem
import com.example.seasalemobile.ui.model.CategoryItem
import com.example.seasalemobile.ui.model.ProductItem
import com.example.seasalemobile.ui.model.ProductVisualType
import com.example.seasalemobile.ui.model.SalesOrderItem
import com.example.seasalemobile.ui.screens.CartQuotationScreen
import com.example.seasalemobile.ui.screens.CheckoutScreen
import com.example.seasalemobile.ui.screens.HomeScreen
import com.example.seasalemobile.ui.screens.LoginScreen
import com.example.seasalemobile.ui.screens.OrderDetailsScreen
import com.example.seasalemobile.ui.screens.OrdersScreen
import com.example.seasalemobile.ui.screens.ProductCatalogScreen
import com.example.seasalemobile.ui.screens.ProductDetailsScreen
import com.example.seasalemobile.ui.screens.ProfileScreen
import com.example.seasalemobile.ui.theme.SeaMobileColors
import com.example.seasalemobile.ui.theme.SeaMobileTheme
import kotlin.math.roundToInt
import kotlin.math.roundToLong
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import org.jetbrains.compose.reload.DevelopmentEntryPoint

private const val ODOO_PAGE_SIZE = 30

@Composable
@Preview
@DevelopmentEntryPoint
fun App() {
    SeaMobileTheme {
        val sessionStore = rememberOdooSessionStore()
        val odooClient = remember { OdooClient(OdooConfig.default) }
        val salesApi = remember(odooClient) { OdooSalesApi(odooClient) }
        DisposableEffect(odooClient) {
            onDispose { odooClient.close() }
        }

        var activeConfig by remember { mutableStateOf(OdooConfig.default) }
        var isCheckingSession by remember { mutableStateOf(true) }
        var isAuthenticated by remember { mutableStateOf(false) }
        var currentTab by remember { mutableStateOf(MainTab.HOME) }
        var selectedProduct by remember { mutableStateOf<ProductItem?>(null) }
        var selectedProductQuants by remember { mutableStateOf<List<OdooStockQuantDto>>(emptyList()) }
        var isLoadingProductDetail by remember { mutableStateOf(false) }
        var showCheckout by remember { mutableStateOf(false) }

        var catalogQuery by remember { mutableStateOf("") }
        var catalogCategory by remember { mutableStateOf("All") }
        var activeRemoteQuery by remember { mutableStateOf("") }
        var activeSource by remember { mutableStateOf<String?>("Haravan") }

        var products by remember { mutableStateOf<List<ProductItem>>(emptyList()) }
        var categories by remember { mutableStateOf<List<CategoryItem>>(emptyList()) }
        var totalProductCount by remember { mutableIntStateOf(0) }
        var hasMoreProducts by remember { mutableStateOf(false) }
        var isLoadingProducts by remember { mutableStateOf(false) }

        var customers by remember { mutableStateOf<List<OdooPartnerDto>>(emptyList()) }
        var currentUserPartner by remember { mutableStateOf<OdooPartnerDto?>(null) }
        var selectedPartner by remember { mutableStateOf<OdooPartnerDto?>(null) }
        var isLoadingCustomers by remember { mutableStateOf(false) }

        var selectedOrderSummary by remember { mutableStateOf<SalesOrderItem?>(null) }
        var selectedOrderDetail by remember { mutableStateOf<OdooSaleOrderDetailDto?>(null) }
        var isLoadingOrderDetail by remember { mutableStateOf(false) }
        var orderDetailError by remember { mutableStateOf<String?>(null) }

        var favoriteIds by remember { mutableStateOf<Set<String>>(emptySet()) }
        var cartItems by remember { mutableStateOf<List<CartItem>>(emptyList()) }
        var draftOrderId by remember { mutableStateOf<Int?>(null) }
        var draftOrderNumber by remember { mutableStateOf<String?>(null) }
        var isSyncingDraftCart by remember { mutableStateOf(false) }
        var hasPendingLocalCartSync by remember { mutableStateOf(false) }
        var orders by remember { mutableStateOf<List<SalesOrderItem>>(emptyList()) }
        var promoApplied by remember { mutableStateOf(false) }
        var justAddedProductId by remember { mutableStateOf<String?>(null) }
        var isSyncing by remember { mutableStateOf(false) }

        val cartSyncMutex = remember { Mutex() }
        val snackbarHostState = remember { SnackbarHostState() }
        val coroutineScope = rememberCoroutineScope()

        fun rebuildCategories(
            loadedProducts: List<ProductItem>,
            remoteTotal: Int,
            remoteCategories: List<CategoryItem> = emptyList(),
        ): List<CategoryItem> {
            val grouped = loadedProducts.groupingBy { it.category }.eachCount()
            val merged = linkedMapOf<String, CategoryItem>()
            merged["All"] = CategoryItem(id = "all", name = "All", itemCount = remoteTotal)
            grouped.forEach { (catName, count) ->
                merged[catName] = CategoryItem(
                    id = catName.lowercase().replace(" ", "_"),
                    name = catName,
                    itemCount = count,
                )
            }
            remoteCategories.forEach { cat ->
                if (cat.itemCount > 0 && cat.name !in merged) {
                    merged[cat.name] = cat
                }
            }
            return merged.values.toList()
        }

        suspend fun loadCustomers(query: String = "") {
            isLoadingCustomers = true
            var resolvedUserPartner = currentUserPartner
            if (resolvedUserPartner == null) {
                salesApi.fetchCurrentUserPartner().onSuccess { partner ->
                    resolvedUserPartner = partner
                    currentUserPartner = partner
                }
            }
            val userPartner = resolvedUserPartner
            val result = salesApi.fetchCustomers(query = query, limit = 30)
            result.onSuccess { list ->
                val merged = if (userPartner != null && list.none { it.id == userPartner.id }) {
                    listOf(userPartner) + list
                } else {
                    list
                }
                customers = merged
                if (selectedPartner == null) {
                    selectedPartner = userPartner ?: merged.firstOrNull()
                }
            }.onFailure {
                if (selectedPartner == null && userPartner != null) {
                    selectedPartner = userPartner
                }
            }
            isLoadingCustomers = false
        }

        suspend fun loadOrderDetail(orderId: Int) {
            if (orderId <= 0) {
                selectedOrderDetail = null
                orderDetailError = "Order does not have a valid Odoo ID."
                isLoadingOrderDetail = false
                return
            }
            isLoadingOrderDetail = true
            orderDetailError = null
            val result = salesApi.fetchSaleOrderDetail(orderId)
            result.onSuccess { detail ->
                selectedOrderDetail = detail
            }.onFailure { err ->
                orderDetailError = err.message ?: "Failed to load order details"
            }
            isLoadingOrderDetail = false
        }

        suspend fun resolvePartnerIdForCart(): Int? {
            currentUserPartner?.id?.let { return it }
            salesApi.fetchCurrentUserPartner().onSuccess { partner ->
                currentUserPartner = partner
                if (selectedPartner == null) {
                    selectedPartner = partner
                }
                if (customers.none { it.id == partner.id }) {
                    customers = listOf(partner) + customers
                }
                return partner.id
            }
            selectedPartner?.id?.let { return it }
            val fallback = salesApi.fetchCustomers(limit = 1).getOrNull()?.firstOrNull()
            if (fallback != null) {
                if (selectedPartner == null) {
                    selectedPartner = fallback
                }
                return fallback.id
            }
            return null
        }

        suspend fun loadLatestDraftQuotationForPartner(
            showError: Boolean = false,
            force: Boolean = false,
        ) {
            cartSyncMutex.withLock {
                if (!force && hasPendingLocalCartSync) {
                    return@withLock
                }
                isSyncingDraftCart = true
                val partnerId = currentUserPartner?.id ?: salesApi.fetchCurrentUserPartner()
                    .onSuccess { partner ->
                        currentUserPartner = partner
                        if (selectedPartner == null) {
                            selectedPartner = partner
                        }
                    }
                    .getOrNull()?.id
                if (partnerId == null) {
                    isSyncingDraftCart = false
                    return@withLock
                }

                salesApi.fetchLatestDraftSaleOrderDetail(partnerId).onSuccess { detail ->
                    if (detail == null) {
                        draftOrderId = null
                        draftOrderNumber = null
                        cartItems = emptyList()
                        promoApplied = false
                    } else {
                        val productLines = detail.lines.filter {
                            it.productId != null && it.quantity > 0.0
                        }
                        val loadedByVariant = products
                            .mapNotNull { p -> p.variantId?.let { it to p } }
                            .toMap()
                        val missingVariantIds = productLines
                            .mapNotNull { it.productId }
                            .filter { it !in loadedByVariant }
                            .distinct()
                        val fetchedByVariant = if (missingVariantIds.isNotEmpty()) {
                            salesApi.fetchProductsByVariantIds(missingVariantIds)
                                .getOrNull()
                                ?.mapValues { (_, dto) -> dto.toProductItem() }
                                .orEmpty()
                        } else {
                            emptyMap()
                        }

                        val mergedCart = linkedMapOf<Pair<String, String>, CartItem>()
                        productLines.forEach { line ->
                            val vid = line.productId!!
                            val baseProduct = loadedByVariant[vid]
                                ?: fetchedByVariant[vid]
                                ?: ProductItem(
                                    id = "variant_$vid",
                                    variantId = vid,
                                    name = line.productName,
                                    subtitle = line.description,
                                    sku = "VAR-$vid",
                                    barcode = "",
                                    category = "Odoo Catalog",
                                    priceVnd = line.priceUnit.roundToLong().coerceAtLeast(0L),
                                    priceNote = "Odoo Draft Line",
                                    stockQty = 0,
                                    visualType = ProductVisualType.KEYBOARD,
                                    uomName = line.uomName,
                                    isFromOdoo = true,
                                )
                            val resolvedProduct = if (line.priceUnit > 0.0) {
                                baseProduct.copy(
                                    variantId = vid,
                                    priceVnd = line.priceUnit.roundToLong().coerceAtLeast(0L),
                                )
                            } else {
                                baseProduct.copy(variantId = vid)
                            }
                            val variantLabel = if (
                                line.description.startsWith("${resolvedProduct.name} (") &&
                                line.description.endsWith(")")
                            ) {
                                line.description
                                    .removePrefix("${resolvedProduct.name} (")
                                    .removeSuffix(")")
                                    .trim()
                            } else {
                                ""
                            }
                            val qty = line.quantity.roundToInt().coerceAtLeast(1)
                            val key = resolvedProduct.id to variantLabel
                            val existing = mergedCart[key]
                            mergedCart[key] = if (existing == null) {
                                CartItem(
                                    product = resolvedProduct,
                                    quantity = qty,
                                    selectedVariant = variantLabel,
                                )
                            } else {
                                existing.copy(quantity = existing.quantity + qty)
                            }
                        }

                        draftOrderId = detail.id
                        draftOrderNumber = detail.name
                        cartItems = mergedCart.values.toList()
                        promoApplied = productLines.isNotEmpty() && productLines.all { it.discount >= 20.0 }
                    }
                }.onFailure { err ->
                    if (showError) {
                        snackbarHostState.showSnackbar(
                            err.message ?: "Không thể tải Draft Quotation từ Odoo",
                        )
                    }
                }
                isSyncingDraftCart = false
            }
        }

        suspend fun syncFromOdoo(
            showToast: Boolean,
            query: String = activeRemoteQuery,
            source: String? = activeSource,
            syncDraftCart: Boolean = false,
        ) {
            isSyncing = true
            isLoadingProducts = true
            activeRemoteQuery = query
            activeSource = source

            var resolvedUserPartner = currentUserPartner
            if (resolvedUserPartner == null) {
                salesApi.fetchCurrentUserPartner().onSuccess { partner ->
                    resolvedUserPartner = partner
                    currentUserPartner = partner
                }
            }

            val prodResult = salesApi.fetchProducts(
                query = query,
                source = source,
                offset = 0,
                limit = ODOO_PAGE_SIZE,
            )
            val countResult = salesApi.fetchProductCount(query = query, source = source)
            val catResult = salesApi.fetchCategories()
            val orderResult = salesApi.fetchSaleOrders(limit = 20)
            val partnerResult = salesApi.fetchCustomers(limit = 30)

            val remoteCats = catResult.getOrNull()?.map { it.toCategoryItem() }.orEmpty()
            prodResult.onSuccess { remoteProducts ->
                val mapped = remoteProducts.map { it.toProductItem() }
                products = mapped
                val count = countResult.getOrNull() ?: mapped.size
                totalProductCount = count
                hasMoreProducts = mapped.size < count && remoteProducts.size >= ODOO_PAGE_SIZE
                categories = rebuildCategories(mapped, count, remoteCats)
            }
            orderResult.onSuccess { remoteOrders ->
                orders = remoteOrders.map { it.toSalesOrderItem() }
            }
            val userPartner = resolvedUserPartner
            partnerResult.onSuccess { remotePartners ->
                val merged = if (userPartner != null && remotePartners.none { it.id == userPartner.id }) {
                    listOf(userPartner) + remotePartners
                } else {
                    remotePartners
                }
                customers = merged
                if (selectedPartner == null) {
                    selectedPartner = userPartner ?: merged.firstOrNull()
                }
            }.onFailure {
                if (selectedPartner == null && userPartner != null) {
                    selectedPartner = userPartner
                }
            }

            if (syncDraftCart) {
                loadLatestDraftQuotationForPartner(showError = showToast)
            }

            isLoadingProducts = false
            isSyncing = false

            if (showToast) {
                val loaded = prodResult.getOrNull()?.size
                val sourceLabel = source ?: "All"
                val message = if (loaded != null) {
                    "Synced $loaded / $totalProductCount products (Source: $sourceLabel)"
                } else {
                    prodResult.exceptionOrNull()?.message ?: "Sync failed"
                }
                snackbarHostState.showSnackbar(message)
            }
        }

        suspend fun loadMoreFromOdoo() {
            if (isLoadingProducts || !hasMoreProducts) return
            isLoadingProducts = true
            val offset = products.size
            val nextResult = salesApi.fetchProducts(
                query = activeRemoteQuery,
                source = activeSource,
                offset = offset,
                limit = ODOO_PAGE_SIZE,
            )
            nextResult.onSuccess { remotePage ->
                val existingIds = products.mapTo(HashSet()) { it.id }
                val appended = remotePage
                    .map { it.toProductItem() }
                    .filter { it.id !in existingIds }
                val updated = products + appended
                products = updated
                hasMoreProducts = updated.size < totalProductCount && remotePage.size >= ODOO_PAGE_SIZE
                categories = rebuildCategories(updated, totalProductCount)
            }.onFailure { err ->
                snackbarHostState.showSnackbar(err.message ?: "Failed to load more products")
            }
            isLoadingProducts = false
        }

        LaunchedEffect(selectedProduct?.id) {
            val current = selectedProduct ?: return@LaunchedEffect
            val templateId = current.id.toIntOrNull() ?: return@LaunchedEffect
            selectedProductQuants = emptyList()
            isLoadingProductDetail = true
            val detailResult = salesApi.fetchProductDetail(templateId)
            detailResult.onSuccess { dto ->
                val refreshed = dto.toProductItem()
                selectedProduct = refreshed
                products = products.map { if (it.id == refreshed.id) refreshed else it }
            }
            val quantsResult = salesApi.fetchProductStockQuants(templateId)
            quantsResult.onSuccess { quants ->
                selectedProductQuants = quants
            }
            isLoadingProductDetail = false
        }

        LaunchedEffect(showCheckout) {
            if (showCheckout && (currentUserPartner == null || customers.isEmpty()) && !isLoadingCustomers) {
                loadCustomers()
            }
        }

        LaunchedEffect(selectedOrderSummary?.id) {
            val summary = selectedOrderSummary ?: return@LaunchedEffect
            selectedOrderDetail = null
            orderDetailError = null
            loadOrderDetail(summary.id)
        }

        LaunchedEffect(isAuthenticated, currentTab, showCheckout) {
            if (isAuthenticated && !showCheckout && currentTab == MainTab.CART) {
                loadLatestDraftQuotationForPartner(showError = false)
            }
        }

        suspend fun resolveOrderLines(
            items: List<CartItem>,
            discountPct: Double,
        ): Result<List<OdooSaleOrderLineInput>> {
            val resolvedLines = mutableListOf<OdooSaleOrderLineInput>()
            for (item in items) {
                val variantId = item.product.variantId
                    ?: item.product.id.toIntOrNull()?.let { tmplId ->
                        val res = salesApi.resolveProductVariantId(tmplId)
                        res.getOrElse { err ->
                            return Result.failure(err)
                        }
                    }
                if (variantId == null) {
                    return Result.failure(
                        IllegalStateException("Không xác định được variant_id cho sản phẩm ${item.product.name}"),
                    )
                }
                val lineName = buildString {
                    append(item.product.name)
                    if (item.selectedVariant.isNotBlank()) {
                        append(" (${item.selectedVariant})")
                    }
                }
                resolvedLines.add(
                    OdooSaleOrderLineInput(
                        productId = variantId,
                        quantity = item.quantity.toDouble(),
                        priceUnit = item.product.priceVnd.toDouble(),
                        name = lineName,
                        discount = discountPct,
                    ),
                )
            }
            return Result.success(resolvedLines)
        }

        suspend fun syncDraftQuotationToOdoo() {
            cartSyncMutex.withLock {
                val itemsSnapshot = cartItems
                val discountPct = if (promoApplied) 20.0 else 0.0
                val existingId = draftOrderId
                if (itemsSnapshot.isEmpty() && existingId == null) {
                    hasPendingLocalCartSync = false
                    return@withLock
                }
                isSyncingDraftCart = true
                val partnerId = resolvePartnerIdForCart()
                if (partnerId == null) {
                    isSyncingDraftCart = false
                    hasPendingLocalCartSync = false
                    snackbarHostState.showSnackbar("Không xác định được partner để tạo Draft Quotation")
                    return@withLock
                }
                val linesResult = resolveOrderLines(itemsSnapshot, discountPct)
                if (linesResult.isFailure) {
                    isSyncingDraftCart = false
                    hasPendingLocalCartSync = false
                    snackbarHostState.showSnackbar(
                        linesResult.exceptionOrNull()?.message ?: "Lỗi chuẩn bị dòng sản phẩm giỏ hàng",
                    )
                    return@withLock
                }
                val syncResult = salesApi.syncDraftSaleOrder(
                    existingOrderId = existingId,
                    partnerId = partnerId,
                    lines = linesResult.getOrThrow(),
                )
                syncResult.onSuccess { dto ->
                    draftOrderId = dto?.id
                    draftOrderNumber = dto?.name
                    salesApi.fetchSaleOrders(limit = 20).onSuccess { list ->
                        orders = list.map { it.toSalesOrderItem() }
                    }
                }.onFailure { err ->
                    snackbarHostState.showSnackbar(
                        err.message ?: "Không thể đồng bộ Draft Quotation lên Odoo",
                    )
                }
                isSyncingDraftCart = false
                hasPendingLocalCartSync = false
            }
        }

        DisposableEffect(odooClient, sessionStore) {
            odooClient.onSessionExpired = {
                sessionStore.clearSession()
                activeConfig = OdooConfig.default
                isAuthenticated = false
                selectedProduct = null
                selectedOrderSummary = null
                selectedOrderDetail = null
                orderDetailError = null
                isLoadingOrderDetail = false
                currentUserPartner = null
                selectedPartner = null
                cartItems = emptyList()
                promoApplied = false
                draftOrderId = null
                draftOrderNumber = null
                isSyncingDraftCart = false
                hasPendingLocalCartSync = false
                showCheckout = false
                currentTab = MainTab.HOME
                coroutineScope.launch {
                    snackbarHostState.showSnackbar("Phiên đăng nhập đã hết hạn. Vui lòng đăng nhập lại.")
                }
            }
            onDispose {
                odooClient.onSessionExpired = null
            }
        }

        LaunchedEffect(Unit) {
            val saved = sessionStore.loadSession()
            if (saved != null && saved.uid > 0 && saved.sessionId.isNotBlank()) {
                val restoreResult = odooClient.restoreSession(saved)
                restoreResult.onSuccess { restored ->
                    activeConfig = saved.toServerConfig().copy(username = restored.username)
                    odooClient.exportSavedSession()?.let { sessionStore.saveSession(it) }
                    isAuthenticated = true
                    isCheckingSession = false
                    syncFromOdoo(showToast = false, query = "", syncDraftCart = true)
                }.onFailure { err ->
                    if ((err as? OdooException)?.isSessionExpired == true) {
                        sessionStore.clearSession()
                    }
                    activeConfig = OdooConfig.default
                    isAuthenticated = false
                    isCheckingSession = false
                }
            } else {
                if (saved != null) {
                    sessionStore.clearSession()
                }
                isCheckingSession = false
            }
        }

        LaunchedEffect(justAddedProductId) {
            if (justAddedProductId != null) {
                delay(900)
                justAddedProductId = null
            }
        }

        fun toggleFavorite(productId: String) {
            favoriteIds = if (productId in favoriteIds) favoriteIds - productId else favoriteIds + productId
        }

        fun addToCart(product: ProductItem, qty: Int = 1, variant: String = "") {
            val maxAllowed = if (product.stockQty > 0) product.stockQty else 999
            val existingIndex = cartItems.indexOfFirst {
                (it.product.id == product.id) && (it.selectedVariant == variant)
            }
            cartItems = if (existingIndex >= 0) {
                cartItems.mapIndexed { idx, item ->
                    if (idx == existingIndex) item.copy(quantity = (item.quantity + qty).coerceAtMost(maxAllowed))
                    else item
                }
            } else {
                cartItems + CartItem(product = product, quantity = qty.coerceAtMost(maxAllowed), selectedVariant = variant)
            }
            justAddedProductId = product.id
            hasPendingLocalCartSync = true
            coroutineScope.launch {
                syncDraftQuotationToOdoo()
            }
        }

        when {
            isCheckingSession -> {
                SessionRestoringScreen()
            }

            !isAuthenticated -> {
                LoginScreen(
                    initialConfig = activeConfig,
                    onAuthenticate = { candidate ->
                        odooClient.authenticate(candidate).also { res ->
                            if (res.isSuccess) {
                                odooClient.exportSavedSession()?.let { sessionStore.saveSession(it) }
                            }
                        }.map {}
                    },
                    onRegister = { fullName, login, password, phone ->
                        val regResult = salesApi.registerUser(
                            fullName = fullName,
                            login = login,
                            password = password,
                            phone = phone,
                            serviceConfig = OdooConfig.default,
                        )
                        regResult.fold(
                            onSuccess = { newUserConfig ->
                                odooClient.authenticate(newUserConfig).also { res ->
                                    if (res.isSuccess) {
                                        odooClient.exportSavedSession()?.let { sessionStore.saveSession(it) }
                                    }
                                }.map { newUserConfig }
                            },
                            onFailure = { Result.failure(it) },
                        )
                    },
                    onSignInSuccess = { submittedConfig: OdooServerConfig ->
                        activeConfig = submittedConfig
                        products = emptyList()
                        categories = emptyList()
                        totalProductCount = 0
                        activeRemoteQuery = ""
                        customers = emptyList()
                        currentUserPartner = null
                        selectedPartner = null
                        selectedOrderSummary = null
                        selectedOrderDetail = null
                        orderDetailError = null
                        isLoadingOrderDetail = false
                        showCheckout = false
                        cartItems = emptyList()
                        promoApplied = false
                        draftOrderId = null
                        draftOrderNumber = null
                        isSyncingDraftCart = false
                        hasPendingLocalCartSync = false
                        orders = emptyList()
                        isAuthenticated = true
                        coroutineScope.launch {
                            syncFromOdoo(showToast = true, query = "", syncDraftCart = true)
                        }
                    },
                )
            }

            showCheckout -> {
                CheckoutScreen(
                    cartItems = cartItems,
                    promoApplied = promoApplied,
                    config = activeConfig,
                    customers = customers,
                    selectedPartner = selectedPartner,
                    currentUserPartner = currentUserPartner,
                    draftOrderNumber = draftOrderNumber,
                    isLoadingCustomers = isLoadingCustomers,
                    onSelectPartner = { selectedPartner = it },
                    onSearchCustomers = { query ->
                        coroutineScope.launch { loadCustomers(query) }
                    },
                    onCreateCustomer = { name, phone, street ->
                        val created = salesApi.createCustomer(
                            name = name,
                            phone = phone,
                            street = street,
                        )
                        created.onSuccess { partner ->
                            customers = listOf(partner) + customers.filterNot { it.id == partner.id }
                            selectedPartner = partner
                        }
                        created
                    },
                    onPlaceOrder = { partnerId, confirmImmediately, note, clientOrderRef ->
                        cartSyncMutex.withLock {
                            val discountPct = if (promoApplied) 20.0 else 0.0
                            val linesResult = resolveOrderLines(cartItems, discountPct)
                            if (linesResult.isFailure) {
                                Result.failure(linesResult.exceptionOrNull()!!)
                            } else {
                                val orderResult = salesApi.placeOrder(
                                    partnerId = partnerId,
                                    lines = linesResult.getOrThrow(),
                                    confirmImmediately = confirmImmediately,
                                    note = note,
                                    clientOrderRef = clientOrderRef,
                                    existingDraftOrderId = draftOrderId,
                                )
                                orderResult.onSuccess { createdDto ->
                                    hasPendingLocalCartSync = false
                                    if (createdDto.state == "draft") {
                                        draftOrderId = createdDto.id
                                        draftOrderNumber = createdDto.name
                                    } else {
                                        cartItems = emptyList()
                                        promoApplied = false
                                        draftOrderId = null
                                        draftOrderNumber = null
                                    }
                                    val refreshedOrders = salesApi.fetchSaleOrders(limit = 20)
                                    refreshedOrders.onSuccess { list ->
                                        orders = list.map { it.toSalesOrderItem() }
                                    }.onFailure {
                                        if (createdDto.state != "draft") {
                                            orders = listOf(createdDto.toSalesOrderItem()) + orders
                                        }
                                    }
                                }
                                orderResult
                            }
                        }
                    },
                    onBack = { showCheckout = false },
                    onViewOrderDetail = { createdDto ->
                        showCheckout = false
                        currentTab = MainTab.ORDERS
                        selectedOrderDetail = null
                        orderDetailError = null
                        selectedOrderSummary = createdDto.toSalesOrderItem()
                    },
                    onViewOrders = {
                        showCheckout = false
                        currentTab = MainTab.ORDERS
                    },
                    onContinueShopping = {
                        showCheckout = false
                        currentTab = MainTab.PRODUCTS
                    },
                )
            }

            selectedOrderSummary != null -> {
                val summary = selectedOrderSummary!!
                OrderDetailsScreen(
                    orderSummary = summary,
                    orderDetail = selectedOrderDetail,
                    isLoading = isLoadingOrderDetail,
                    errorMessage = orderDetailError,
                    onBack = {
                        selectedOrderSummary = null
                        selectedOrderDetail = null
                        orderDetailError = null
                    },
                    onRefresh = {
                        coroutineScope.launch {
                            loadOrderDetail(summary.id)
                        }
                    },
                    onConfirmOrder = { orderId ->
                        val res = salesApi.confirmSaleOrder(orderId)
                        res.onSuccess {
                            loadOrderDetail(orderId)
                            salesApi.fetchSaleOrders(limit = 20).onSuccess { list ->
                                orders = list.map { it.toSalesOrderItem() }
                            }
                            snackbarHostState.showSnackbar("Order confirmed on Odoo 20")
                        }
                        res
                    },
                )
            }

            selectedProduct != null -> {
                val product = selectedProduct!!
                ProductDetailsScreen(
                    product = product,
                    stockQuants = selectedProductQuants,
                    isLoadingDetail = isLoadingProductDetail,
                    isFavorite = product.id in favoriteIds,
                    cartCount = cartItems.sumOf { it.quantity },
                    onBack = { selectedProduct = null },
                    onOpenCart = {
                        selectedProduct = null
                        currentTab = MainTab.CART
                    },
                    onToggleFavorite = { toggleFavorite(product.id) },
                    onAddToCart = { qty, variant ->
                        addToCart(product, qty, variant)
                        coroutineScope.launch {
                            snackbarHostState.showSnackbar("Added $qty x ${product.name} to quote")
                        }
                    },
                    onBuyNowQuote = { qty, variant ->
                        addToCart(product, qty, variant)
                        selectedProduct = null
                        currentTab = MainTab.CART
                        showCheckout = true
                    },
                )
            }

            else -> {
                val totalCartCount = cartItems.sumOf { it.quantity }
                val cartTotalVnd = cartItems.sumOf { it.product.priceVnd * it.quantity }
                val topTitle = when (currentTab) {
                    MainTab.HOME -> "Home"
                    MainTab.PRODUCTS -> "Product Catalog"
                    MainTab.CART -> "Draft Quotation"
                    MainTab.ORDERS -> "Sales Orders"
                    MainTab.PROFILE -> "Sales Profile"
                }

                Scaffold(
                    containerColor = SeaMobileColors.Surface,
                    snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
                    topBar = {
                        SeaTopAppBar(
                            title = topTitle,
                            subtitle = "Odoo 20 (${activeConfig.database}) • v20.0c",
                            isSyncing = isSyncing,
                            onSyncClick = {
                                if (!isSyncing) {
                                    coroutineScope.launch { syncFromOdoo(showToast = true, syncDraftCart = true) }
                                }
                            },
                            onProfileClick = { currentTab = MainTab.PROFILE },
                        )
                    },
                    bottomBar = {
                        SeaBottomNavBar(
                            currentTab = currentTab,
                            cartCount = totalCartCount,
                            onSelectTab = { currentTab = it },
                        )
                    },
                ) { innerPadding ->
                    Box(modifier = Modifier.fillMaxSize().padding(innerPadding)) {
                        when (currentTab) {
                            MainTab.HOME -> HomeScreen(
                                username = activeConfig.username,
                                activeSource = activeSource,
                                categories = categories,
                                featuredProducts = products.take(10),
                                totalProductCount = totalProductCount,
                                isSyncing = isSyncing,
                                favoriteIds = favoriteIds,
                                justAddedProductId = justAddedProductId,
                                cartItemCount = totalCartCount,
                                cartTotalVnd = cartTotalVnd,
                                onSearchSubmit = { query ->
                                    catalogQuery = query
                                    catalogCategory = "All"
                                    currentTab = MainTab.PRODUCTS
                                },
                                onCategoryClick = { categoryName ->
                                    catalogCategory = categoryName
                                    catalogQuery = ""
                                    currentTab = MainTab.PRODUCTS
                                },
                                onViewAllCategories = {
                                    catalogCategory = "All"
                                    catalogQuery = ""
                                    currentTab = MainTab.PRODUCTS
                                },
                                onApplyPromoClick = {
                                    promoApplied = true
                                    if (cartItems.isNotEmpty()) {
                                        hasPendingLocalCartSync = true
                                        coroutineScope.launch { syncDraftQuotationToOdoo() }
                                    }
                                    currentTab = MainTab.CART
                                },
                                onProductClick = { selectedProduct = it },
                                onToggleFavorite = ::toggleFavorite,
                                onAddToCart = { addToCart(it) },
                                onReviewQuoteClick = { currentTab = MainTab.CART },
                            )

                            MainTab.PRODUCTS -> ProductCatalogScreen(
                                allProducts = products,
                                categories = categories,
                                totalProductCount = totalProductCount,
                                activeRemoteQuery = activeRemoteQuery,
                                activeSource = activeSource,
                                hasMoreProducts = hasMoreProducts,
                                isLoadingProducts = isLoadingProducts,
                                initialQuery = catalogQuery,
                                initialCategory = catalogCategory,
                                favoriteIds = favoriteIds,
                                justAddedProductId = justAddedProductId,
                                onSelectSource = { selectedSource ->
                                    coroutineScope.launch {
                                        syncFromOdoo(showToast = false, query = activeRemoteQuery, source = selectedSource)
                                    }
                                },
                                onSearchOdoo = { query ->
                                    coroutineScope.launch {
                                        syncFromOdoo(showToast = false, query = query, source = activeSource)
                                    }
                                },
                                onLoadMore = {
                                    coroutineScope.launch { loadMoreFromOdoo() }
                                },
                                onProductClick = { selectedProduct = it },
                                onToggleFavorite = ::toggleFavorite,
                                onAddToCart = { addToCart(it) },
                            )

                            MainTab.CART -> CartQuotationScreen(
                                cartItems = cartItems,
                                promoApplied = promoApplied,
                                draftOrderNumber = draftOrderNumber,
                                isSyncingDraft = isSyncingDraftCart,
                                onUpdateQuantity = { productId, variant, delta ->
                                    cartItems = cartItems.mapNotNull { item ->
                                        if ((item.product.id == productId) && (item.selectedVariant == variant)) {
                                            val maxAllowed = if (item.product.stockQty > 0) item.product.stockQty else 999
                                            val next = item.quantity + delta
                                            if (next <= 0) null else item.copy(quantity = next.coerceAtMost(maxAllowed))
                                        } else {
                                            item
                                        }
                                    }
                                    hasPendingLocalCartSync = true
                                    coroutineScope.launch {
                                        syncDraftQuotationToOdoo()
                                    }
                                },
                                onProceedToCheckout = {
                                    if (cartItems.isNotEmpty()) {
                                        showCheckout = true
                                    }
                                },
                                onBrowseProducts = { currentTab = MainTab.PRODUCTS },
                                onRefreshDraft = {
                                    coroutineScope.launch {
                                        loadLatestDraftQuotationForPartner(showError = true, force = true)
                                    }
                                },
                            )

                            MainTab.ORDERS -> OrdersScreen(
                                orders = orders,
                                onOrderClick = { selectedOrderSummary = it },
                            )

                            MainTab.PROFILE -> ProfileScreen(
                                config = activeConfig,
                                sessionUid = odooClient.session?.uid,
                                onSignOut = {
                                    sessionStore.clearSession()
                                    coroutineScope.launch { odooClient.logout() }
                                    activeConfig = OdooConfig.default
                                    isAuthenticated = false
                                    selectedProduct = null
                                    selectedOrderSummary = null
                                    selectedOrderDetail = null
                                    orderDetailError = null
                                    isLoadingOrderDetail = false
                                    currentUserPartner = null
                                    selectedPartner = null
                                    cartItems = emptyList()
                                    promoApplied = false
                                    draftOrderId = null
                                    draftOrderNumber = null
                                    isSyncingDraftCart = false
                                    hasPendingLocalCartSync = false
                                    orders = emptyList()
                                    showCheckout = false
                                    currentTab = MainTab.HOME
                                },
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun SessionRestoringScreen() {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(SeaMobileColors.Surface)
            .systemBarsPadding(),
        contentAlignment = Alignment.Center,
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            Surface(
                modifier = Modifier.size(68.dp),
                shape = RoundedCornerShape(16.dp),
                color = SeaMobileColors.SurfaceContainerLowest,
                shadowElevation = 6.dp,
            ) {
                Box(
                    modifier = Modifier.fillMaxSize().padding(12.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    SeaMobileLogoMark(modifier = Modifier.fillMaxSize())
                }
            }
            Text(
                text = "Sea Sale Mobile",
                style = MaterialTheme.typography.headlineMedium,
                color = SeaMobileColors.OnSurface,
            )
            CircularProgressIndicator(
                color = SeaMobileColors.Primary,
                strokeWidth = 2.5.dp,
                modifier = Modifier.size(24.dp),
            )
            Text(
                text = "Đang kiểm tra phiên đăng nhập...",
                style = MaterialTheme.typography.bodySmall,
                color = SeaMobileColors.OnSurfaceVariant,
            )
        }
    }
}
