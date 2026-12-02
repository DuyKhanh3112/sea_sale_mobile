package com.example.seasalemobile.ui.model

enum class ProductVisualType {
    KEYBOARD,
    CHAIR,
    MONITOR,
    DOCK,
    MOUSE,
    WEBCAM,
    HEADSET,
    DESK,
    CHARGER,
    SPEAKERPHONE,
}

enum class StockStatus {
    IN_STOCK,
    LOW_STOCK,
    ORDERABLE,
    OUT_OF_STOCK,
}

data class CategoryItem(
    val id: String,
    val name: String,
    val itemCount: Int,
)

data class ProductSpec(
    val label: String,
    val value: String,
)

data class ProductFeature(
    val title: String,
    val description: String,
)

data class ProductItem(
    val id: String,
    val variantId: Int? = null,
    val name: String,
    val subtitle: String,
    val sku: String,
    val barcode: String,
    val category: String,
    val priceVnd: Long,
    val priceNote: String,
    val stockQty: Int,
    val restockHint: String? = null,
    val visualType: ProductVisualType,
    val isFeatured: Boolean = false,
    val isFavoriteDefault: Boolean = false,
    val warehouseLocation: String = "WH/Stock",
    val incomingQty: Int = 0,
    val costPriceVnd: Long = (priceVnd * 0.65).toLong(),
    val uomName: String = "Units",
    val productType: String = "consu",
    val isStorable: Boolean = true,
    val forecastQty: Int = stockQty,
    val imageBase64: String? = null,
    val source: String? = null,
    val sourceId: String? = null,
    val sourceState: String? = null,
    val isFromOdoo: Boolean = false,
    val switchOptions: List<String> = listOf("Tactile Brown", "Linear Red", "Clicky Blue"),
    val connectivityOptions: List<String> = listOf("Tri-Mode (2.4G+BT)", "Wired Only"),
    val finishes: List<Pair<String, Long>> = listOf(
        "Slate Black" to 0xFF0F172A,
        "Arctic White" to 0xFFF1F5F9,
        "Navy Blue" to 0xFF00288E,
    ),
    val features: List<ProductFeature> = defaultFeatures,
    val specs: List<ProductSpec> = defaultSpecs,
) {
    val stockStatus: StockStatus
        get() = when {
            stockQty > 5 -> StockStatus.IN_STOCK
            stockQty in 1..5 -> StockStatus.LOW_STOCK
            isFromOdoo -> StockStatus.ORDERABLE
            else -> StockStatus.OUT_OF_STOCK
        }

    val canAddToQuote: Boolean
        get() = stockStatus != StockStatus.OUT_OF_STOCK
}

data class CartItem(
    val product: ProductItem,
    val quantity: Int,
    val selectedVariant: String = "",
)

data class SalesOrderItem(
    val orderNumber: String,
    val customerName: String,
    val itemCount: Int,
    val totalVnd: Long,
    val status: String,
    val updatedAt: String,
    val id: Int = 0,
)

fun formatVnd(amount: Long): String {
    val raw = amount.toString()
    val sb = StringBuilder()
    var count = 0
    for (i in raw.length - 1 downTo 0) {
        sb.append(raw[i])
        count++
        if (count % 3 == 0 && i != 0) {
            sb.append('.')
        }
    }
    return "${sb.reverse()} ₫"
}

private val defaultFeatures = listOf(
    ProductFeature(
        title = "Hot-Swappable Switches",
        description = "Compatible with nearly all 3-pin and 5-pin MX mechanical switches without soldering.",
    ),
    ProductFeature(
        title = "4000mAh Extended Battery",
        description = "Provides up to 200 hours continuous typing with RGB backlight off via Bluetooth mode.",
    ),
    ProductFeature(
        title = "PBT Double-Shot Keycaps",
        description = "Oil-resistant matte profile ensuring crystal clear legends and satisfying acoustic depth.",
    ),
    ProductFeature(
        title = "Dedicated macOS / Windows Switch",
        description = "Instant physical toggling of top modifier keys with additional replacement keycaps included.",
    ),
)

private val defaultSpecs = listOf(
    ProductSpec("Dimensions", "315 x 125 x 39 mm"),
    ProductSpec("Weight", "845g ± 15g"),
    ProductSpec("Polling Rate", "1000Hz (2.4G & Type-C)"),
    ProductSpec("Backlight", "South-facing RGB (18 Modes)"),
)

