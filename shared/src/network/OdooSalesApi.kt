package com.example.seasalemobile.network

import com.example.seasalemobile.config.OdooConfig
import com.example.seasalemobile.config.OdooServerConfig
import com.example.seasalemobile.ui.model.CategoryItem
import com.example.seasalemobile.ui.model.ProductFeature
import com.example.seasalemobile.ui.model.ProductItem
import com.example.seasalemobile.ui.model.ProductSpec
import com.example.seasalemobile.ui.model.ProductVisualType
import com.example.seasalemobile.ui.model.SalesOrderItem
import com.example.seasalemobile.ui.model.formatVnd
import kotlinx.serialization.json.JsonArray
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.buildJsonArray
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.intOrNull
import kotlinx.serialization.json.jsonPrimitive
import kotlinx.serialization.json.put
import kotlin.math.roundToLong

data class OdooCategoryDto(
    val id: Int,
    val name: String,
    val completeName: String,
    val productCount: Int,
)

data class OdooProductDto(
    val id: Int,
    val productVariantId: Int?,
    val name: String,
    val defaultCode: String?,
    val barcode: String?,
    val listPrice: Double,
    val standardPrice: Double,
    val qtyAvailable: Double,
    val virtualAvailable: Double,
    val productType: String,
    val isStorable: Boolean,
    val categoryId: Int?,
    val categoryName: String,
    val descriptionSale: String?,
    val uomName: String?,
    val source: String? = null,
    val sourceId: String? = null,
    val sourceState: String? = null,
    val imageBase64: String? = null,
)

data class OdooStockQuantDto(
    val id: Int,
    val locationName: String,
    val quantity: Double,
    val reservedQuantity: Double,
) {
    val availableQuantity: Double
        get() = (quantity - reservedQuantity).coerceAtLeast(0.0)
}

data class OdooPartnerDto(
    val id: Int,
    val name: String,
    val phone: String?,
    val email: String?,
    val city: String?,
    val street: String? = null,
    val customerRank: Int = 0,
)

data class OdooSaleOrderDto(
    val id: Int,
    val name: String,
    val partnerId: Int? = null,
    val partnerName: String,
    val amountTotal: Double,
    val state: String,
    val dateOrder: String,
    val orderLineCount: Int,
    val clientOrderRef: String? = null,
)

data class OdooSaleOrderLineInput(
    val productId: Int,
    val quantity: Double,
    val priceUnit: Double? = null,
    val name: String? = null,
    val discount: Double = 0.0,
)

data class OdooSaleOrderLineDto(
    val id: Int,
    val productId: Int?,
    val productName: String,
    val description: String,
    val quantity: Double,
    val qtyDelivered: Double,
    val uomName: String,
    val priceUnit: Double,
    val discount: Double,
    val priceSubtotal: Double,
    val priceTotal: Double,
)

data class OdooSaleOrderDetailDto(
    val id: Int,
    val name: String,
    val partnerId: Int?,
    val partnerName: String,
    val partnerPhone: String?,
    val partnerAddress: String?,
    val shippingAddress: String?,
    val salespersonName: String?,
    val dateOrder: String,
    val validityDate: String?,
    val state: String,
    val clientOrderRef: String?,
    val note: String?,
    val amountUntaxed: Double,
    val amountTax: Double,
    val amountTotal: Double,
    val lines: List<OdooSaleOrderLineDto>,
)

