package com.diandian.bookkeeping.core.model

data class CategoryStatistic(
    val categoryId: Long,
    val categoryName: String,
    val categoryIcon: String,
    val totalAmount: Long,
    val percentage: Float,
)
