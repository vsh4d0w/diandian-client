package com.diandian.bookkeeping.core.database.entity

import androidx.room.ColumnInfo
import androidx.room.Entity

@Entity(
    tableName = "bills",
    primaryKeys = ["owner_uid", "id"],
)
data class BillEntity(
    @ColumnInfo(name = "owner_uid") val ownerUid: String = "",
    val id: Long = 0,
    val type: Int,           // 0=expense, 1=income, 2=transfer
    val amount: Long,        // in cents
    @ColumnInfo(name = "category_id") val categoryId: Long,
    @ColumnInfo(name = "account_id") val accountId: Long,
    @ColumnInfo(name = "target_account_id") val targetAccountId: Long? = null,
    val note: String? = null,
    @ColumnInfo(name = "exclude_from_income_expense") val excludeFromIncomeExpense: Boolean = false,
    val date: Long,
    @ColumnInfo(name = "created_at") val createdAt: Long,
    @ColumnInfo(name = "updated_at") val updatedAt: Long,
    @ColumnInfo(name = "sync_id") val syncId: String = "",
)
