package com.diandian.bookkeeping.core.network.di

import com.diandian.bookkeeping.core.network.api.AccountApi
import com.diandian.bookkeeping.core.network.api.AuthApi
import com.diandian.bookkeeping.core.network.api.BillApi
import com.diandian.bookkeeping.core.network.api.CategoryApi
import com.diandian.bookkeeping.core.network.api.EntityApi
import com.diandian.bookkeeping.core.network.api.PopulationApi
import com.diandian.bookkeeping.core.network.api.SyncApi
import com.diandian.bookkeeping.core.network.api.UpdateApi
import com.diandian.bookkeeping.core.network.auth.TokenProvider
import com.diandian.bookkeeping.core.network.auth.TokenRefresher
import com.diandian.bookkeeping.core.network.config.ServerConfigStore
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import okhttp3.Authenticator
import okhttp3.Interceptor
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.io.IOException
import java.net.Proxy
import java.util.concurrent.TimeUnit
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object NetworkModule {

    // Retrofit 只用于建接口；实际请求地址由 serverConfigInterceptor 按用户配置重写。
    private const val BASE_URL = "http://localhost/"
    private const val TIMEOUT_SECONDS = 30L
    private const val API_KEY = "dd-2026-bookkeeping-secure-key"

    @Provides
    @Singleton
    fun provideLoggingInterceptor(): HttpLoggingInterceptor =
        HttpLoggingInterceptor().apply {
            level = HttpLoggingInterceptor.Level.BODY
        }

    @Provides
    @Singleton
    @ApiKeyInterceptor
    fun provideApiKeyInterceptor(tokenProvider: TokenProvider): Interceptor =
        Interceptor { chain ->
            val requestBuilder = chain.request().newBuilder()
                .addHeader("X-API-Key", API_KEY)

            val token = tokenProvider.getToken()
            if (!token.isNullOrBlank()) {
                requestBuilder.addHeader("Authorization", "Bearer $token")
            }

            chain.proceed(requestBuilder.build())
        }

    @Provides
    @Singleton
    @ServerConfigInterceptor
    fun provideServerConfigInterceptor(serverConfigStore: ServerConfigStore): Interceptor =
        Interceptor { chain ->
            val config = serverConfigStore.get()
                ?: throw IOException("尚未配置服务器，请先在“云同步”页面填写服务器 IP 和端口")
            val request = chain.request()
            val newUrl = request.url.newBuilder()
                .scheme("http")
                .host(config.host)
                .port(config.port)
                .build()
            chain.proceed(request.newBuilder().url(newUrl).build())
        }

    /**
     * 刷新专用 client：不挂 ApiKey/Authorization/Authenticator，
     * 否则 401 → refresh → 401 会无限递归。
     */
    @Provides
    @Singleton
    @RefreshOkHttpClient
    fun provideRefreshOkHttpClient(): OkHttpClient =
        OkHttpClient.Builder()
            .proxy(Proxy.NO_PROXY)
            .connectTimeout(TIMEOUT_SECONDS, TimeUnit.SECONDS)
            .readTimeout(TIMEOUT_SECONDS, TimeUnit.SECONDS)
            .writeTimeout(TIMEOUT_SECONDS, TimeUnit.SECONDS)
            .build()

    @Provides
    @Singleton
    fun provideTokenRefresher(
        tokenProvider: TokenProvider,
        serverConfigStore: ServerConfigStore,
        @RefreshOkHttpClient refreshClient: OkHttpClient,
    ): TokenRefresher = TokenRefresher(refreshClient, tokenProvider, serverConfigStore)

    @Provides
    @Singleton
    fun provideOkHttpClient(
        @ApiKeyInterceptor apiKeyInterceptor: Interceptor,
        @ServerConfigInterceptor serverConfigInterceptor: Interceptor,
        loggingInterceptor: HttpLoggingInterceptor,
        tokenRefresher: TokenRefresher,
    ): OkHttpClient {
        val authenticator = Authenticator { _, response ->
            val request = response.request
            // 未带 Authorization 的请求（如未登录）或已重试过 401 的请求不再刷新。
            if (request.header("Authorization").isNullOrBlank()) {
                return@Authenticator null
            }
            var prior401Count = 0
            var prior = response.priorResponse
            while (prior != null) {
                if (prior.code == 401) prior401Count++
                prior = prior.priorResponse
            }
            if (prior401Count >= 1) {
                return@Authenticator null
            }

            val newToken = tokenRefresher.refreshSync() ?: return@Authenticator null
            request.newBuilder()
                .header("Authorization", "Bearer $newToken")
                .build()
        }

        return OkHttpClient.Builder()
            // 业务 API 直连服务器，不跟随设备的系统代理设置，避免本地调试代理劫持请求。
            .proxy(Proxy.NO_PROXY)
            .authenticator(authenticator)
            .addInterceptor(apiKeyInterceptor)
            .addInterceptor(serverConfigInterceptor)
            .addInterceptor(loggingInterceptor)
            .connectTimeout(TIMEOUT_SECONDS, TimeUnit.SECONDS)
            .readTimeout(TIMEOUT_SECONDS, TimeUnit.SECONDS)
            .writeTimeout(TIMEOUT_SECONDS, TimeUnit.SECONDS)
            .build()
    }

    @Provides
    @Singleton
    fun provideRetrofit(okHttpClient: OkHttpClient): Retrofit =
        Retrofit.Builder()
            .baseUrl(BASE_URL)
            .client(okHttpClient)
            .addConverterFactory(GsonConverterFactory.create())
            .build()

    @Provides
    @Singleton
    fun provideEntityApi(retrofit: Retrofit): EntityApi =
        retrofit.create(EntityApi::class.java)

    @Provides
    @Singleton
    fun provideBillApi(retrofit: Retrofit): BillApi =
        retrofit.create(BillApi::class.java)

    @Provides
    @Singleton
    fun provideCategoryApi(retrofit: Retrofit): CategoryApi =
        retrofit.create(CategoryApi::class.java)

    @Provides
    @Singleton
    fun provideAccountApi(retrofit: Retrofit): AccountApi =
        retrofit.create(AccountApi::class.java)

    @Provides
    @Singleton
    fun provideSyncApi(retrofit: Retrofit): SyncApi =
        retrofit.create(SyncApi::class.java)

    @Provides
    @Singleton
    fun provideAuthApi(retrofit: Retrofit): AuthApi =
        retrofit.create(AuthApi::class.java)

    @Provides
    @Singleton
    fun provideUpdateApi(retrofit: Retrofit): UpdateApi =
        retrofit.create(UpdateApi::class.java)

    @Provides
    @Singleton
    fun providePopulationApi(retrofit: Retrofit): PopulationApi =
        retrofit.create(PopulationApi::class.java)
}
