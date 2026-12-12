package com.diandian.bookkeeping.core.network.model

import com.diandian.bookkeeping.core.model.Account
import com.google.gson.annotations.SerializedName

data class AccountDto(
    @SerializedName("id")
    val id: Long = 0L,

    @SerializedName("name")
    val name: String,

    @SerializedName("icon")
    val icon: String,

    @SerializedName("balance")
    val balance: Long,

    @SerializedName("sort_order")
    val sortOrder: Int,

    @SerializedName("updated_at")
    val updatedAt: Long = 0L,

    @SerializedName("sync_id")
    val syncId: String = "",
) {
    fun toModel(): Account = Account(
        id = id,
        name = name,
        icon = icon,
        balance = balance,
        sortOrder = sortOrder,
        updatedAt = updatedAt,
        syncId = syncId,
    )

    companion object {
        fun fromModel(account: Account): AccountDto = AccountDto(
            id = account.id,
            name = account.name,
            icon = account.icon,
            balance = account.balance,
            sortOrder = account.sortOrder,
            updatedAt = account.updatedAt,
            syncId = account.syncId,
        )
    }
}
