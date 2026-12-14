package com.diandian.bookkeeping.core.network.api

import com.diandian.bookkeeping.core.network.model.ApiResponse
import com.diandian.bookkeeping.core.network.model.EntityDto
import com.diandian.bookkeeping.core.network.model.EntitySearchResponse
import com.diandian.bookkeeping.core.network.model.ReviewDto
import com.diandian.bookkeeping.core.network.model.ReviewSummaryDto
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.Path
import retrofit2.http.Query

/** M2-03：实体与评价接口。 */
interface EntityApi {

    @GET("api/entities/search")
    suspend fun searchEntities(
        @Query("q") query: String,
        @Query("city") city: String? = null,
        @Query("limit") limit: Int = 20,
        @Query("offset") offset: Int = 0,
    ): ApiResponse<EntitySearchResponse>

    @GET("api/entities/{id}")
    suspend fun getEntity(@Path("id") id: Long): ApiResponse<EntityDto>

    @POST("api/entities")
    suspend fun createEntity(@Body entity: EntityDto): ApiResponse<EntityDto>

    @GET("api/reviews/entity/{entityId}")
    suspend fun getEntityReviews(
        @Path("entityId") entityId: Long,
        @Query("limit") limit: Int = 20,
        @Query("offset") offset: Int = 0,
    ): ApiResponse<List<ReviewDto>>

    @GET("api/reviews/summary/{entityId}")
    suspend fun getReviewSummary(@Path("entityId") entityId: Long): ApiResponse<ReviewSummaryDto>

    @POST("api/reviews")
    suspend fun createReview(@Body review: ReviewDto): ApiResponse<ReviewDto>
}
