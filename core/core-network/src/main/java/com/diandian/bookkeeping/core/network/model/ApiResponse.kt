package com.diandian.bookkeeping.core.network.model

import com.google.gson.annotations.SerializedName

data class ApiResponse<T>(
    @SerializedName("code")
    val code: Int = 0,

    @SerializedName("message")
    val message: String = "success",

    @SerializedName("data")
    val data: T? = null,
)
