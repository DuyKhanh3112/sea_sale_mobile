package com.example.seasalemobile.network

import kotlinx.serialization.json.JsonArray
import kotlinx.serialization.json.JsonElement
import kotlinx.serialization.json.JsonNull
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.booleanOrNull
import kotlinx.serialization.json.buildJsonArray
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.doubleOrNull
import kotlinx.serialization.json.intOrNull
import kotlinx.serialization.json.jsonPrimitive

data class OdooMany2OneValue(
    val id: Int,
    val displayName: String,
)

/**
 * Odoo JSON-RPC encodes unset/False values as `false` instead of `null`.
 * These helpers safely extract typed values from Odoo record JsonObjects.
 */
fun JsonObject.odooString(key: String): String? {
    val el = this[key] ?: return null
    if (el is JsonNull) return null
    val prim = el as? JsonPrimitive ?: return null
    if (prim.booleanOrNull == false) return null
    return prim.content
}

fun JsonObject.odooInt(key: String, default: Int = 0): Int {
    val el = this[key] ?: return default
    if (el is JsonNull) return default
    val prim = el as? JsonPrimitive ?: return default
    if (prim.booleanOrNull == false) return default
    return prim.intOrNull ?: prim.doubleOrNull?.toInt() ?: default
}

fun JsonObject.odooDouble(key: String, default: Double = 0.0): Double {
    val el = this[key] ?: return default
    if (el is JsonNull) return default
    val prim = el as? JsonPrimitive ?: return default
    if (prim.booleanOrNull == false) return default
    return prim.doubleOrNull ?: default
}

fun JsonObject.odooBool(key: String, default: Boolean = false): Boolean {
    val el = this[key] ?: return default
    if (el is JsonNull) return default
    val prim = el as? JsonPrimitive ?: return default
    return prim.booleanOrNull ?: default
}

fun JsonObject.odooMany2One(key: String): OdooMany2OneValue? {
    val el = this[key] ?: return null
    if (el is JsonNull) return null
    if (el is JsonPrimitive && el.booleanOrNull == false) return null
    if (el is JsonArray && el.size >= 2) {
        val id = el[0].jsonPrimitive.intOrNull ?: return null
        val name = el[1].jsonPrimitive.content
        return OdooMany2OneValue(id = id, displayName = name)
    }
    if (el is JsonObject) {
        val id = el.odooInt("id", -1)
        val name = el.odooString("display_name") ?: el.odooString("name") ?: return null
        if (id >= 0) return OdooMany2OneValue(id = id, displayName = name)
    }
    return null
}

/**
 * Extracts base64 image payloads from Odoo 20 binary fields (`{"content": "..."}` or raw string).
 * Returns null when Odoo returns `false` or empty.
 */
fun JsonObject.odooImageBase64(key: String): String? {
    val el = this[key] ?: return null
    if (el is JsonNull) return null
    if (el is JsonPrimitive) {
        if (el.booleanOrNull == false) return null
        return el.content.takeIf { it.isNotBlank() && it != "false" }
    }
    if (el is JsonObject) {
        return el.odooString("content")?.takeIf { it.isNotBlank() }
    }
    return null
}

/**
 * Helper to construct a single Odoo domain leaf: `[field, operator, value]`.
 */
fun odooCriterion(field: String, operator: String, value: Any?): JsonArray = buildJsonArray {
    add(JsonPrimitive(field))
    add(JsonPrimitive(operator))
    add(value.toOdooJsonElement())
}

/**
 * Helper to construct an Odoo domain array from criteria or logical operators ("|", "&", "!").
 */
fun odooDomain(vararg items: Any): JsonArray = buildJsonArray {
    items.forEach { item ->
        when (item) {
            is String -> add(JsonPrimitive(item))
            is JsonArray -> add(item)
            is JsonElement -> add(item)
            else -> add(item.toOdooJsonElement())
        }
    }
}

fun odooFields(vararg fields: String): JsonArray = buildJsonArray {
    fields.forEach { add(JsonPrimitive(it)) }
}

fun odooValues(vararg pairs: Pair<String, Any?>): JsonObject = buildJsonObject {
    pairs.forEach { (key, value) ->
        put(key, value.toOdooJsonElement())
    }
}

fun Any?.toOdooJsonElement(): JsonElement = when (this) {
    null -> JsonNull
    is JsonElement -> this
    is Boolean -> JsonPrimitive(this)
    is Number -> JsonPrimitive(this)
    is String -> JsonPrimitive(this)
    is List<*> -> buildJsonArray { forEach { add(it.toOdooJsonElement()) } }
    is Map<*, *> -> buildJsonObject {
        forEach { (k, v) -> if (k != null) put(k.toString(), v.toOdooJsonElement()) }
    }
    else -> JsonPrimitive(toString())
}

