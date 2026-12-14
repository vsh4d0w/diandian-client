package com.diandian.bookkeeping.core.network.api

import com.diandian.bookkeeping.core.network.model.ApiResponse
import com.diandian.bookkeeping.core.network.model.PopulationPreferencesDto
import retrofit2.http.GET
import retrofit2.http.Query

/** M4-03：群体分析接口。 */
interface PopulationApi {

    @GET("api/population/preferences")
    suspend fun preferences(
        @Query("city") city: String,
        @Query("month") month: String,
        @Query("mealPeriod") mealPeriod: String? = null,
        @Query("priceBand") priceBand: String? = null,
        @Query("limit") limit: Int = 30,
    ): ApiResponse<PopulationPreferencesDto>

    @GET("api/population/months")
    suspend fun months(): ApiResponse<List<String>>
}
