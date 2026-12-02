package com.example.seasalemobile.network

import com.example.seasalemobile.config.OdooConfig
import com.example.seasalemobile.config.OdooServerConfig
import io.ktor.client.HttpClient
import io.ktor.client.request.post
import io.ktor.client.request.setBody
import io.ktor.client.statement.bodyAsText
import io.ktor.http.ContentType
import io.ktor.http.Cookie
import io.ktor.http.Url
import io.ktor.http.contentType
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonArray
import kotlinx.serialization.json.JsonElement
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.buildJsonArray
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.intOrNull
import kotlinx.serialization.json.jsonArray
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive
import kotlinx.serialization.json.put
import kotlin.coroutines.cancellation.CancellationException

class OdooException(
    override val message: String,
    val code: Int? = null,
    val debugInfo: String? = null,
    val isSessionExpired: Boolean = false,
) : Exception(message)

data class OdooVersionInfo(
    val serverVersion: String,
    val serverSerie: String,
)

data class OdooSession(
    val uid: Int,
    val db: String,
    val username: String,
    val name: String,
    val partnerId: Int?,
    val companyId: Int?,
    val serverVersion: String,
    val lang: String?,
    val tz: String?,
)

class OdooClient(
    initialConfig: OdooServerConfig = OdooConfig.default,
) {
    private val json = Json {
        ignoreUnknownKeys = true
        isLenient = true
        encodeDefaults = true
    }

    private val cookieStorage = ClearableCookieStorage()
    private val httpClient: HttpClient = createOdooHttpClient(json, cookieStorage)

    var config: OdooServerConfig = initialConfig
        private set

    var session: OdooSession? = null
        private set

    var onSessionExpired: (() -> Unit)? = null

    private var requestCounter: Int = 1

    fun updateConfig(newConfig: OdooServerConfig) {
        if (config != newConfig) {
            config = newConfig
            session = null
        }
    }

    suspend fun getVersionInfo(): Result<OdooVersionInfo> =
        callJsonRpc("/web/webclient/version_info", JsonObject(emptyMap())).mapCatching { element ->
            val obj = element.jsonObject
            OdooVersionInfo(
                serverVersion = obj.odooString("server_version") ?: "unknown",
                serverSerie = obj.odooString("server_serie") ?: "unknown",
            )
        }

    suspend fun authenticate(serverConfig: OdooServerConfig = config): Result<OdooSession> {
        updateConfig(serverConfig)
        cookieStorage.clear()
        val params = buildJsonObject {
            put("db", serverConfig.database)
            put("login", serverConfig.username)
            put("password", serverConfig.password)
        }
        return callJsonRpc("/web/session/authenticate", params).mapCatching { element ->
            val obj = element.jsonObject
            val uid = obj.odooInt("uid", default = -1)
            if (uid <= 0) {
                throw OdooException("Đăng nhập thất bại: sai tài khoản hoặc mật khẩu.")
            }
            val parsed = parseSession(obj, fallbackUsername = serverConfig.username)
            session = parsed
            parsed
        }
    }

    suspend fun getSessionInfo(): Result<OdooSession> =
        callJsonRpc("/web/session/get_session_info", JsonObject(emptyMap())).mapCatching { element ->
            val obj = element.jsonObject
            val uid = obj.odooInt("uid", default = -1)
            if (uid <= 0) {
                throw OdooException("Phiên đăng nhập chưa hợp lệ.", isSessionExpired = true)
            }
            val parsed = parseSession(obj, fallbackUsername = config.username)
            session = parsed
            parsed
        }

    /**
     * Restores a previously saved session cookie & verifies its [SavedOdooSession.uid]
     * against Odoo's `/web/session/get_session_info`.
     */
    suspend fun restoreSession(saved: SavedOdooSession): Result<OdooSession> {
        if (saved.uid <= 0 || saved.sessionId.isBlank()) {
            return Result.failure(
                OdooException("Không tìm thấy UID hoặc session hợp lệ.", isSessionExpired = true),
            )
        }
        updateConfig(saved.toServerConfig())
        cookieStorage.clear()

        val rootUrl = Url("${config.apiBaseUrl}/")
        cookieStorage.addCookie(
            rootUrl,
            Cookie(
                name = "session_id",
                value = saved.sessionId,
                domain = rootUrl.host,
                path = "/",
                httpOnly = true,
                secure = rootUrl.protocol.name == "https",
            ),
        )

        val remoteResult = getSessionInfo()
        return remoteResult.fold(
            onSuccess = { remoteSession ->
                if (remoteSession.uid != saved.uid) {
                    session = null
                    cookieStorage.clear()
                    Result.failure(
                        OdooException(
                            "Phiên đăng nhập không khớp UID (${remoteSession.uid} != ${saved.uid}).",
                            isSessionExpired = true,
                        ),
                    )
                } else {
                    Result.success(remoteSession)
                }
            },
            onFailure = { err ->
                session = null
                if ((err as? OdooException)?.isSessionExpired == true) {
                    cookieStorage.clear()
                }
                Result.failure(err)
            },
        )
    }

    suspend fun exportSavedSession(): SavedOdooSession? {
        val current = session ?: return null
        if (current.uid <= 0) return null
        val rootUrl = Url("${config.apiBaseUrl}/")
        val sessionCookie = cookieStorage.get(rootUrl)
            .firstOrNull { it.name == "session_id" }
            ?.value
            ?.takeIf { it.isNotBlank() }
            ?: return null
        return SavedOdooSession(
            uid = current.uid,
            sessionId = sessionCookie,
            serverUrl = config.serverUrl,
            database = current.db,
            username = current.username,
            name = current.name,
            partnerId = current.partnerId,
            companyId = current.companyId,
            serverVersion = current.serverVersion,
            lang = current.lang,
            tz = current.tz,
        )
    }

    suspend fun logout(): Result<Unit> {
        val result = callJsonRpc("/web/session/destroy", JsonObject(emptyMap())).map {}
        session = null
        cookieStorage.clear()
        return result
    }

    suspend fun ensureAuthenticated(): Result<OdooSession> {
        val current = session
        if (current != null && current.uid > 0) {
            return Result.success(current)
        }
        if (config.password.isBlank()) {
            return Result.failure(
                OdooException(
                    "Phiên đăng nhập đã hết hạn. Vui lòng đăng nhập lại.",
                    isSessionExpired = true,
                ),
            )
        }
        return authenticate(config)
    }

    suspend fun callKw(
        model: String,
        method: String,
        args: JsonArray = JsonArray(emptyList()),
        kwargs: JsonObject = JsonObject(emptyMap()),
        includeUserContext: Boolean = true,
    ): Result<JsonElement> {
        val authResult = ensureAuthenticated()
        if (authResult.isFailure) {
            val err = authResult.exceptionOrNull() as? OdooException
            if (err?.isSessionExpired == true) {
                onSessionExpired?.invoke()
            }
            return Result.failure(authResult.exceptionOrNull()!!)
        }

        val effectiveKwargs = buildJsonObject {
            kwargs.forEach { (k, v) -> put(k, v) }
            if (includeUserContext && "context" !in kwargs) {
                val activeSession = session
                if (activeSession != null) {
                    put(
                        "context",
                        buildJsonObject {
                            activeSession.lang?.let { put("lang", it) }
                            activeSession.tz?.let { put("tz", it) }
                            put("uid", activeSession.uid)
                        },
                    )
                }
            }
        }

        val params = buildJsonObject {
            put("model", model)
            put("method", method)
            put("args", args)
            put("kwargs", effectiveKwargs)
        }

        val path = "/web/dataset/call_kw/$model/$method"
        val firstAttempt = callJsonRpc(path, params)
        val firstError = firstAttempt.exceptionOrNull() as? OdooException
        if (firstError != null && firstError.isSessionExpired) {
            session = null
            cookieStorage.clear()
            if (config.password.isBlank()) {
                onSessionExpired?.invoke()
                return firstAttempt
            }
            val reAuth = authenticate(config)
            if (reAuth.isFailure) {
                return Result.failure(reAuth.exceptionOrNull()!!)
            }
            return callJsonRpc(path, params)
        }
        return firstAttempt
    }

    suspend fun searchRead(
        model: String,
        domain: JsonArray = JsonArray(emptyList()),
        fields: List<String> = emptyList(),
        offset: Int = 0,
        limit: Int = 40,
        order: String? = null,
    ): Result<List<JsonObject>> {
        val kwargs = buildJsonObject {
            put("domain", domain)
            if (fields.isNotEmpty()) {
                put("fields", buildJsonArray { fields.forEach { add(JsonPrimitive(it)) } })
            }
            put("offset", offset)
            put("limit", limit)
            if (!order.isNullOrBlank()) {
                put("order", order)
            }
        }
        return callKw(model = model, method = "search_read", kwargs = kwargs).mapCatching { element ->
            element.jsonArray.map { it.jsonObject }
        }
    }

    suspend fun searchCount(
        model: String,
        domain: JsonArray = JsonArray(emptyList()),
    ): Result<Int> {
        val args = buildJsonArray { add(domain) }
        return callKw(model = model, method = "search_count", args = args).mapCatching { element ->
            element.jsonPrimitive.intOrNull ?: 0
        }
    }

    suspend fun read(
        model: String,
        ids: List<Int>,
        fields: List<String> = emptyList(),
    ): Result<List<JsonObject>> {
        val args = buildJsonArray {
            add(buildJsonArray { ids.forEach { add(JsonPrimitive(it)) } })
        }
        val kwargs = buildJsonObject {
            if (fields.isNotEmpty()) {
                put("fields", buildJsonArray { fields.forEach { add(JsonPrimitive(it)) } })
            }
        }
        return callKw(model = model, method = "read", args = args, kwargs = kwargs).mapCatching { element ->
            element.jsonArray.map { it.jsonObject }
        }
    }

    suspend fun create(
        model: String,
        values: JsonObject,
    ): Result<Int> {
        val args = buildJsonArray { add(values) }
        return callKw(model = model, method = "create", args = args).mapCatching { element ->
            when (element) {
                is JsonArray -> element.firstOrNull()?.jsonPrimitive?.intOrNull
                    ?: throw OdooException("Không đọc được ID bản ghi vừa tạo.")
                else -> element.jsonPrimitive.intOrNull
                    ?: throw OdooException("Không đọc được ID bản ghi vừa tạo.")
            }
        }
    }

    suspend fun write(
        model: String,
        ids: List<Int>,
        values: JsonObject,
    ): Result<Boolean> {
        val args = buildJsonArray {
            add(buildJsonArray { ids.forEach { add(JsonPrimitive(it)) } })
            add(values)
        }
        return callKw(model = model, method = "write", args = args).mapCatching { element ->
            element.jsonPrimitive.content.toBooleanStrictOrNull() ?: true
        }
    }

    suspend fun unlink(
        model: String,
        ids: List<Int>,
    ): Result<Boolean> {
        val args = buildJsonArray {
            add(buildJsonArray { ids.forEach { add(JsonPrimitive(it)) } })
        }
        return callKw(model = model, method = "unlink", args = args).mapCatching { element ->
            element.jsonPrimitive.content.toBooleanStrictOrNull() ?: true
        }
    }

    suspend fun callJsonRpc(
        path: String,
        params: JsonObject,
    ): Result<JsonElement> {
        val cleanPath = if (path.startsWith("/")) path else "/$path"
        val url = "${config.apiBaseUrl}$cleanPath"
        val rpcId = requestCounter++
        val payload = buildJsonObject {
            put("jsonrpc", "2.0")
            put("method", "call")
            put("params", params)
            put("id", rpcId)
        }

        return try {
            val response = httpClient.post(url) {
                contentType(ContentType.Application.Json)
                setBody(payload.toString())
            }
            val rawText = response.bodyAsText()
            if (response.status.value !in 200..299) {
                return Result.failure(
                    OdooException(
                        message = "HTTP ${response.status.value}: ${response.status.description}",
                        code = response.status.value,
                        debugInfo = rawText.take(500),
                        isSessionExpired = response.status.value == 401 || response.status.value == 403,
                    ),
                )
            }

            val root = json.parseToJsonElement(rawText).jsonObject
            val errorObj = root["error"] as? JsonObject
            if (errorObj != null) {
                val dataObj = errorObj["data"] as? JsonObject
                val code = errorObj.odooInt("code", default = -1).takeIf { it >= 0 }
                val dataMsg = dataObj?.odooString("message")
                val topMsg = errorObj.odooString("message") ?: "Odoo JSON-RPC Error"
                val exceptionName = dataObj?.odooString("name").orEmpty()
                val debug = dataObj?.odooString("debug")
                val expired = code == 100 ||
                    exceptionName.contains("SessionExpiredException", ignoreCase = true) ||
                    topMsg.contains("Session expired", ignoreCase = true)

                return Result.failure(
                    OdooException(
                        message = dataMsg ?: topMsg,
                        code = code,
                        debugInfo = debug,
                        isSessionExpired = expired,
                    ),
                )
            }

            val resultElement = root["result"]
                ?: return Result.failure(OdooException("Odoo trả về thiếu trường 'result'."))
            Result.success(resultElement)
        } catch (ce: CancellationException) {
            throw ce
        } catch (t: Throwable) {
            Result.failure(
                OdooException(
                    message = t.message ?: "Lỗi kết nối tới server Odoo (${config.apiBaseUrl})",
                ),
            )
        }
    }

    private fun parseSession(
        obj: JsonObject,
        fallbackUsername: String,
    ): OdooSession {
        val userContext = obj["user_context"] as? JsonObject
        val partnerId = obj.odooInt("partner_id", default = -1).takeIf { it > 0 }
        val userCompanies = obj["user_companies"] as? JsonObject
        val companyId = userCompanies?.odooInt("current_company", default = -1)?.takeIf { it > 0 }

        return OdooSession(
            uid = obj.odooInt("uid", default = 0),
            db = obj.odooString("db") ?: config.database,
            username = obj.odooString("username") ?: fallbackUsername,
            name = obj.odooString("name") ?: fallbackUsername,
            partnerId = partnerId,
            companyId = companyId,
            serverVersion = obj.odooString("server_version") ?: "20.0",
            lang = userContext?.odooString("lang"),
            tz = userContext?.odooString("tz"),
        )
    }

    fun close() {
        httpClient.close()
    }
}
