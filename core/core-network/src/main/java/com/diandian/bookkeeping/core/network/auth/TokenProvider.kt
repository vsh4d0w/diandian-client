package com.diandian.bookkeeping.core.network.auth

/**
 * Token 提供者接口
 * 解决 core-network 不依赖 core-data 的模块边界问题
 */
interface TokenProvider {
    fun getToken(): String?
}
