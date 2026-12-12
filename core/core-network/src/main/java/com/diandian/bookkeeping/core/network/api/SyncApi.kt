package com.diandian.bookkeeping.core.network.api

import com.diandian.bookkeeping.core.network.model.ApiResponse
import com.diandian.bookkeeping.core.network.model.OverwriteCloudRequest
import com.diandian.bookkeeping.core.network.model.OverwriteResult
import com.diandian.bookkeeping.core.network.model.SyncRequest
import com.diandian.bookkeeping.core.network.model.SyncResponse
import com.diandian.bookkeeping.core.network.model.SyncStatusDto
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.Query

interface SyncApi {

    @GET("api/sync/pull")
    suspend fun pull(@Query("sinceVersion") sinceVersion: Int = 0): ApiResponse<SyncResponse>

    @POST("api/sync/push")
    suspend fun push(@Body request: SyncRequest): ApiResponse<SyncResponse>

    @GET("api/sync/status")
    suspend fun getStatus(): ApiResponse<SyncStatusDto>

    @POST("api/backup")
    suspend fun backup(): ApiResponse<Unit>

    @POST("api/sync/overwrite-cloud")
    suspend fun overwriteCloud(@Body request: OverwriteCloudRequest): ApiResponse<OverwriteResult>

    @POST("api/sync/restore-local")
    suspend fun restoreLocal(): ApiResponse<SyncResponse>
}
