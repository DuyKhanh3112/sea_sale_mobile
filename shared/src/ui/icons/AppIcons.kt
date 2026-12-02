package com.example.seasalemobile.ui.icons

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.path
import androidx.compose.ui.unit.dp

object AppIcons {
    private fun icon(
        name: String,
        block: ImageVector.Builder.() -> Unit,
    ): ImageVector = ImageVector.Builder(
        name = name,
        defaultWidth = 24.dp,
        defaultHeight = 24.dp,
        viewportWidth = 24f,
        viewportHeight = 24f,
    ).apply(block).build()

    private fun ImageVector.Builder.strokePath(pathData: androidx.compose.ui.graphics.vector.PathBuilder.() -> Unit) {
        path(
            fill = null,
            stroke = SolidColor(Color.Black),
            strokeLineWidth = 1.9f,
            strokeLineCap = StrokeCap.Round,
            strokeLineJoin = StrokeJoin.Round,
            pathBuilder = pathData,
        )
    }

    private fun ImageVector.Builder.fillPath(pathData: androidx.compose.ui.graphics.vector.PathBuilder.() -> Unit) {
        path(
            fill = SolidColor(Color.Black),
            pathBuilder = pathData,
        )
    }

    val Lock: ImageVector by lazy {
        icon("Lock") {
            strokePath {
                moveTo(7f, 11f)
                horizontalLineTo(17f)
                arcTo(2f, 2f, 0f, false, true, 19f, 13f)
                verticalLineTo(19f)
                arcTo(2f, 2f, 0f, false, true, 17f, 21f)
                horizontalLineTo(7f)
                arcTo(2f, 2f, 0f, false, true, 5f, 19f)
                verticalLineTo(13f)
                arcTo(2f, 2f, 0f, false, true, 7f, 11f)
                close()
                moveTo(8f, 11f)
                verticalLineTo(7f)
                arcTo(4f, 4f, 0f, false, true, 16f, 7f)
                verticalLineTo(11f)
            }
        }
    }

    val Dns: ImageVector by lazy {
        icon("Dns") {
            strokePath {
                moveTo(4f, 5f)
                horizontalLineTo(20f)
                verticalLineTo(10f)
                horizontalLineTo(4f)
                close()
                moveTo(4f, 14f)
                horizontalLineTo(20f)
                verticalLineTo(19f)
                horizontalLineTo(4f)
                close()
                moveTo(7.5f, 7.5f)
                horizontalLineTo(7.6f)
                moveTo(7.5f, 16.5f)
                horizontalLineTo(7.6f)
            }
        }
    }

    val Database: ImageVector by lazy {
        icon("Database") {
            strokePath {
                moveTo(5f, 6f)
                arcTo(7f, 2.5f, 0f, true, false, 19f, 6f)
                arcTo(7f, 2.5f, 0f, true, false, 5f, 6f)
                close()
                moveTo(5f, 6f)
                verticalLineTo(18f)
                arcTo(7f, 2.5f, 0f, false, false, 19f, 18f)
                verticalLineTo(6f)
                moveTo(5f, 12f)
                arcTo(7f, 2.5f, 0f, false, false, 19f, 12f)
            }
        }
    }

    val AccountCircle: ImageVector by lazy {
        icon("AccountCircle") {
            strokePath {
                moveTo(12f, 21f)
                arcTo(9f, 9f, 0f, true, false, 12f, 3f)
                arcTo(9f, 9f, 0f, true, false, 12f, 21f)
                close()
                moveTo(12f, 12f)
                arcTo(3f, 3f, 0f, true, false, 12f, 6f)
                arcTo(3f, 3f, 0f, true, false, 12f, 12f)
                close()
                moveTo(7f, 18.5f)
                curveTo(8.3f, 16.4f, 10f, 15.5f, 12f, 15.5f)
                curveTo(14f, 15.5f, 15.7f, 16.4f, 17f, 18.5f)
            }
        }
    }

