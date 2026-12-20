package com.diandian.bookkeeping.core.network.api

import com.diandian.bookkeeping.core.network.model.ApiResponse
import com.diandian.bookkeeping.core.network.model.AuthResponse
import com.diandian.bookkeeping.core.network.model.LoginRequest
import com.diandian.bookkeeping.core.network.model.RefreshRequest
import com.diandian.bookkeeping.core.network.model.RegisterRequest
import retrofit2.http.Body
import retrofit2.http.POST

interface AuthApi {

    @POST("api/auth/register")
    suspend fun register(@Body request: RegisterRequest): ApiResponse<AuthResponse>

    @POST("api/auth/login")
    suspend fun login(@Body request: LoginRequest): ApiResponse<AuthResponse>

    @POST("api/auth/refresh")
    suspend fun refresh(@Body request: RefreshRequest): ApiResponse<AuthResponse>

    @POST("api/auth/deactivate")
    suspend fun deactivate(): ApiResponse<Unit>
}
