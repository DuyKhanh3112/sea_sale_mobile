package com.example.seasalemobile.network

import io.ktor.client.HttpClient
import io.ktor.client.HttpClientConfig
import io.ktor.client.plugins.HttpTimeout
import io.ktor.client.plugins.contentnegotiation.ContentNegotiation
import io.ktor.client.plugins.cookies.AcceptAllCookiesStorage
import io.ktor.client.plugins.cookies.CookiesStorage
import io.ktor.client.plugins.cookies.HttpCookies
import io.ktor.http.Cookie
import io.ktor.http.Url
import io.ktor.serialization.kotlinx.json.json
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.serialization.json.Json

class ClearableCookieStorage : CookiesStorage {
    private val mutex = Mutex()
    private var delegate = AcceptAllCookiesStorage()

    override suspend fun get(requestUrl: Url): List<Cookie> = mutex.withLock {
        delegate.get(requestUrl)
    }

    override suspend fun addCookie(requestUrl: Url, cookie: Cookie) = mutex.withLock {
        delegate.addCookie(requestUrl, cookie)
    }

    suspend fun clear() = mutex.withLock {
        delegate.close()
        delegate = AcceptAllCookiesStorage()
    }

    override fun close() {
        delegate.close()
    }
}

expect fun createOdooHttpClient(
    json: Json,
    cookieStorage: CookiesStorage = ClearableCookieStorage(),
): HttpClient

internal fun HttpClientConfig<*>.configureOdooDefaults(
    json: Json,
    cookieStorage: CookiesStorage,
) {
    install(ContentNegotiation) {
        json(json)
    }
    install(HttpCookies) {
        storage = cookieStorage
    }
    install(HttpTimeout) {
        connectTimeoutMillis = 15_000
        requestTimeoutMillis = 30_000
        socketTimeoutMillis = 30_000
    }
}
