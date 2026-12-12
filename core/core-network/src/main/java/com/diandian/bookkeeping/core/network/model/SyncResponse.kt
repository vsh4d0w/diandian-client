package com.diandian.bookkeeping.core.network.model

import com.google.gson.annotations.SerializedName

data class SyncResponse(
    @SerializedName("upsert_bills")
    val upsertBills: List<BillDto> = emptyList(),

    @SerializedName("upsert_categories")
    val upsertCategories: List<CategoryDto> = emptyList(),

    @SerializedName("upsert_accounts")
    val upsertAccounts: List<AccountDto> = emptyList(),

    @SerializedName("deleted_bill_ids")
    val deletedBillIds: List<Long> = emptyList(),

    @SerializedName("deleted_category_ids")
    val deletedCategoryIds: List<Long> = emptyList(),

    @SerializedName("deleted_account_ids")
    val deletedAccountIds: List<Long> = emptyList(),

    @SerializedName("server_time")
    val serverTime: Long = 0,

    @SerializedName("server_version")
    val serverVersion: Int = 0,

    @SerializedName("conflict_count")
    val conflictCount: Int = 0,
)
