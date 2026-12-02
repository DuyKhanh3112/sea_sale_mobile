package com.example.seasalemobile.network

import com.example.seasalemobile.config.OdooConfig
import com.example.seasalemobile.config.OdooServerConfig
import com.example.seasalemobile.ui.model.StockStatus
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.jsonObject
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.test.assertTrue

class OdooNetworkTest {
    @Test
    fun `apiBaseUrl strips trailing odoo web prefix`() {
        assertEquals("https://test.odoo20.seateklab.vn", OdooConfig.default.apiBaseUrl)

        val custom = OdooServerConfig(
            serverUrl = "https://erp.example.com/odoo/",
            database = "prod",
            username = "sales",
            password = "secret",
        )
        assertEquals("https://erp.example.com", custom.apiBaseUrl)
    }

    @Test
    fun `odoo json helpers handle false convention many2one and image payloads`() {
        val raw = """
            {
              "id": 167,
              "name": "Nước uống DannyGreen (Lon)",
              "default_code": "lon-1",
              "barcode": false,
              "list_price": 35000.0,
              "sale_ok": true,
              "is_storable": true,
              "categ_id": [12, "All / Saleable / Drinks"],
              "product_variant_id": [167, "[lon-1] Nước uống DannyGreen (Lon)"],
              "image_128": {"content": "/9j/4AAQSkZJRg=="},
              "empty_img": false
            }
        """.trimIndent()
        val obj = Json.parseToJsonElement(raw).jsonObject

        assertEquals(167, obj.odooInt("id"))
        assertEquals("lon-1", obj.odooString("default_code"))
        assertNull(obj.odooString("barcode"))
        assertEquals(35000.0, obj.odooDouble("list_price"))
        assertTrue(obj.odooBool("sale_ok"))
        assertTrue(obj.odooBool("is_storable"))
        assertFalse(obj.odooBool("missing_flag", default = false))
        assertEquals("/9j/4AAQSkZJRg==", obj.odooImageBase64("image_128"))
        assertNull(obj.odooImageBase64("empty_img"))

        val categ = obj.odooMany2One("categ_id")
        assertEquals(12, categ?.id)
        assertEquals("All / Saleable / Drinks", categ?.displayName)

        val variant = obj.odooMany2One("product_variant_id")
        assertEquals(167, variant?.id)
    }

    @Test
    fun `odoo domain builder encodes criteria and logical operators`() {
        val domain = odooDomain(
            odooCriterion("sale_ok", "=", true),
            "|",
            odooCriterion("name", "ilike", "Bí"),
            odooCriterion("default_code", "ilike", "100020"),
        )
        assertEquals(4, domain.size)
        assertEquals(
            """[["sale_ok","=",true],"|",["name","ilike","Bí"],["default_code","ilike","100020"]]""",
            domain.toString(),
        )
    }

    @Test
    fun `dto mappers convert odoo records to orderable ui models`() {
        val productDto = OdooProductDto(
            id = 65,
            productVariantId = 65,
            name = "Chậu cây Công chúa hồng",
            defaultCode = "HRV-065",
            barcode = null,
            listPrice = 175000.0,
            standardPrice = 0.0,
            qtyAvailable = 0.0,
            virtualAvailable = 0.0,
            productType = "consu",
            isStorable = false,
            categoryId = null,
            categoryName = "Odoo Catalog",
            descriptionSale = null,
            uomName = "Units",
            source = "Haravan",
            sourceId = "1069680457:1158",
            sourceState = "original",
            imageBase64 = "/9j/4AAQSkZJRg==",
        )
        val uiProduct = productDto.toProductItem()
        assertEquals("65", uiProduct.id)
        assertEquals(65, uiProduct.variantId)
        assertEquals("HRV-065", uiProduct.sku)
        assertEquals("Haravan", uiProduct.source)
        assertEquals("1069680457:1158", uiProduct.sourceId)
        assertEquals("original", uiProduct.sourceState)
        assertEquals(175000L, uiProduct.priceVnd)
        assertEquals(0, uiProduct.stockQty)
        assertEquals(StockStatus.ORDERABLE, uiProduct.stockStatus)
        assertTrue(uiProduct.canAddToQuote)
        assertTrue(uiProduct.isFromOdoo)
        assertEquals("/9j/4AAQSkZJRg==", uiProduct.imageBase64)

        val orderDto = OdooSaleOrderDto(
            id = 55,
            name = "S00055",
            partnerId = 105,
            partnerName = "Công ty ABC",
            amountTotal = 160000.0,
            state = "sale",
            dateOrder = "2026-12-02 09:00:00",
            orderLineCount = 2,
            clientOrderRef = "PO-2026-001",
        )
        val uiOrder = orderDto.toSalesOrderItem()
        assertEquals(55, uiOrder.id)
        assertEquals("S00055", uiOrder.orderNumber)
        assertEquals("Confirmed", uiOrder.status)
        assertEquals(160000L, uiOrder.totalVnd)
        assertEquals(2, uiOrder.itemCount)

        val detailDto = OdooSaleOrderDetailDto(
            id = 55,
            name = "S00055",
            partnerId = 105,
            partnerName = "Công ty ABC",
            partnerPhone = "0901234567",
            partnerAddress = "Số 49 đường số 4, TP.HCM",
            shippingAddress = "Kho Thủ Đức",
            salespersonName = "Mitchell Admin",
            dateOrder = "2026-12-02 09:00:00",
            validityDate = "2026-12-31",
            state = "sale",
            amountUntaxed = 145455.0,
            amountTax = 14545.0,
            amountTotal = 160000.0,
            note = "Giao giờ hành chính",
            clientOrderRef = "PO-2026-001",
            lines = listOf(
                OdooSaleOrderLineDto(
                    id = 501,
                    productId = 65,
                    productName = "Chậu cây Công chúa hồng",
                    description = "Chậu cây Công chúa hồng",
                    quantity = 2.0,
                    qtyDelivered = 1.0,
                    uomName = "Units",
                    priceUnit = 80000.0,
                    discount = 0.0,
                    priceSubtotal = 145455.0,
                    priceTotal = 160000.0,
                ),
            ),
        )
        assertEquals(55, detailDto.id)
        assertEquals(1, detailDto.lines.size)
        assertEquals("Units", detailDto.lines.first().uomName)

        val draftOrder = orderDto.copy(state = "draft").toSalesOrderItem()
        assertEquals("Draft", draftOrder.status)

        val cancelledOrder = orderDto.copy(state = "cancel").toSalesOrderItem()
        assertEquals("Cancelled", cancelledOrder.status)

        val partner = OdooPartnerDto(
            id = 105,
            name = "CÔNG TY TNHH THE FRESH GARDEN",
            phone = "0901234567",
            email = null,
            city = "TP.HCM",
            street = "Số 49 đường số 4",
            customerRank = 1,
        )
        assertEquals(105, partner.id)
        assertEquals(1, partner.customerRank)
    }

