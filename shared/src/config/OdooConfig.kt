package com.example.seasalemobile.config

data class OdooServerConfig(
    val serverUrl: String,
    val database: String,
    val username: String,
    val password: String,
) {
    val normalizedServerUrl: String
        get() = serverUrl.trim().trimEnd('/')

    /**
     * Odoo 18+/20 mounts the web UI at `/odoo`, while JSON-RPC endpoints live at root (`/web/...`).
     */
    val apiBaseUrl: String
        get() = normalizedServerUrl.removeSuffix("/odoo").trimEnd('/')
}

object OdooConfig {
    const val SERVER_URL: String = "https://test.odoo20.seateklab.vn/odoo"
    const val DATABASE: String = "test"
    const val USERNAME: String = "admin"
    const val PASSWORD: String = "123456"

    val default: OdooServerConfig = OdooServerConfig(
        serverUrl = SERVER_URL,
        database = DATABASE,
        username = USERNAME,
        password = PASSWORD,
    )
}
