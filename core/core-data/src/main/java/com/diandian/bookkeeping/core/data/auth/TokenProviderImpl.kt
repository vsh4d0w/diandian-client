package com.diandian.bookkeeping.core.data.auth

import com.diandian.bookkeeping.core.data.settings.UserPreferences
import com.diandian.bookkeeping.core.network.auth.TokenProvider
import kotlinx.coroutines.runBlocking
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class TokenProviderImpl @Inject constructor(
    private val userPreferences: UserPreferences,
) : TokenProvider {
    override fun getToken(): String? {
        return userPreferences.getTokenSync()
    }

    override fun getRefreshToken(): String? {
        return userPreferences.getRefreshTokenSync()
    }

    override fun onTokensRefreshed(token: String, refreshToken: String?) {
        runBlocking { userPreferences.saveTokens(token, refreshToken) }
    }

    override fun onSessionExpired() {
        // 刷新失败 = refresh token 无效/过期：清除登录态，回落本地模式（与手动退出登录一致）。
        runBlocking { userPreferences.clear() }
    }
}