    @Test
    fun `html description helper strips tags and decodes html entities`() {
        val rawHtml = """
            <p>Cây <strong>Công chúa hồng</strong> &amp; chậu sứ&nbsp;cao cấp.</p>
            <ul>
              <li>Chiều cao: 30&ndash;40cm</li>
              <li>Ánh sáng &lt;trung bình&gt; &amp; dễ chăm sóc &#8363;</li>
            </ul>
        """.trimIndent()
        val expected = """
            Cây Công chúa hồng & chậu sứ cao cấp.
            • Chiều cao: 30–40cm
            • Ánh sáng <trung bình> & dễ chăm sóc ₫
        """.trimIndent()
        assertEquals(expected, rawHtml.odooHtmlToPlainText())

        val htmlProduct = OdooProductDto(
            id = 77,
            productVariantId = 77,
            name = "Test HTML",
            defaultCode = "HTML-1",
            barcode = null,
            listPrice = 100000.0,
            standardPrice = 0.0,
            qtyAvailable = 5.0,
            virtualAvailable = 5.0,
            productType = "consu",
            isStorable = true,
            categoryId = 1,
            categoryName = "Plants",
            descriptionSale = "<p>Dòng 1<br/>Dòng 2 &amp; mô tả</p>",
            uomName = "Units",
            source = "Haravan",
        ).toProductItem()
        assertEquals("Dòng 1 • Dòng 2 & mô tả", htmlProduct.subtitle)
        assertEquals("Dòng 1\nDòng 2 & mô tả", htmlProduct.features.first().description)
    }

    @Test
    fun `saved odoo session serializes uid and clears cleanly`() {
        val store = InMemoryOdooSessionStore()
        assertNull(store.loadSession())

        val saved = SavedOdooSession(
            uid = 12,
            sessionId = "abc_session_cookie_123",
            serverUrl = "https://test.odoo20.seateklab.vn/odoo",
            database = "test",
            username = "sales01",
            name = "Nguyen Van A",
            partnerId = 44,
            companyId = 1,
            serverVersion = "20.0",
            lang = "vi_VN",
            tz = "Asia/Ho_Chi_Minh",
        )
        val decoded = SavedOdooSession.fromJsonString(saved.toJsonString())
        assertEquals(saved, decoded)
        assertEquals(12, decoded?.toOdooSession()?.uid)
        assertEquals("", decoded?.toServerConfig()?.password)

        store.saveSession(saved)
        assertEquals(12, store.loadSession()?.uid)

        store.clearSession()
        assertNull(store.loadSession())
    }

    @Test
    fun `sale order domain excludes draft orders by default`() {
        val client = OdooClient()
        val api = OdooSalesApi(client)

        val defaultDomain = api.buildSaleOrderDomain()
        assertEquals("""[["state","!=","draft"]]""", defaultDomain.toString())

        val allDomain = api.buildSaleOrderDomain(excludeDraft = false)
        assertEquals("[]", allDomain.toString())

        val latestDraftDomain = api.buildLatestDraftOrderDomain(partnerId = 105)
        assertEquals("""[["partner_id","=",105],["state","=","draft"]]""", latestDraftDomain.toString())

        client.close()
    }
}
