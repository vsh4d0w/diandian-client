package com.diandian.bookkeeping.core.network.api

import com.diandian.bookkeeping.core.network.model.ApiResponse
import com.diandian.bookkeeping.core.network.model.BillDto
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Path

interface BillApi {

    @GET("api/bills")
    suspend fun getAllBills(): ApiResponse<List<BillDto>>

    @POST("api/bills")
    suspend fun createBill(@Body bill: BillDto): ApiResponse<BillDto>

    @PUT("api/bills/{id}")
    suspend fun updateBill(@Path("id") id: Long, @Body bill: BillDto): ApiResponse<BillDto>

    @DELETE("api/bills/{id}")
    suspend fun deleteBill(@Path("id") id: Long): ApiResponse<Unit>
}
