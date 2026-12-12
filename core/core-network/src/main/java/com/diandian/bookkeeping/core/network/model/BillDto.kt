package com.diandian.bookkeeping.core.network.model

import com.diandian.bookkeeping.core.model.Bill
import com.diandian.bookkeeping.core.model.BillType
import com.google.gson.annotations.SerializedName

data class BillDto(
    @SerializedName("id")
    val id: Long = 0L,

    @SerializedName("type")
    val type: Int,

    @SerializedName("amount")
    val amount: Long,

    @SerializedName("category_id")
    val categoryId: Long,

    @SerializedName("account_id")
    val accountId: Long,

    @SerializedName("target_account_id")
    val targetAccountId: Long? = null,

    @SerializedName("note")
    val note: String? = null,

    @SerializedName("exclude_from_income_expense")
    val excludeFromIncomeExpense: Boolean = false,

    @SerializedName("date")
    val date: Long,

    @SerializedName("created_at")
    val createdAt: Long,

    @SerializedName("updated_at")
    val updatedAt: Long,

    @SerializedName("sync_id")
    val syncId: String = "",
) {
    fun toModel(): Bill = Bill(
        id = id,
        type = BillType.fromValue(type),
        amount = amount,
        categoryId = categoryId,
        accountId = accountId,
        targetAccountId = targetAccountId,
        note = note,
        excludeFromIncomeExpense = excludeFromIncomeExpense,
        date = date,
        createdAt = createdAt,
        updatedAt = updatedAt,
        syncId = syncId,
    )

    companion object {
        fun fromModel(bill: Bill): BillDto = BillDto(
            id = bill.id,
            type = bill.type.value,
            amount = bill.amount,
            categoryId = bill.categoryId,
            accountId = bill.accountId,
            targetAccountId = bill.targetAccountId,
            note = bill.note,
            excludeFromIncomeExpense = bill.excludeFromIncomeExpense,
            date = bill.date,
            createdAt = bill.createdAt,
            updatedAt = bill.updatedAt,
            syncId = bill.syncId,
        )
    }
}
