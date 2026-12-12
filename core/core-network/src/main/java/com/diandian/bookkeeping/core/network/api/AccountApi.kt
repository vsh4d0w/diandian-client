package com.diandian.bookkeeping.core.network.api

import com.diandian.bookkeeping.core.network.model.AccountDto
import com.diandian.bookkeeping.core.network.model.ApiResponse
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Path

interface AccountApi {

    @GET("api/accounts")
    suspend fun getAllAccounts(): ApiResponse<List<AccountDto>>

    @POST("api/accounts")
    suspend fun createAccount(@Body account: AccountDto): ApiResponse<AccountDto>

    @PUT("api/accounts/{id}")
    suspend fun updateAccount(@Path("id") id: Long, @Body account: AccountDto): ApiResponse<AccountDto>

    @DELETE("api/accounts/{id}")
    suspend fun deleteAccount(@Path("id") id: Long): ApiResponse<Unit>
}