    val Key: ImageVector by lazy {
        icon("Key") {
            strokePath {
                moveTo(7.5f, 15f)
                arcTo(3.5f, 3.5f, 0f, true, false, 7.5f, 8f)
                arcTo(3.5f, 3.5f, 0f, true, false, 7.5f, 15f)
                close()
                moveTo(11f, 11.5f)
                horizontalLineTo(20f)
                verticalLineTo(14.5f)
                moveTo(17f, 11.5f)
                verticalLineTo(14f)
            }
        }
    }

    val Visibility: ImageVector by lazy {
        icon("Visibility") {
            strokePath {
                moveTo(2f, 12f)
                curveTo(4.5f, 7.5f, 8f, 5.5f, 12f, 5.5f)
                curveTo(16f, 5.5f, 19.5f, 7.5f, 22f, 12f)
                curveTo(19.5f, 16.5f, 16f, 18.5f, 12f, 18.5f)
                curveTo(8f, 18.5f, 4.5f, 16.5f, 2f, 12f)
                close()
                moveTo(12f, 14.5f)
                arcTo(2.5f, 2.5f, 0f, true, false, 12f, 9.5f)
                arcTo(2.5f, 2.5f, 0f, true, false, 12f, 14.5f)
                close()
            }
        }
    }

    val VisibilityOff: ImageVector by lazy {
        icon("VisibilityOff") {
            strokePath {
                moveTo(3f, 3f)
                lineTo(21f, 21f)
                moveTo(10.6f, 10.6f)
                arcTo(2.5f, 2.5f, 0f, false, false, 13.4f, 13.4f)
                moveTo(5.3f, 7.4f)
                curveTo(3.9f, 8.6f, 2.8f, 10.2f, 2f, 12f)
                curveTo(4.5f, 16.5f, 8f, 18.5f, 12f, 18.5f)
                curveTo(14.1f, 18.5f, 16f, 17.9f, 17.7f, 16.8f)
                moveTo(9.5f, 5.9f)
                curveTo(10.3f, 5.6f, 11.1f, 5.5f, 12f, 5.5f)
                curveTo(16f, 5.5f, 19.5f, 7.5f, 22f, 12f)
                curveTo(21.3f, 13.3f, 20.5f, 14.4f, 19.6f, 15.3f)
            }
        }
    }

    val ArrowForward: ImageVector by lazy {
        icon("ArrowForward") {
            strokePath {
                moveTo(5f, 12f)
                horizontalLineTo(19f)
                moveTo(13f, 6f)
                lineTo(19f, 12f)
                lineTo(13f, 18f)
            }
        }
    }

    val ArrowBack: ImageVector by lazy {
        icon("ArrowBack") {
            strokePath {
                moveTo(15f, 5f)
                lineTo(8f, 12f)
                lineTo(15f, 19f)
            }
        }
    }

    val ChevronRight: ImageVector by lazy {
        icon("ChevronRight") {
            strokePath {
                moveTo(9f, 6f)
                lineTo(15f, 12f)
                lineTo(9f, 18f)
            }
        }
    }

    val Tune: ImageVector by lazy {
        icon("Tune") {
            strokePath {
                moveTo(4f, 7f)
                horizontalLineTo(20f)
                moveTo(4f, 17f)
                horizontalLineTo(20f)
                moveTo(9f, 4f)
                verticalLineTo(10f)
                moveTo(15f, 14f)
                verticalLineTo(20f)
            }
        }
    }

    val VerifiedUser: ImageVector by lazy {
        icon("VerifiedUser") {
            strokePath {
                moveTo(12f, 3f)
                lineTo(19f, 6f)
                verticalLineTo(12f)
                curveTo(19f, 16.5f, 16f, 19.8f, 12f, 21f)
                curveTo(8f, 19.8f, 5f, 16.5f, 5f, 12f)
                verticalLineTo(6f)
                close()
                moveTo(9f, 12f)
                lineTo(11f, 14f)
                lineTo(15.5f, 9.5f)
            }
        }
    }

    val Sync: ImageVector by lazy {
        icon("Sync") {
            strokePath {
                moveTo(20f, 11f)
                arcTo(8f, 8f, 0f, false, false, 6f, 6.5f)
                moveTo(6f, 3.5f)
                verticalLineTo(7f)
                horizontalLineTo(9.5f)
                moveTo(4f, 13f)
                arcTo(8f, 8f, 0f, false, false, 18f, 17.5f)
                moveTo(18f, 20.5f)
                verticalLineTo(17f)
                horizontalLineTo(14.5f)
            }
        }
    }