class OdooSalesApi(
    val client: OdooClient,
) {
    suspend fun fetchCategories(limit: Int = 50): Result<List<OdooCategoryDto>> {
        return client.searchRead(
            model = "product.category",
            fields = listOf("id", "name", "complete_name", "product_count"),
            limit = limit,
            order = "name asc",
        ).map { rows ->
            rows.map { row ->
                OdooCategoryDto(
                    id = row.odooInt("id"),
                    name = row.odooString("name") ?: "General",
                    completeName = row.odooString("complete_name") ?: "General",
                    productCount = row.odooInt("product_count", default = 0),
                )
            }
        }
    }

    suspend fun fetchProductCount(
        query: String = "",
        categoryId: Int? = null,
        inStockOnly: Boolean = false,
        source: String? = null,
    ): Result<Int> {
        return client.searchCount(
            model = "product.template",
            domain = buildProductDomain(
                query = query,
                categoryId = categoryId,
                inStockOnly = inStockOnly,
                source = source,
            ),
        )
    }

    private val productSummaryFields = listOf(
        "id",
        "name",
        "default_code",
        "barcode",
        "list_price",
        "standard_price",
        "qty_available",
        "virtual_available",
        "type",
        "is_storable",
        "categ_id",
        "description_sale",
        "uom_id",
        "product_variant_id",
        "source",
        "source_id",
        "source_state",
        "image_128",
    )

    suspend fun fetchProducts(
        query: String = "",
        categoryId: Int? = null,
        inStockOnly: Boolean = false,
        source: String? = null,
        offset: Int = 0,
        limit: Int = 30,
    ): Result<List<OdooProductDto>> {
        val domain = buildProductDomain(
            query = query,
            categoryId = categoryId,
            inStockOnly = inStockOnly,
            source = source,
        )

        return client.searchRead(
            model = "product.template",
            domain = domain,
            fields = productSummaryFields,
            offset = offset,
            limit = limit,
            order = "id desc",
        ).map { rows ->
            rows.map(::parseProductDto)
        }
    }

    suspend fun fetchProductsByVariantIds(variantIds: List<Int>): Result<Map<Int, OdooProductDto>> {
        val distinctIds = variantIds.distinct().filter { it > 0 }
        if (distinctIds.isEmpty()) return Result.success(emptyMap())

        val variantRows = client.read(
            model = "product.product",
            ids = distinctIds,
            fields = listOf("id", "product_tmpl_id"),
        ).getOrElse { return Result.failure(it) }

        val variantToTemplate = linkedMapOf<Int, Int>()
        variantRows.forEach { row ->
            val vid = row.odooInt("id")
            val tmplId = row.odooMany2One("product_tmpl_id")?.id
            if (vid > 0 && tmplId != null && tmplId > 0) {
                variantToTemplate[vid] = tmplId
            }
        }
        val templateIds = variantToTemplate.values.distinct()
        if (templateIds.isEmpty()) return Result.success(emptyMap())

        val templateRows = client.read(
            model = "product.template",
            ids = templateIds,
            fields = productSummaryFields,
        ).getOrElse { return Result.failure(it) }

        val templatesById = templateRows
            .map(::parseProductDto)
            .associateBy { it.id }

        val result = linkedMapOf<Int, OdooProductDto>()
        variantToTemplate.forEach { (vid, tmplId) ->
            val templateDto = templatesById[tmplId]
            if (templateDto != null) {
                result[vid] = templateDto.copy(productVariantId = vid)
            }
        }
        return Result.success(result)
    }

    suspend fun fetchHaravanProducts(
        query: String = "",
        categoryId: Int? = null,
        inStockOnly: Boolean = false,
        offset: Int = 0,
        limit: Int = 30,
    ): Result<List<OdooProductDto>> = fetchProducts(
        query = query,
        categoryId = categoryId,
        inStockOnly = inStockOnly,
        source = "Haravan",
        offset = offset,
        limit = limit,
    )

    suspend fun fetchProductDetail(templateId: Int): Result<OdooProductDto> {
        val fields = listOf(
            "id",
            "name",
            "default_code",
            "barcode",
            "list_price",
            "standard_price",
            "qty_available",
            "virtual_available",
            "type",
            "is_storable",
            "categ_id",
            "description_sale",
            "uom_id",
            "product_variant_id",
            "source",
            "source_id",
            "source_state",
            "image_512",
        )
        return client.read(
            model = "product.template",
            ids = listOf(templateId),
            fields = fields,
        ).mapCatching { rows ->
            val first = rows.firstOrNull()
                ?: throw OdooException("Không tìm thấy sản phẩm #$templateId trên Odoo.")
            parseProductDto(first)
        }
    }

    suspend fun resolveProductVariantId(templateId: Int): Result<Int> {
        return client.read(
            model = "product.template",
            ids = listOf(templateId),
            fields = listOf("id", "product_variant_id"),
        ).mapCatching { rows ->
            val variantId = rows.firstOrNull()?.odooMany2One("product_variant_id")?.id
            variantId ?: throw OdooException("Sản phẩm #$templateId chưa có variant (product.product) trên Odoo.")
        }
    }

    suspend fun fetchProductStockQuants(templateId: Int): Result<List<OdooStockQuantDto>> {
        val domain = odooDomain(
            odooCriterion("product_tmpl_id", "=", templateId),
            odooCriterion("location_id.usage", "=", "internal"),
        )
        return client.searchRead(
            model = "stock.quant",
            domain = domain,
            fields = listOf("id", "location_id", "quantity", "reserved_quantity"),
            limit = 20,
        ).map { rows ->
            rows.map { row ->
                OdooStockQuantDto(
                    id = row.odooInt("id"),
                    locationName = row.odooMany2One("location_id")?.displayName ?: "WH/Stock",
                    quantity = row.odooDouble("quantity"),
                    reservedQuantity = row.odooDouble("reserved_quantity"),
                )
            }
        }
    }

    suspend fun fetchCurrentUserPartner(): Result<OdooPartnerDto> {
        val authRes = client.ensureAuthenticated()
        if (authRes.isFailure) {
            return Result.failure(authRes.exceptionOrNull()!!)
        }
        val activeSession = authRes.getOrThrow()
        var partnerId = activeSession.partnerId
        if (partnerId == null && activeSession.uid > 0) {
            val userRows = client.read(
                model = "res.users",
                ids = listOf(activeSession.uid),
                fields = listOf("id", "partner_id"),
            ).getOrElse { return Result.failure(it) }
            partnerId = userRows.firstOrNull()?.odooMany2One("partner_id")?.id
        }
        val resolvedPartnerId = partnerId
            ?: return Result.failure(OdooException("Không tìm thấy Partner của tài khoản đang đăng nhập."))

        return client.read(
            model = "res.partner",
            ids = listOf(resolvedPartnerId),
            fields = listOf("id", "name", "phone", "email", "street", "city", "customer_rank"),
        ).mapCatching { rows ->
            val first = rows.firstOrNull()
                ?: throw OdooException("Không đọc được thông tin Partner #$resolvedPartnerId trên Odoo.")
            parsePartnerDto(first)
        }
    }

    suspend fun fetchCustomers(
        query: String = "",
        limit: Int = 30,
    ): Result<List<OdooPartnerDto>> {
        val domainCriteria = mutableListOf<Any>(
            odooCriterion("active", "=", true),
        )
        val cleanQuery = query.trim()
        if (cleanQuery.isNotEmpty()) {
            domainCriteria.add("|")
            domainCriteria.add("|")
            domainCriteria.add(odooCriterion("name", "ilike", cleanQuery))
            domainCriteria.add(odooCriterion("phone", "ilike", cleanQuery))
            domainCriteria.add(odooCriterion("street", "ilike", cleanQuery))
        }
        return client.searchRead(
            model = "res.partner",
            domain = odooDomain(*domainCriteria.toTypedArray()),
            fields = listOf("id", "name", "phone", "email", "street", "city", "customer_rank"),
            limit = limit,
            order = "customer_rank desc, id desc",
        ).map { rows ->
            rows.map(::parsePartnerDto)
        }
    }

    suspend fun createCustomer(
        name: String,
        phone: String? = null,
        email: String? = null,
        street: String? = null,
    ): Result<OdooPartnerDto> {
        val cleanName = name.trim()
        if (cleanName.isEmpty()) {
            return Result.failure(OdooException("Tên khách hàng không được để trống."))
        }
        val values = buildJsonObject {
            put("name", cleanName)
            put("customer_rank", 1)
            phone?.trim()?.takeIf { it.isNotEmpty() }?.let { put("phone", it) }
            email?.trim()?.takeIf { it.isNotEmpty() }?.let { put("email", it) }
            street?.trim()?.takeIf { it.isNotEmpty() }?.let { put("street", it) }
        }
        return client.create(model = "res.partner", values = values).mapCatching { partnerId ->
            val rows = client.read(
                model = "res.partner",
                ids = listOf(partnerId),
                fields = listOf("id", "name", "phone", "email", "street", "city", "customer_rank"),
            ).getOrThrow()
            rows.firstOrNull()?.let(::parsePartnerDto)
                ?: OdooPartnerDto(
                    id = partnerId,
                    name = cleanName,
                    phone = phone?.trim()?.takeIf { it.isNotEmpty() },
                    email = email?.trim()?.takeIf { it.isNotEmpty() },
                    city = null,
                    street = street?.trim()?.takeIf { it.isNotEmpty() },
                    customerRank = 1,
                )
        }
    }

    fun buildSaleOrderDomain(excludeDraft: Boolean = true): JsonArray {
        return if (excludeDraft) {
            odooDomain(odooCriterion("state", "!=", "draft"))
        } else {
            odooDomain()
        }
    }

    fun buildLatestDraftOrderDomain(partnerId: Int): JsonArray {
        return odooDomain(
            odooCriterion("partner_id", "=", partnerId),
            odooCriterion("state", "=", "draft"),
        )
    }

    suspend fun fetchSaleOrders(
        offset: Int = 0,
        limit: Int = 20,
        excludeDraft: Boolean = true,
    ): Result<List<OdooSaleOrderDto>> {
        return client.searchRead(
            model = "sale.order",
            domain = buildSaleOrderDomain(excludeDraft = excludeDraft),
            fields = listOf("id", "name", "partner_id", "amount_total", "state", "date_order", "order_line", "client_order_ref"),
            offset = offset,
            limit = limit,
            order = "id desc",
        ).map { rows ->
            rows.map(::parseSaleOrderDto)
        }
    }

    suspend fun fetchLatestDraftSaleOrderDetail(partnerId: Int): Result<OdooSaleOrderDetailDto?> {
        val latestRow = client.searchRead(
            model = "sale.order",
            domain = buildLatestDraftOrderDomain(partnerId),
            fields = listOf("id"),
            offset = 0,
            limit = 1,
            order = "write_date desc, id desc",
        ).getOrElse { return Result.failure(it) }.firstOrNull()
            ?: return Result.success(null)

        val orderId = latestRow.odooInt("id")
        if (orderId <= 0) return Result.success(null)
        return fetchSaleOrderDetail(orderId).map { it }
    }

    suspend fun fetchSaleOrderById(orderId: Int): Result<OdooSaleOrderDto> {
        return client.read(
            model = "sale.order",
            ids = listOf(orderId),
            fields = listOf("id", "name", "partner_id", "amount_total", "state", "date_order", "order_line", "client_order_ref"),
        ).mapCatching { rows ->
            val first = rows.firstOrNull()
                ?: throw OdooException("Không tìm thấy đơn hàng #$orderId trên Odoo.")
            parseSaleOrderDto(first)
        }
    }

    suspend fun fetchSaleOrderDetail(orderId: Int): Result<OdooSaleOrderDetailDto> {
        val orderRows = client.read(
            model = "sale.order",
            ids = listOf(orderId),
            fields = listOf(
                "id",
                "name",
                "partner_id",
                "partner_shipping_id",
                "user_id",
                "date_order",
                "validity_date",
                "state",
                "amount_untaxed",
                "amount_tax",
                "amount_total",
                "note",
                "client_order_ref",
                "order_line",
            ),
        ).getOrElse { return Result.failure(it) }

        val orderRow = orderRows.firstOrNull()
            ?: return Result.failure(OdooException("Không tìm thấy đơn hàng #$orderId trên Odoo."))

        val partner = orderRow.odooMany2One("partner_id")
        val shipping = orderRow.odooMany2One("partner_shipping_id")
        val salesperson = orderRow.odooMany2One("user_id")
        val lineIds = (orderRow["order_line"] as? JsonArray)
            ?.mapNotNull { it.jsonPrimitive.intOrNull }
            .orEmpty()

        val lines = if (lineIds.isNotEmpty()) {
            val lineRows = client.read(
                model = "sale.order.line",
                ids = lineIds,
                fields = listOf(
                    "id",
                    "product_id",
                    "name",
                    "product_uom_qty",
                    "qty_delivered",
                    "product_uom_id",
                    "price_unit",
                    "discount",
                    "price_subtotal",
                    "price_total",
                ),
            ).getOrElse { return Result.failure(it) }
            lineRows.map { lineRow ->
                val prod = lineRow.odooMany2One("product_id")
                val uom = lineRow.odooMany2One("product_uom_id")
                val rawName = lineRow.odooString("name").orEmpty().odooHtmlToPlainText()
                OdooSaleOrderLineDto(
                    id = lineRow.odooInt("id"),
                    productId = prod?.id,
                    productName = prod?.displayName ?: rawName.lineSequence().firstOrNull() ?: "Order Line",
                    description = rawName,
                    quantity = lineRow.odooDouble("product_uom_qty"),
                    qtyDelivered = lineRow.odooDouble("qty_delivered"),
                    uomName = uom?.displayName ?: "Units",
                    priceUnit = lineRow.odooDouble("price_unit"),
                    discount = lineRow.odooDouble("discount"),
                    priceSubtotal = lineRow.odooDouble("price_subtotal"),
                    priceTotal = lineRow.odooDouble("price_total"),
                )
            }
        } else {
            emptyList()
        }

        val partnerDto = partner?.id?.let { pid ->
            client.read(
                model = "res.partner",
                ids = listOf(pid),
                fields = listOf("id", "name", "phone", "email", "street", "city", "customer_rank"),
            ).getOrNull()?.firstOrNull()?.let(::parsePartnerDto)
        }

        val partnerAddr = listOfNotNull(
            partnerDto?.street?.takeIf { it.isNotBlank() },
            partnerDto?.city?.takeIf { it.isNotBlank() },
        ).joinToString(", ").takeIf { it.isNotBlank() }

        val cleanNote = orderRow.odooString("note")
            ?.odooHtmlToPlainText()
            ?.takeIf { it.isNotBlank() }

        return Result.success(
            OdooSaleOrderDetailDto(
                id = orderRow.odooInt("id"),
                name = orderRow.odooString("name") ?: "SO-$orderId",
                partnerId = partner?.id,
                partnerName = partner?.displayName ?: "Walk-in Customer",
                partnerPhone = partnerDto?.phone,
                partnerAddress = partnerAddr,
                shippingAddress = shipping?.displayName?.takeIf { it.isNotBlank() && it != partner?.displayName },
                salespersonName = salesperson?.displayName,
                dateOrder = orderRow.odooString("date_order") ?: "",
                validityDate = orderRow.odooString("validity_date"),
                state = orderRow.odooString("state") ?: "draft",
                clientOrderRef = orderRow.odooString("client_order_ref"),
                note = cleanNote,
                amountUntaxed = orderRow.odooDouble("amount_untaxed"),
                amountTax = orderRow.odooDouble("amount_tax"),
                amountTotal = orderRow.odooDouble("amount_total"),
                lines = lines,
            ),
        )
    }

    private fun buildOrderLineCommands(
        lines: List<OdooSaleOrderLineInput>,
        clearExisting: Boolean,
    ): JsonArray = buildJsonArray {
        if (clearExisting) {
            add(
                buildJsonArray {
                    add(JsonPrimitive(5))
                    add(JsonPrimitive(0))
                    add(JsonPrimitive(0))
                },
            )
        }
        lines.forEach { line ->
            add(
                buildJsonArray {
                    add(JsonPrimitive(0))
                    add(JsonPrimitive(0))
                    add(
                        buildJsonObject {
                            put("product_id", line.productId)
                            put("product_uom_qty", line.quantity)
                            line.priceUnit?.let { put("price_unit", it) }
                            if (line.discount > 0.0) {
                                put("discount", line.discount)
                            }
                            line.name?.let { put("name", it) }
                        },
                    )
                },
            )
        }
    }

    /**
     * Creates a `sale.order` in Odoo 20 using `(0, 0, {...})` One2many command syntax.
     */
    suspend fun createSaleOrder(
        partnerId: Int,
        lines: List<OdooSaleOrderLineInput>,
        note: String? = null,
        clientOrderRef: String? = null,
    ): Result<Int> {
        val values = buildJsonObject {
            put("partner_id", partnerId)
            put("order_line", buildOrderLineCommands(lines, clearExisting = false))
            if (!clientOrderRef.isNullOrBlank()) {
                put("client_order_ref", clientOrderRef.trim())
            }
            if (!note.isNullOrBlank()) {
                put("note", note.trim())
            }
        }
        return client.create(model = "sale.order", values = values)
    }

    /**
     * Creates or updates a Draft Quotation (`sale.order` with state `draft`/`sent`) on Odoo 20
     * to stay in sync with the user's cart. When [lines] is empty and [existingOrderId] exists,
     * removes or clears the draft quotation.
     */
    suspend fun syncDraftSaleOrder(
        existingOrderId: Int?,
        partnerId: Int,
        lines: List<OdooSaleOrderLineInput>,
        note: String? = null,
        clientOrderRef: String? = null,
    ): Result<OdooSaleOrderDto?> {
        if (lines.isEmpty()) {
            if (existingOrderId != null) {
                val unlinkRes = client.unlink(model = "sale.order", ids = listOf(existingOrderId))
                if (unlinkRes.isFailure) {
                    client.write(
                        model = "sale.order",
                        ids = listOf(existingOrderId),
                        values = buildJsonObject {
                            put("order_line", buildOrderLineCommands(emptyList(), clearExisting = true))
                        },
                    )
                }
            }
            return Result.success(null)
        }

        if (existingOrderId != null) {
            val currentDto = fetchSaleOrderById(existingOrderId).getOrNull()
            if (currentDto != null && (currentDto.state == "draft" || currentDto.state == "sent")) {
                val values = buildJsonObject {
                    put("partner_id", partnerId)
                    put("order_line", buildOrderLineCommands(lines, clearExisting = true))
                    if (clientOrderRef != null) {
                        put("client_order_ref", clientOrderRef.trim())
                    }
                    if (note != null) {
                        put("note", note.trim())
                    }
                }
                val writeRes = client.write(
                    model = "sale.order",
                    ids = listOf(existingOrderId),
                    values = values,
                )
                return if (writeRes.isSuccess) {
                    fetchSaleOrderById(existingOrderId).map { it }
                } else {
                    Result.failure(writeRes.exceptionOrNull()!!)
                }
            }
        }

        val createRes = createSaleOrder(
            partnerId = partnerId,
            lines = lines,
            note = note,
            clientOrderRef = clientOrderRef,
        )
        if (createRes.isFailure) {
            return Result.failure(createRes.exceptionOrNull()!!)
        }
        return fetchSaleOrderById(createRes.getOrThrow()).map { it }
    }

    suspend fun confirmSaleOrder(orderId: Int): Result<Boolean> {
        val args = buildJsonArray {
            add(buildJsonArray { add(JsonPrimitive(orderId)) })
        }
        return client.callKw(model = "sale.order", method = "action_confirm", args = args).map { true }
    }

    /**
     * Syncs the draft `sale.order` (updating [existingDraftOrderId] if present or creating one),
     * optionally confirms it via `action_confirm`, and returns the resulting `sale.order` record.
     */
    suspend fun placeOrder(
        partnerId: Int,
        lines: List<OdooSaleOrderLineInput>,
        confirmImmediately: Boolean = true,
        note: String? = null,
        clientOrderRef: String? = null,
        existingDraftOrderId: Int? = null,
    ): Result<OdooSaleOrderDto> {
        if (lines.isEmpty()) {
            return Result.failure(OdooException("Đơn hàng phải có ít nhất 1 sản phẩm."))
        }
        val orderDto = syncDraftSaleOrder(
            existingOrderId = existingDraftOrderId,
            partnerId = partnerId,
            lines = lines,
            note = note,
            clientOrderRef = clientOrderRef,
        ).getOrElse { return Result.failure(it) }
            ?: return Result.failure(OdooException("Không tạo được đơn hàng nháp trên Odoo."))

        if (confirmImmediately && orderDto.state != "sale" && orderDto.state != "done") {
            val confirmResult = confirmSaleOrder(orderDto.id)
            if (confirmResult.isFailure) {
                return Result.failure(confirmResult.exceptionOrNull()!!)
            }
            return fetchSaleOrderById(orderDto.id)
        }
        return Result.success(orderDto)
    }

    /**
     * Registers a new internal/sales user (`res.users`) on Odoo 20 using the configured
     * service credentials from [OdooConfig] so Server URL & Database stay hidden from UI.
     */
    suspend fun registerUser(
        fullName: String,
        login: String,
        password: String,
        phone: String? = null,
        serviceConfig: OdooServerConfig = OdooConfig.default,
    ): Result<OdooServerConfig> {
        val cleanName = fullName.trim()
        val cleanLogin = login.trim()
        if (cleanName.isEmpty()) {
            return Result.failure(OdooException("Vui lòng nhập họ và tên."))
        }
        if (cleanLogin.isEmpty()) {
            return Result.failure(OdooException("Vui lòng nhập tên đăng nhập hoặc email."))
        }
        if (password.length < 4) {
            return Result.failure(OdooException("Mật khẩu phải có ít nhất 4 ký tự."))
        }

        val adminClient = OdooClient(serviceConfig)
        return try {
            val authRes = adminClient.authenticate(serviceConfig)
            if (authRes.isFailure) {
                return Result.failure(authRes.exceptionOrNull()!!)
            }

            val existingCount = adminClient.searchCount(
                model = "res.users",
                domain = odooDomain(odooCriterion("login", "=", cleanLogin)),
            ).getOrElse { return Result.failure(it) }

            if (existingCount > 0) {
                return Result.failure(OdooException("Tài khoản '$cleanLogin' đã tồn tại trên Odoo."))
            }

            // Look up "Sales / User: Own Documents Only" so the registered user can browse & place orders
            val salesGroups = adminClient.searchRead(
                model = "res.groups",
                domain = odooDomain(odooCriterion("full_name", "ilike", "Sales / User: Own Documents Only")),
                fields = listOf("id"),
                limit = 1,
            ).getOrNull().orEmpty()
            val salesGroupId = salesGroups.firstOrNull()?.odooInt("id", default = -1)?.takeIf { it > 0 }

            val values = buildJsonObject {
                put("name", cleanName)
                put("login", cleanLogin)
                put("password", password)
                if (cleanLogin.contains("@")) {
                    put("email", cleanLogin)
                }
                phone?.trim()?.takeIf { it.isNotEmpty() }?.let { put("phone", it) }
                if (salesGroupId != null) {
                    put(
                        "group_ids",
                        buildJsonArray {
                            add(
                                buildJsonArray {
                                    add(JsonPrimitive(4))
                                    add(JsonPrimitive(salesGroupId))
                                },
                            )
                        },
                    )
                }
            }

            val createRes = adminClient.create(model = "res.users", values = values)
            if (createRes.isFailure) {
                Result.failure(createRes.exceptionOrNull()!!)
            } else {
                Result.success(
                    serviceConfig.copy(
                        username = cleanLogin,
                        password = password,
                    ),
                )
            }
        } finally {
            adminClient.close()
        }
    }

    private fun buildProductDomain(
        query: String,
        categoryId: Int?,
        inStockOnly: Boolean,
        source: String?,
    ): JsonArray {
        val domainCriteria = mutableListOf<Any>(
            odooCriterion("sale_ok", "=", true),
        )
        val cleanSource = source?.trim()
        if (!cleanSource.isNullOrEmpty()) {
            domainCriteria.add(odooCriterion("source", "=ilike", cleanSource))
        }
        if (categoryId != null) {
            domainCriteria.add(odooCriterion("categ_id", "child_of", categoryId))
        }
        if (inStockOnly) {
            domainCriteria.add(odooCriterion("qty_available", ">", 0))
        }
        val cleanQuery = query.trim()
        if (cleanQuery.isNotEmpty()) {
            domainCriteria.add("|")
            domainCriteria.add("|")
            domainCriteria.add(odooCriterion("name", "ilike", cleanQuery))
            domainCriteria.add(odooCriterion("default_code", "ilike", cleanQuery))
            domainCriteria.add(odooCriterion("barcode", "ilike", cleanQuery))
        }
        return odooDomain(*domainCriteria.toTypedArray())
    }

    private fun parseProductDto(row: JsonObject): OdooProductDto {
        val categ = row.odooMany2One("categ_id")
        val uom = row.odooMany2One("uom_id")
        val variant = row.odooMany2One("product_variant_id")
        val image = row.odooImageBase64("image_512") ?: row.odooImageBase64("image_128")
        return OdooProductDto(
            id = row.odooInt("id"),
            productVariantId = variant?.id,
            name = row.odooString("name") ?: "Unnamed Product",
            defaultCode = row.odooString("default_code"),
            barcode = row.odooString("barcode"),
            listPrice = row.odooDouble("list_price"),
            standardPrice = row.odooDouble("standard_price"),
            qtyAvailable = row.odooDouble("qty_available"),
            virtualAvailable = row.odooDouble("virtual_available"),
            productType = row.odooString("type") ?: "consu",
            isStorable = row.odooBool("is_storable", default = false),
            categoryId = categ?.id,
            categoryName = categ?.displayName?.substringAfterLast("/")?.trim() ?: "Odoo Catalog",
            descriptionSale = row.odooString("description_sale")
                ?.odooHtmlToPlainText()
                ?.takeIf { it.isNotBlank() },
            uomName = uom?.displayName,
            source = row.odooString("source"),
            sourceId = row.odooString("source_id"),
            sourceState = row.odooString("source_state"),
            imageBase64 = image,
        )
    }

    private fun parsePartnerDto(row: JsonObject): OdooPartnerDto = OdooPartnerDto(
        id = row.odooInt("id"),
        name = row.odooString("name") ?: "Partner #${row.odooInt("id")}",
        phone = row.odooString("phone"),
        email = row.odooString("email"),
        city = row.odooString("city"),
        street = row.odooString("street"),
        customerRank = row.odooInt("customer_rank", default = 0),
    )

    private fun parseSaleOrderDto(row: JsonObject): OdooSaleOrderDto {
        val partner = row.odooMany2One("partner_id")
        val linesCount = (row["order_line"] as? JsonArray)?.size ?: 0
        return OdooSaleOrderDto(
            id = row.odooInt("id"),
            name = row.odooString("name") ?: "SO-${row.odooInt("id")}",
            partnerId = partner?.id,
            partnerName = partner?.displayName ?: "Walk-in Customer",
            amountTotal = row.odooDouble("amount_total"),
            state = row.odooString("state") ?: "draft",
            dateOrder = row.odooString("date_order") ?: "",
            orderLineCount = linesCount,
            clientOrderRef = row.odooString("client_order_ref"),
        )
    }
}

