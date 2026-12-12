package com.diandian.bookkeeping.core.network.model

import com.google.gson.annotations.SerializedName

data class SyncCountsDto(
    @SerializedName("bill_count")
    val billCount: Int = 0,

    @SerializedName("category_count")
    val categoryCount: Int = 0,

    @SerializedName("account_count")
    val accountCount: Int = 0,
) {
    val totalCount: Int
        get() = billCount + categoryCount + accountCount
}

data class SyncStatusDto(
    @SerializedName("server_version")
    val serverVersion: Int = 0,

    @SerializedName("last_updated")
    val lastUpdated: Long = 0,

    @SerializedName("has_data")
    val hasData: Boolean = false,

    @SerializedName("counts")
    val counts: SyncCountsDto = SyncCountsDto(),
)