    val Notifications: ImageVector by lazy {
        icon("Notifications") {
            strokePath {
                moveTo(18f, 16f)
                verticalLineTo(10f)
                arcTo(6f, 6f, 0f, false, false, 6f, 10f)
                verticalLineTo(16f)
                lineTo(4f, 18f)
                horizontalLineTo(20f)
                close()
                moveTo(10f, 19.5f)
                arcTo(2f, 2f, 0f, false, false, 14f, 19.5f)
            }
        }
    }

    val Search: ImageVector by lazy {
        icon("Search") {
            strokePath {
                moveTo(11f, 18f)
                arcTo(7f, 7f, 0f, true, false, 11f, 4f)
                arcTo(7f, 7f, 0f, true, false, 11f, 18f)
                close()
                moveTo(16.2f, 16.2f)
                lineTo(20.5f, 20.5f)
            }
        }
    }

    val Barcode: ImageVector by lazy {
        icon("Barcode") {
            strokePath {
                moveTo(4f, 7f)
                verticalLineTo(5f)
                horizontalLineTo(7f)
                moveTo(17f, 5f)
                horizontalLineTo(20f)
                verticalLineTo(7f)
                moveTo(4f, 17f)
                verticalLineTo(19f)
                horizontalLineTo(7f)
                moveTo(17f, 19f)
                horizontalLineTo(20f)
                verticalLineTo(17f)
                moveTo(7f, 9f)
                verticalLineTo(15f)
                moveTo(10.5f, 9f)
                verticalLineTo(15f)
                moveTo(13.5f, 9f)
                verticalLineTo(15f)
                moveTo(17f, 9f)
                verticalLineTo(15f)
            }
        }
    }

    val FavoriteFilled: ImageVector by lazy {
        icon("FavoriteFilled") {
            fillPath {
                moveTo(12f, 20.5f)
                lineTo(10.55f, 19.18f)
                curveTo(5.4f, 14.5f, 2f, 11.42f, 2f, 7.65f)
                curveTo(2f, 4.58f, 4.42f, 2.2f, 7.5f, 2.2f)
                curveTo(9.24f, 2.2f, 10.91f, 3.01f, 12f, 4.29f)
                curveTo(13.09f, 3.01f, 14.76f, 2.2f, 16.5f, 2.2f)
                curveTo(19.58f, 2.2f, 22f, 4.58f, 22f, 7.65f)
                curveTo(22f, 11.42f, 18.6f, 14.5f, 13.45f, 19.19f)
                close()
            }
        }
    }

    val FavoriteOutline: ImageVector by lazy {
        icon("FavoriteOutline") {
            strokePath {
                moveTo(12f, 20f)
                curveTo(6.5f, 15.2f, 3f, 12f, 3f, 8f)
                curveTo(3f, 5.2f, 5.2f, 3f, 8f, 3f)
                curveTo(9.7f, 3f, 11.2f, 3.9f, 12f, 5.1f)
                curveTo(12.8f, 3.9f, 14.3f, 3f, 16f, 3f)
                curveTo(18.8f, 3f, 21f, 5.2f, 21f, 8f)
                curveTo(21f, 12f, 17.5f, 15.2f, 12f, 20f)
                close()
            }
        }
    }

    val Add: ImageVector by lazy {
        icon("Add") {
            strokePath {
                moveTo(12f, 5f)
                verticalLineTo(19f)
                moveTo(5f, 12f)
                horizontalLineTo(19f)
            }
        }
    }

    val Remove: ImageVector by lazy {
        icon("Remove") {
            strokePath {
                moveTo(5f, 12f)
                horizontalLineTo(19f)
            }
        }
    }

    val Close: ImageVector by lazy {
        icon("Close") {
            strokePath {
                moveTo(6f, 6f)
                lineTo(18f, 18f)
                moveTo(18f, 6f)
                lineTo(6f, 18f)
            }
        }
    }

