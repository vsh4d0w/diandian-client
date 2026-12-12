package com.diandian.bookkeeping.core.network.api

import com.diandian.bookkeeping.core.network.model.ApiResponse
import com.diandian.bookkeeping.core.network.model.CategoryDto
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Path

interface CategoryApi {

    @GET("api/categories")
    suspend fun getAllCategories(): ApiResponse<List<CategoryDto>>

    @POST("api/categories")
    suspend fun createCategory(@Body category: CategoryDto): ApiResponse<CategoryDto>

    @PUT("api/categories/{id}")
    suspend fun updateCategory(@Path("id") id: Long, @Body category: CategoryDto): ApiResponse<CategoryDto>

    @DELETE("api/categories/{id}")
    suspend fun deleteCategory(@Path("id") id: Long): ApiResponse<Unit>
}
