package com.example.seasalemobile.network

import androidx.compose.ui.graphics.ImageBitmap
import kotlin.io.encoding.Base64
import kotlin.io.encoding.ExperimentalEncodingApi

expect fun decodeOdooImageBytes(bytes: ByteArray): ImageBitmap?

@OptIn(ExperimentalEncodingApi::class)
fun decodeOdooBase64Image(base64: String?): ImageBitmap? {
    if (base64.isNullOrBlank()) return null
    return try {
        val cleaned = base64
            .substringAfter("base64,", base64)
            .filterNot { it.isWhitespace() }
        if (cleaned.isEmpty()) return null
        val bytes = Base64.decode(cleaned)
        decodeOdooImageBytes(bytes)
    } catch (_: Throwable) {
        null
    }
}
