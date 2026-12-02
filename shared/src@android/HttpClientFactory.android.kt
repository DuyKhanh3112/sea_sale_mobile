package com.example.seasalemobile.network

import io.ktor.client.HttpClient
import io.ktor.client.engine.okhttp.OkHttp
import io.ktor.client.plugins.cookies.CookiesStorage
import kotlinx.serialization.json.Json

actual fun createOdooHttpClient(
    json: Json,
    cookieStorage: CookiesStorage,
): HttpClient = HttpClient(OkHttp) {
    configureOdooDefaults(json, cookieStorage)
}
