package com.diandian.bookkeeping.core.model

data class Bill(
    val id: Long = 0L,
    val type: BillType,
    val amount: Long,
    val categoryId: Long,
    val accountId: Long,
    val targetAccountId: Long? = null,
    val note: String? = null,
    val excludeFromIncomeExpense: Boolean = false,
    val date: Long,
    val createdAt: Long,
    val updatedAt: Long,
    val syncId: String = "",
)