    val Check: ImageVector by lazy {
        icon("Check") {
            strokePath {
                moveTo(5f, 12.5f)
                lineTo(10f, 17.5f)
                lineTo(19f, 7f)
            }
        }
    }

    val ShoppingCart: ImageVector by lazy {
        icon("ShoppingCart") {
            strokePath {
                moveTo(3f, 4f)
                horizontalLineTo(6f)
                lineTo(8.5f, 15f)
                horizontalLineTo(18.5f)
                lineTo(20.5f, 8f)
                horizontalLineTo(7f)
                moveTo(9.5f, 19.5f)
                arcTo(1f, 1f, 0f, true, false, 9.5f, 17.5f)
                arcTo(1f, 1f, 0f, true, false, 9.5f, 19.5f)
                moveTo(17.5f, 19.5f)
                arcTo(1f, 1f, 0f, true, false, 17.5f, 17.5f)
                arcTo(1f, 1f, 0f, true, false, 17.5f, 19.5f)
            }
        }
    }

    val Home: ImageVector by lazy {
        icon("Home") {
            strokePath {
                moveTo(3f, 11f)
                lineTo(12f, 4f)
                lineTo(21f, 11f)
                verticalLineTo(20f)
                horizontalLineTo(15f)
                verticalLineTo(14f)
                horizontalLineTo(9f)
                verticalLineTo(20f)
                horizontalLineTo(3f)
                close()
            }
        }
    }

    val GridView: ImageVector by lazy {
        icon("GridView") {
            strokePath {
                moveTo(4f, 4f)
                horizontalLineTo(10f)
                verticalLineTo(10f)
                horizontalLineTo(4f)
                close()
                moveTo(14f, 4f)
                horizontalLineTo(20f)
                verticalLineTo(10f)
                horizontalLineTo(14f)
                close()
                moveTo(4f, 14f)
                horizontalLineTo(10f)
                verticalLineTo(20f)
                horizontalLineTo(4f)
                close()
                moveTo(14f, 14f)
                horizontalLineTo(20f)
                verticalLineTo(20f)
                horizontalLineTo(14f)
                close()
            }
        }
    }

    val ReceiptLong: ImageVector by lazy {
        icon("ReceiptLong") {
            strokePath {
                moveTo(6f, 3f)
                horizontalLineTo(18f)
                verticalLineTo(21f)
                lineTo(15f, 19.5f)
                lineTo(12f, 21f)
                lineTo(9f, 19.5f)
                lineTo(6f, 21f)
                close()
                moveTo(9f, 8f)
                horizontalLineTo(15f)
                moveTo(9f, 12f)
                horizontalLineTo(15f)
                moveTo(9f, 16f)
                horizontalLineTo(13f)
            }
        }
    }

    val Person: ImageVector by lazy {
        icon("Person") {
            strokePath {
                moveTo(12f, 11f)
                arcTo(3.5f, 3.5f, 0f, true, false, 12f, 4f)
                arcTo(3.5f, 3.5f, 0f, true, false, 12f, 11f)
                close()
                moveTo(5f, 20f)
                curveTo(5.5f, 16.5f, 8.3f, 14.5f, 12f, 14.5f)
                curveTo(15.7f, 14.5f, 18.5f, 16.5f, 19f, 20f)
            }
        }
    }

    val Category: ImageVector by lazy {
        icon("Category") {
            strokePath {
                moveTo(12f, 4f)
                lineTo(16f, 10f)
                horizontalLineTo(8f)
                close()
                moveTo(17f, 19f)
                arcTo(3f, 3f, 0f, true, false, 17f, 13f)
                arcTo(3f, 3f, 0f, true, false, 17f, 19f)
                close()
                moveTo(4f, 13.5f)
                horizontalLineTo(9.5f)
                verticalLineTo(19f)
                horizontalLineTo(4f)
                close()
            }
        }
    }

    val Inventory: ImageVector by lazy {
        icon("Inventory") {
            strokePath {
                moveTo(4f, 7f)
                lineTo(12f, 3f)
                lineTo(20f, 7f)
                verticalLineTo(17f)
                lineTo(12f, 21f)
                lineTo(4f, 17f)
                close()
                moveTo(4f, 7f)
                lineTo(12f, 11f)
                lineTo(20f, 7f)
                moveTo(12f, 11f)
                verticalLineTo(21f)
            }
        }
    }

