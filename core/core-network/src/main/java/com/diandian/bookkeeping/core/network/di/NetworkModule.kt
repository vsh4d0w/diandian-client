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
import com.diandian.bookkeeping.core.network.config.ServerConfigStore
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import okhttp3.Interceptor
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.net.Proxy
import java.util.concurrent.TimeUnit
import java.io.IOException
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
    fun provideOkHttpClient(
        loggingInterceptor: HttpLoggingInterceptor,
        tokenProvider: TokenProvider,
        serverConfigStore: ServerConfigStore,
    ): OkHttpClient {
        val apiKeyInterceptor = Interceptor { chain ->
            val requestBuilder = chain.request().newBuilder()
                .addHeader("X-API-Key", API_KEY)

            val token = tokenProvider.getToken()
            if (!token.isNullOrBlank()) {
                requestBuilder.addHeader("Authorization", "Bearer $token")
            }

            chain.proceed(requestBuilder.build())
        }

        val serverConfigInterceptor = Interceptor { chain ->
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

        return OkHttpClient.Builder()
            // 业务 API 直连服务器，不跟随设备的系统代理设置，避免本地调试代理劫持请求。
            .proxy(Proxy.NO_PROXY)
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
