package com.example.seasalemobile.network

import androidx.compose.runtime.Composable
import com.example.seasalemobile.config.OdooServerConfig
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.put

data class SavedOdooSession(
    val uid: Int,
    val sessionId: String,
    val serverUrl: String,
    val database: String,
    val username: String,
    val name: String,
    val partnerId: Int? = null,
    val companyId: Int? = null,
    val serverVersion: String = "20.0",
    val lang: String? = null,
    val tz: String? = null,
) {
    fun toOdooSession(): OdooSession = OdooSession(
        uid = uid,
        db = database,
        username = username,
        name = name,
        partnerId = partnerId,
        companyId = companyId,
        serverVersion = serverVersion,
        lang = lang,
        tz = tz,
    )

    fun toServerConfig(): OdooServerConfig = OdooServerConfig(
        serverUrl = serverUrl,
        database = database,
        username = username,
        password = "",
    )

    fun toJsonString(): String = buildJsonObject {
        put("uid", uid)
        put("session_id", sessionId)
        put("server_url", serverUrl)
        put("database", database)
        put("username", username)
        put("name", name)
        partnerId?.let { put("partner_id", it) }
        companyId?.let { put("company_id", it) }
        put("server_version", serverVersion)
        lang?.let { put("lang", it) }
        tz?.let { put("tz", it) }
    }.toString()

    companion object {
        fun fromJsonString(raw: String): SavedOdooSession? {
            if (raw.isBlank()) return null
            return try {
                val obj = Json.parseToJsonElement(raw).jsonObject
                val uid = obj.odooInt("uid", default = -1)
                val sessionId = obj.odooString("session_id").orEmpty()
                val serverUrl = obj.odooString("server_url").orEmpty()
                val database = obj.odooString("database").orEmpty()
                val username = obj.odooString("username").orEmpty()
                if (uid <= 0 || sessionId.isBlank() || serverUrl.isBlank() || database.isBlank()) {
                    return null
                }
                SavedOdooSession(
                    uid = uid,
                    sessionId = sessionId,
                    serverUrl = serverUrl,
                    database = database,
                    username = username,
                    name = obj.odooString("name") ?: username,
                    partnerId = obj.odooInt("partner_id", default = -1).takeIf { it > 0 },
                    companyId = obj.odooInt("company_id", default = -1).takeIf { it > 0 },
                    serverVersion = obj.odooString("server_version") ?: "20.0",
                    lang = obj.odooString("lang"),
                    tz = obj.odooString("tz"),
                )
            } catch (_: Throwable) {
                null
            }
        }
    }
}

interface OdooSessionStore {
    fun loadSession(): SavedOdooSession?
    fun saveSession(session: SavedOdooSession)
    fun clearSession()
}

class InMemoryOdooSessionStore(
    initial: SavedOdooSession? = null,
) : OdooSessionStore {
    private var current: SavedOdooSession? = initial

    override fun loadSession(): SavedOdooSession? = current

    override fun saveSession(session: SavedOdooSession) {
        current = session
    }

    override fun clearSession() {
        current = null
    }
}

@Composable
expect fun rememberOdooSessionStore(): OdooSessionStore