fun OdooCategoryDto.toCategoryItem(): CategoryItem = CategoryItem(
    id = id.toString(),
    name = name,
    itemCount = productCount,
)

fun OdooProductDto.toProductItem(): ProductItem {
    val visual = ProductVisualType.entries[id.mod(ProductVisualType.entries.size)]
    val stock = qtyAvailable.roundToIntOrZero()
    val forecast = virtualAvailable.roundToIntOrZero()
    val uom = uomName ?: "Units"
    val skuCode = defaultCode ?: "ODOO-$id"
    val sourceLabel = source?.takeIf { it.isNotBlank() } ?: "Odoo"
    val typeLabel = when {
        productType == "service" -> "Service"
        isStorable -> "Storable Goods"
        else -> "Consumable (Non-storable)"
    }
    val note = when {
        stock > 0 -> "$sourceLabel • $uom"
        !isStorable || productType == "service" -> "$sourceLabel • Orderable"
        else -> "$sourceLabel • Quote Ready"
    }
    val cleanDescription = descriptionSale?.odooHtmlToPlainText()?.takeIf { it.isNotBlank() }
    val compactSubtitle = cleanDescription
        ?.replace(Regex("\\s*\n+\\s*"), " • ")
        ?.takeIf { it.isNotBlank() }

    return ProductItem(
        id = id.toString(),
        variantId = productVariantId,
        name = name,
        subtitle = compactSubtitle
            ?: "Source: $sourceLabel • SKU $skuCode • $typeLabel",
        sku = skuCode,
        barcode = barcode ?: "N/A",
        category = categoryName,
        priceVnd = listPrice.roundToLong(),
        priceNote = note,
        stockQty = stock,
        restockHint = if (!isStorable) "Made to Order / Non-storable" else "Available for Quote",
        visualType = visual,
        isFeatured = true,
        costPriceVnd = standardPrice.roundToLong(),
        uomName = uom,
        productType = productType,
        isStorable = isStorable,
        forecastQty = forecast,
        imageBase64 = imageBase64,
        source = sourceLabel,
        sourceId = sourceId,
        sourceState = sourceState,
        isFromOdoo = true,
        switchOptions = emptyList(),
        connectivityOptions = emptyList(),
        finishes = emptyList(),
        features = listOfNotNull(
            ProductFeature(
                title = "Odoo 20 Product (#$id • Source: $sourceLabel)",
                description = cleanDescription
                    ?: "Synced directly from Odoo product.template ($typeLabel).",
            ),
            ProductFeature(
                title = "Pricing & Unit of Measure",
                description = "List Price: ${formatVnd(listPrice.roundToLong())} / $uom • Cost: ${formatVnd(standardPrice.roundToLong())}",
            ),
            ProductFeature(
                title = "Inventory Tracking",
                description = if (isStorable) {
                    "Tracked in warehouse stock ($stock on-hand, $forecast forecasted)."
                } else {
                    "Non-storable item — always available for sales quotations without warehouse stock lock."
                },
            ),
        ),
        specs = listOfNotNull(
            ProductSpec("Odoo Template ID", "#$id"),
            ProductSpec("Source", sourceLabel),
            sourceId?.let { ProductSpec("Source ID", it) },
            sourceState?.let { ProductSpec("Source State", it) },
            ProductSpec("Variant ID", productVariantId?.toString() ?: "N/A"),
            ProductSpec("Internal Reference (SKU)", skuCode),
            ProductSpec("Barcode", barcode ?: "N/A"),
            ProductSpec("Category", categoryName),
            ProductSpec("Unit of Measure", uom),
            ProductSpec("Product Type", typeLabel),
            ProductSpec("On-Hand / Forecast", "$stock / $forecast $uom"),
        ),
    )
}

fun OdooSaleOrderDto.toSalesOrderItem(): SalesOrderItem {
    val readableStatus = when (state) {
        "sale" -> "Confirmed"
        "sent" -> "Quotation Sent"
        "done" -> "Delivered"
        "cancel" -> "Cancelled"
        else -> "Draft"
    }
    return SalesOrderItem(
        orderNumber = name,
        customerName = partnerName,
        itemCount = orderLineCount,
        totalVnd = amountTotal.roundToLong(),
        status = readableStatus,
        updatedAt = dateOrder.take(16).ifBlank { "Odoo 20" },
        id = id,
    )
}

private fun Double.roundToIntOrZero(): Int = roundToLong().toInt().coerceAtLeast(0)