private val HTML_STYLE_SCRIPT_REGEX = Regex(
    "<(script|style)[^>]*>[\\s\\S]*?</\\1>",
    RegexOption.IGNORE_CASE,
)
private val HTML_COMMENT_REGEX = Regex("<!--[\\s\\S]*?-->")
private val HTML_LINE_BREAK_REGEX = Regex(
    "<br\\s*/?>|</(?:p|div|h[1-6]|tr|blockquote|ul|ol|section|article)>",
    RegexOption.IGNORE_CASE,
)
private val HTML_LIST_ITEM_REGEX = Regex("<li[^>]*>", RegexOption.IGNORE_CASE)
private val HTML_LIST_ITEM_CLOSE_REGEX = Regex("</li>", RegexOption.IGNORE_CASE)
private val HTML_CELL_REGEX = Regex("<t[dh][^>]*>", RegexOption.IGNORE_CASE)
private val HTML_TAG_REGEX = Regex("</?[a-zA-Z][^>]*>")
private val HTML_ENTITY_REGEX = Regex("&(#\\d+|#x[0-9a-fA-F]+|[a-zA-Z][a-zA-Z0-9]+);")

/**
 * Converts HTML fragments returned by Odoo (`description_sale`, `sale.order.note`, etc.)
 * into clean readable plain text across all KMP targets.
 */
fun String.odooHtmlToPlainText(): String {
    if (isBlank()) return ""
    val hasHtmlTags = HTML_TAG_REGEX.containsMatchIn(this)
    var text = this
        .replace(HTML_STYLE_SCRIPT_REGEX, " ")
        .replace(HTML_COMMENT_REGEX, "")

    text = if (hasHtmlTags) {
        // Collapse source HTML indentation/newlines just like a browser before converting tags
        text.replace(Regex("[\\r\\n\\t]+"), " ")
            .replace(HTML_LIST_ITEM_REGEX, "\n• ")
            .replace(HTML_LIST_ITEM_CLOSE_REGEX, "")
            .replace(HTML_CELL_REGEX, " ")
            .replace(HTML_LINE_BREAK_REGEX, "\n")
            .replace(HTML_TAG_REGEX, "")
    } else {
        text.replace("\r\n", "\n").replace("\r", "\n")
    }

    text = HTML_ENTITY_REGEX.replace(text) { match ->
        decodeHtmlEntity(match.groupValues[1]) ?: match.value
    }

    // Handle double-encoded HTML only when the original string had no raw HTML tags
    if (!hasHtmlTags && HTML_TAG_REGEX.containsMatchIn(text)) {
        text = text
            .replace(HTML_LIST_ITEM_REGEX, "\n• ")
            .replace(HTML_LIST_ITEM_CLOSE_REGEX, "")
            .replace(HTML_CELL_REGEX, " ")
            .replace(HTML_LINE_BREAK_REGEX, "\n")
            .replace(HTML_TAG_REGEX, "")
    }

    return text
        .replace('\u00A0', ' ')
        .lineSequence()
        .map { line -> line.replace(Regex("[ \\t]+"), " ").trim() }
        .filter { it.isNotEmpty() }
        .joinToString("\n")
        .trim()
}

private fun decodeHtmlEntity(entity: String): String? {
    if (entity.startsWith("#x", ignoreCase = true)) {
        val cp = entity.substring(2).toIntOrNull(16) ?: return null
        return codePointToString(cp)
    }
    if (entity.startsWith("#")) {
        val cp = entity.substring(1).toIntOrNull(10) ?: return null
        return codePointToString(cp)
    }
    return when (entity) {
        "nbsp" -> " "
        "amp" -> "&"
        "lt" -> "<"
        "gt" -> ">"
        "quot" -> "\""
        "apos" -> "'"
        "lsquo", "rsquo" -> "'"
        "ldquo", "rdquo" -> "\""
        "ndash" -> "–"
        "mdash" -> "—"
        "bull" -> "•"
        "hellip" -> "…"
        "times" -> "×"
        "divide" -> "÷"
        "deg" -> "°"
        "plusmn" -> "±"
        "copy" -> "©"
        "reg" -> "®"
        "trade" -> "™"
        "euro" -> "€"
        "agrave" -> "à"
        "aacute" -> "á"
        "acirc" -> "â"
        "atilde" -> "ã"
        "egrave" -> "è"
        "eacute" -> "é"
        "ecirc" -> "ê"
        "igrave" -> "ì"
        "iacute" -> "í"
        "ograve" -> "ò"
        "oacute" -> "ó"
        "ocirc" -> "ô"
        "otilde" -> "õ"
        "ugrave" -> "ù"
        "uacute" -> "ú"
        "yacute" -> "ý"
        "Agrave" -> "À"
        "Aacute" -> "Á"
        "Acirc" -> "Â"
        "Atilde" -> "Ã"
        "Egrave" -> "È"
        "Eacute" -> "É"
        "Ecirc" -> "Ê"
        "Igrave" -> "Ì"
        "Iacute" -> "Í"
        "Ograve" -> "Ò"
        "Oacute" -> "Ó"
        "Ocirc" -> "Ô"
        "Otilde" -> "Õ"
        "Ugrave" -> "Ù"
        "Uacute" -> "Ú"
        "Yacute" -> "Ý"
        else -> null
    }
}

private fun codePointToString(cp: Int): String? {
    if (cp <= 0 || cp > 0x10FFFF) return null
    return if (cp <= 0xFFFF) {
        cp.toChar().toString()
    } else {
        val offset = cp - 0x10000
        val high = (0xD800 + (offset shr 10)).toChar()
        val low = (0xDC00 + (offset and 0x3FF)).toChar()
        charArrayOf(high, low).concatToString()
    }
}