    val RequestQuote: ImageVector by lazy {
        icon("RequestQuote") {
            strokePath {
                moveTo(6f, 3f)
                horizontalLineTo(14f)
                lineTo(18f, 7f)
                verticalLineTo(21f)
                horizontalLineTo(6f)
                close()
                moveTo(14f, 3f)
                verticalLineTo(7f)
                horizontalLineTo(18f)
                moveTo(9f, 12f)
                horizontalLineTo(15f)
                moveTo(9f, 16f)
                horizontalLineTo(13f)
            }
        }
    }

    val Share: ImageVector by lazy {
        icon("Share") {
            strokePath {
                moveTo(17f, 7f)
                arcTo(2f, 2f, 0f, true, false, 17f, 3f)
                arcTo(2f, 2f, 0f, true, false, 17f, 7f)
                moveTo(7f, 14f)
                arcTo(2f, 2f, 0f, true, false, 7f, 10f)
                arcTo(2f, 2f, 0f, true, false, 7f, 14f)
                moveTo(17f, 21f)
                arcTo(2f, 2f, 0f, true, false, 17f, 17f)
                arcTo(2f, 2f, 0f, true, false, 17f, 21f)
                moveTo(8.8f, 11f)
                lineTo(15.2f, 6f)
                moveTo(8.8f, 13f)
                lineTo(15.2f, 18f)
            }
        }
    }

    val Warehouse: ImageVector by lazy {
        icon("Warehouse") {
            strokePath {
                moveTo(3f, 9f)
                lineTo(12f, 4f)
                lineTo(21f, 9f)
                verticalLineTo(20f)
                horizontalLineTo(3f)
                close()
                moveTo(8f, 20f)
                verticalLineTo(13f)
                horizontalLineTo(16f)
                verticalLineTo(20f)
                moveTo(10f, 10f)
                horizontalLineTo(14f)
            }
        }
    }

    val Loyalty: ImageVector by lazy {
        icon("Loyalty") {
            strokePath {
                moveTo(3f, 11f)
                verticalLineTo(4f)
                horizontalLineTo(10f)
                lineTo(20f, 14f)
                lineTo(13f, 21f)
                close()
                moveTo(7.5f, 7.5f)
                horizontalLineTo(7.6f)
            }
        }
    }

    val Block: ImageVector by lazy {
        icon("Block") {
            strokePath {
                moveTo(12f, 20f)
                arcTo(8f, 8f, 0f, true, false, 12f, 4f)
                arcTo(8f, 8f, 0f, true, false, 12f, 20f)
                close()
                moveTo(6.3f, 6.3f)
                lineTo(17.7f, 17.7f)
            }
        }
    }

    val Schedule: ImageVector by lazy {
        icon("Schedule") {
            strokePath {
                moveTo(12f, 20f)
                arcTo(8f, 8f, 0f, true, false, 12f, 4f)
                arcTo(8f, 8f, 0f, true, false, 12f, 20f)
                close()
                moveTo(12f, 8f)
                verticalLineTo(12.5f)
                lineTo(15f, 14f)
            }
        }
    }

    val Phone: ImageVector by lazy {
        icon("Phone") {
            strokePath {
                moveTo(6.6f, 4f)
                horizontalLineTo(9.4f)
                lineTo(10.6f, 8f)
                lineTo(8.5f, 9.6f)
                curveTo(9.8f, 12.2f, 11.8f, 14.2f, 14.4f, 15.5f)
                lineTo(16f, 13.4f)
                lineTo(20f, 14.6f)
                verticalLineTo(17.4f)
                curveTo(20f, 18.8f, 18.8f, 20f, 17.4f, 20f)
                curveTo(10.2f, 19.6f, 4.4f, 13.8f, 4f, 6.6f)
                curveTo(4f, 5.2f, 5.2f, 4f, 6.6f, 4f)
                close()
            }
        }
    }
}
