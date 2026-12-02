package com.example.seasalemobile.network

import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.toComposeImageBitmap
import org.jetbrains.skia.Image

actual fun decodeOdooImageBytes(bytes: ByteArray): ImageBitmap? {
    return Image.makeFromEncoded(bytes).toComposeImageBitmap()
}
