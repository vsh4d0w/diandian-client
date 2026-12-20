package com.diandian.bookkeeping.core.network.auth

/**
 * Token 提供者接口
 * 解决 core-network 不依赖 core-data 的模块边界问题。
 *
 * 除 [getToken] 外，其余方法供 OkHttp 401 自动刷新流程调用，
 * 实现必须线程安全（会从 OkHttp 线程同步调用）。
 */
interface TokenProvider {
    fun getToken(): String?
    fun getRefreshToken(): String?

    /** 刷新成功后持久化新 token（服务端会轮换 refresh token）。 */
    fun onTokensRefreshed(token: String, refreshToken: String?)

    /** 刷新失败（refresh token 无效/过期）时清除登录态，回落到本地模式。 */
    fun onSessionExpired()
}
