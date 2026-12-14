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
    // M1-04 / M2：账单挂实体与消费场景（均可空，兼容历史数据）
    val entityId: Long? = null,
    val mealType: Int? = null,
    val partySize: Int? = null,
    val city: String? = null,
    val scene: String? = null,
)
