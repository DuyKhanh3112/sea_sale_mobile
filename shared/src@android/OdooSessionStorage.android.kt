package com.example.seasalemobile.network

import android.content.Context
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalContext

private const val PREFS_NAME = "sea_sale_odoo_session"
private const val KEY_SESSION_JSON = "saved_session_json"

private class AndroidOdooSessionStore(
    context: Context,
) : OdooSessionStore {
    private val prefs = context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    override fun loadSession(): SavedOdooSession? {
        val raw = prefs.getString(KEY_SESSION_JSON, null) ?: return null
        return SavedOdooSession.fromJsonString(raw)
    }

    override fun saveSession(session: SavedOdooSession) {
        prefs.edit().putString(KEY_SESSION_JSON, session.toJsonString()).apply()
    }

    override fun clearSession() {
        prefs.edit().remove(KEY_SESSION_JSON).apply()
    }
}

@Composable
actual fun rememberOdooSessionStore(): OdooSessionStore {
    val context = LocalContext.current.applicationContext
    return remember(context) { AndroidOdooSessionStore(context) }
}
