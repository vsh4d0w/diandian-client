package com.diandian.bookkeeping.core.network.di

import javax.inject.Qualifier

/**
 * 标记仅供 TokenRefresher 使用的独立 OkHttpClient：
 * 它不挂 ApiKeyInterceptor / Authenticator，避免 401 刷新流程递归调用自己。
 */
@Qualifier
@Retention(AnnotationRetention.BINARY)
annotation class RefreshOkHttpClient
