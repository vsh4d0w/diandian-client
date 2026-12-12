package com.diandian.bookkeeping.core.network.model

import com.google.gson.annotations.SerializedName

data class OverwriteCloudRequest(
    @SerializedName("bills")
    val bills: List<BillDto> = emptyList(),

    @SerializedName("categories")
    val categories: List<CategoryDto> = emptyList(),

    @SerializedName("accounts")
    val accounts: List<AccountDto> = emptyList(),

    @SerializedName("device_id")
    val deviceId: String = "",
)

data class OverwriteResult(
    @SerializedName("server_version")
    val serverVersion: Int = 0,

    @SerializedName("server_time")
    val serverTime: Long = 0,

    @SerializedName("bill_count")
    val billCount: Int = 0,

    @SerializedName("category_count")
    val categoryCount: Int = 0,

    @SerializedName("account_count")
    val accountCount: Int = 0,

    @SerializedName("backup_path")
    val backupPath: String = "",
)
