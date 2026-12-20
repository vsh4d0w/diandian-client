package com.diandian.bookkeeping.core.network.auth

import com.diandian.bookkeeping.core.network.config.ServerConfigStore
import com.diandian.bookkeeping.core.network.di.RefreshOkHttpClient
import com.diandian.bookkeeping.core.network.model.ApiResponse
import com.diandian.bookkeeping.core.network.model.AuthResponse
import com.diandian.bookkeeping.core.network.model.RefreshRequest
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import javax.inject.Inject
import javax.inject.Singleton

/**
 * 401 自动刷新：由 OkHttp Authenticator 在收到 401 时同步调用。
 *
 * 使用独立的 [OkHttpClient]（@RefreshOkHttpClient）直连 /api/auth/refresh，
 * 而不是复用 Retrofit 的 AuthApi——后者挂在主 client 上，会再次进入 Authenticator 造成递归。
 */
@Singleton
class TokenRefresher @Inject constructor(
    @RefreshOkHttpClient private val refreshClient: OkHttpClient,
    private val tokenProvider: TokenProvider,
    private val serverConfigStore: ServerConfigStore,
) {
    private val lock = Any()

    /**
     * 同步刷新 access token。服务端会轮换 refresh token（旧 token 单次使用），
     * 因此这里串行化：并发 401 线程依次用最新的 refresh token 刷新。
     *
     * @return 新的 access token；未配置服务器、无 refresh token 或刷新失败时返回 null，
     *         刷新失败会同时清除登录态（回落本地模式）。
     */
    fun refreshSync(): String? = synchronized(lock) {
        val refreshToken = tokenProvider.getRefreshToken()
        if (refreshToken.isNullOrBlank()) {
            tokenProvider.onSessionExpired()
            return@synchronized null
        }
        val config = serverConfigStore.get() ?: return@synchronized null

        val request = Request.Builder()
            .url("http://${config.address}/api/auth/refresh")
            .addHeader("X-API-Key", API_KEY)
            .post(Gson().toJson(RefreshRequest(refreshToken)).toRequestBody(JSON_MEDIA_TYPE))
            .build()

        val response = runCatching { refreshClient.newCall(request).execute() }.getOrNull()
        if (response == null) {
            tokenProvider.onSessionExpired()
            return@synchronized null
        }

        response.use { resp ->
            val body = resp.body?.string()
            if (resp.code != 200 || body.isNullOrBlank()) {
                tokenProvider.onSessionExpired()
                return@synchronized null
            }
            val type = object : TypeToken<ApiResponse<AuthResponse>>() {}.type
            val apiResponse = runCatching {
                Gson().fromJson<ApiResponse<AuthResponse>>(body, type)
            }.getOrNull()
            val data = apiResponse?.data
            val newToken = data?.token
            if (apiResponse?.code == 0 && !newToken.isNullOrBlank()) {
                tokenProvider.onTokensRefreshed(newToken, data.refreshToken)
                newToken
            } else {
                tokenProvider.onSessionExpired()
                null
            }
        }
    }

    private companion object {
        const val API_KEY = "dd-2026-bookkeeping-secure-key"
        val JSON_MEDIA_TYPE = "application/json; charset=utf-8".toMediaType()
    }
}
