package com.example.seasalemobile.network

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import platform.Foundation.NSUserDefaults

private const val KEY_SESSION_JSON = "sea_sale_odoo_session_json"

private class IosOdooSessionStore : OdooSessionStore {
    private val defaults = NSUserDefaults.standardUserDefaults

    override fun loadSession(): SavedOdooSession? {
        val raw = defaults.stringForKey(KEY_SESSION_JSON) ?: return null
        return SavedOdooSession.fromJsonString(raw)
    }

    override fun saveSession(session: SavedOdooSession) {
        defaults.setObject(session.toJsonString(), forKey = KEY_SESSION_JSON)
    }

    override fun clearSession() {
        defaults.removeObjectForKey(KEY_SESSION_JSON)
    }
}

@Composable
actual fun rememberOdooSessionStore(): OdooSessionStore = remember {
    IosOdooSessionStore()
}