object SampleSalesData {
    val categories = listOf(
        CategoryItem("all", "All", 428),
        CategoryItem("electronics", "Electronics", 142),
        CategoryItem("office", "Office", 86),
        CategoryItem("furniture", "Furniture", 54),
        CategoryItem("accessories", "Accessories", 210),
        CategoryItem("services", "Services", 18),
    )

    val products = listOf(
        ProductItem(
            id = "p1",
            name = "Wireless Mechanical Keyboard Pro",
            subtitle = "Multi-Device Bluetooth 5.2 / 2.4G Ultra-low Latency",
            sku = "ACC-KEY-002",
            barcode = "893601245781",
            category = "Accessories",
            priceVnd = 850_000L,
            priceNote = "B2B Base",
            stockQty = 25,
            visualType = ProductVisualType.KEYBOARD,
            isFeatured = true,
            isFavoriteDefault = true,
            costPriceVnd = 540_000L,
        ),
        ProductItem(
            id = "p2",
            name = "Ergonomic Executive Mesh Chair",
            subtitle = "Breathable lumbar support system with polished aluminum base",
            sku = "FUR-CHR-109",
            barcode = "893601245812",
            category = "Furniture",
            priceVnd = 3_450_000L,
            priceNote = "Volume Tier 1",
            stockQty = 3,
            visualType = ProductVisualType.CHAIR,
            isFeatured = true,
            switchOptions = listOf("Standard Tilt", "4D Armrest", "Headrest Pro"),
            connectivityOptions = listOf("Nylon Castor", "Silent PU Wheel"),
            features = listOf(
                ProductFeature("Dynamic Lumbar Support", "Auto-adjusting lower back curve for 8+ hour executive sessions."),
                ProductFeature("High-Tension Korean Mesh", "Heat-dissipating weave tested up to 135kg static load."),
                ProductFeature("Class-4 Gas Lift", "TUV-certified hydraulic cylinder with smooth height lock."),
            ),
            specs = listOf(
                ProductSpec("Seat Height", "450 - 540 mm"),
                ProductSpec("Max Load", "135 kg"),
                ProductSpec("Frame", "Die-cast Aluminum"),
                ProductSpec("Warranty", "36 Months Odoo RMA"),
            ),
        ),
        ProductItem(
            id = "p3",
            name = "4K UltraWide Monitor 34\"",
            subtitle = "Curved IPS panel 144Hz USB-C 90W PD for executive workflows",
            sku = "ELE-MON-034",
            barcode = "893601245901",
            category = "Electronics",
            priceVnd = 8_900_000L,
            priceNote = "Partner Spec",
            stockQty = 12,
            visualType = ProductVisualType.MONITOR,
            isFeatured = true,
            switchOptions = listOf("34\" Curved", "27\" Flat 4K", "49\" Dual QHD"),
            connectivityOptions = listOf("USB-C 90W + DP", "HDMI 2.1 Dual"),
            features = listOf(
                ProductFeature("99% DCI-P3 Calibration", "Factory color calibrated for analytics & design teams."),
                ProductFeature("Single-Cable USB-C Hub", "Delivers 90W laptop charging, video, and gigabit data."),
            ),
            specs = listOf(
                ProductSpec("Resolution", "3440 x 1440 (UWQHD)"),
                ProductSpec("Refresh Rate", "144 Hz"),
                ProductSpec("Brightness", "400 nits HDR400"),
                ProductSpec("Ports", "USB-C, 2x HDMI 2.1, DP 1.4"),
            ),
        ),
        ProductItem(
            id = "p4",
            name = "Smart Docking Station Dual HDMI",
            subtitle = "Thunderbolt USB-C 11-in-1 hub with dual 4K60 display output",
            sku = "ACC-DOC-012",
            barcode = "893601245334",
            category = "Accessories",
            priceVnd = 1_250_000L,
            priceNote = "Restock in 4d",
            stockQty = 0,
            restockHint = "Restock in 4d",
            visualType = ProductVisualType.DOCK,
            isFeatured = true,
            switchOptions = listOf("Dual HDMI", "Triple Display"),
            connectivityOptions = listOf("100W PD", "140W PD Pro"),
        ),
        ProductItem(
            id = "p5",
            name = "Wireless Ergonomic Mouse MX",
            subtitle = "Vertical comfort grip with 8000 DPI darkfield glass sensor",
            sku = "ACC-MOU-089",
            barcode = "893601245611",
            category = "Accessories",
            priceVnd = 1_450_000L,
            priceNote = "B2B Base",
            stockQty = 48,
            visualType = ProductVisualType.MOUSE,
            switchOptions = listOf("Silent Click", "Tactile Standard"),
            connectivityOptions = listOf("Logi Bolt + BT", "USB-C Dongle"),
        ),
        ProductItem(
            id = "p6",
            name = "Ultra HD 4K Conference Webcam",
            subtitle = "Auto-framing AI lens with privacy shutter and dual beam mics",
            sku = "ELE-CAM-022",
            barcode = "893601245700",
            category = "Electronics",
            priceVnd = 2_100_000L,
            priceNote = "Volume Tier 1",
            stockQty = 2,
            visualType = ProductVisualType.WEBCAM,
            switchOptions = listOf("4K 30fps", "1080p 60fps"),
            connectivityOptions = listOf("USB-C Direct", "USB-A Adapter"),
        ),
        ProductItem(
            id = "p7",
            name = "Acoustic Noise Cancelling Headset",
            subtitle = "Hybrid ANC over-ear enterprise headset with boom mic",
            sku = "ACC-HDS-054",
            barcode = "893601245722",
            category = "Accessories",
            priceVnd = 1_850_000L,
            priceNote = "B2B Base",
            stockQty = 15,
            visualType = ProductVisualType.HEADSET,
            isFavoriteDefault = true,
            switchOptions = listOf("Teams Certified", "UC Standard"),
            connectivityOptions = listOf("BT 5.3 + Dongle", "USB-C Wired"),
        ),
        ProductItem(
            id = "p8",
            name = "Executive Standing Desk 140x70",
            subtitle = "Dual-motor height adjustable oak top with memory keypad",
            sku = "FUR-DSK-301",
            barcode = "893601245888",
            category = "Furniture",
            priceVnd = 6_200_000L,
            priceNote = "Partner Spec",
            stockQty = 8,
            visualType = ProductVisualType.DESK,
            switchOptions = listOf("140x70 cm", "160x80 cm"),
            connectivityOptions = listOf("Dual Motor", "Cable Tray Kit"),
        ),
        ProductItem(
            id = "p9",
            name = "USB-C Fast Charger 100W GaN",
            subtitle = "Compact 4-port GaN power adapter with foldable prongs",
            sku = "ACC-CHG-100",
            barcode = "893601245990",
            category = "Accessories",
            priceVnd = 650_000L,
            priceNote = "Out of Stock",
            stockQty = 0,
            restockHint = "PO-0091 Incoming",
            visualType = ProductVisualType.CHARGER,
            switchOptions = listOf("100W 4-Port", "140W 3-Port"),
            connectivityOptions = listOf("US/VN Plug", "EU Plug"),
        ),
        ProductItem(
            id = "p10",
            name = "Smart Conference Speakerphone",
            subtitle = "360° omnidirectional conference audio for 12-person rooms",
            sku = "ELE-SPK-007",
            barcode = "893601245550",
            category = "Electronics",
            priceVnd = 3_750_000L,
            priceNote = "Partner Spec",
            stockQty = 19,
            visualType = ProductVisualType.SPEAKERPHONE,
            switchOptions = listOf("Single Unit", "Daisy-Chain Pair"),
            connectivityOptions = listOf("BT + USB-C", "PoE Conference"),
        ),
    )

    val initialCart = listOf(
        CartItem(products[0], quantity = 2, selectedVariant = "Tactile Brown • Slate Black"),
        CartItem(products[1], quantity = 1, selectedVariant = "Standard Tilt"),
    )

    val sampleOrders = listOf(
        SalesOrderItem("SO-2026-0148", "Công ty CP Công nghệ Biển Đông", 5, 14_250_000L, "Confirmed", "Today, 08:45"),
        SalesOrderItem("SO-2026-0147", "Tập đoàn Vận tải Nam Việt", 12, 38_400_000L, "Quotation Sent", "Yesterday"),
        SalesOrderItem("SO-2026-0144", "Saigon Logistics Hub", 3, 7_850_000L, "Delivered", "30/11/2026"),
    )
}
