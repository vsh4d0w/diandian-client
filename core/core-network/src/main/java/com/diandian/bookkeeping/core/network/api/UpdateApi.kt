package com.diandian.bookkeeping.core.network.api

import com.diandian.bookkeeping.core.network.model.AppUpdateInfoDto
import retrofit2.http.GET

interface UpdateApi {
    @GET("app/update.json")
    suspend fun getLatestUpdate(): AppUpdateInfoDto
}
