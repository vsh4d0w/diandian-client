package com.diandian.bookkeeping.core.network.model

import com.google.gson.annotations.SerializedName

data class SyncRequest(
    @SerializedName("bills")
    val bills: List<BillDto> = emptyList(),

    @SerializedName("categories")
    val categories: List<CategoryDto> = emptyList(),

    @SerializedName("accounts")
    val accounts: List<AccountDto> = emptyList(),

    @SerializedName("deleted_bills")
    val deletedBills: List<DeletedRecordDto> = emptyList(),

    @SerializedName("deleted_categories")
    val deletedCategories: List<DeletedRecordDto> = emptyList(),

    @SerializedName("deleted_accounts")
    val deletedAccounts: List<DeletedRecordDto> = emptyList(),

    @SerializedName("deleted_bill_ids")
    val deletedBillIds: List<Long> = emptyList(),

    @SerializedName("deleted_category_ids")
    val deletedCategoryIds: List<Long> = emptyList(),

    @SerializedName("deleted_account_ids")
    val deletedAccountIds: List<Long> = emptyList(),

    @SerializedName("last_sync_time")
    val lastSyncTime: Long = 0,

    @SerializedName("base_server_version")
    val baseServerVersion: Int = 0,

    @SerializedName("device_id")
    val deviceId: String = "",
)
