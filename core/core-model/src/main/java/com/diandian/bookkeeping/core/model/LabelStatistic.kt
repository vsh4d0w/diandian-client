package com.diandian.bookkeeping.core.model

data class LabelStatistic(
    val labelName: String,
    val totalAmount: Long,
    val percentage: Float,
)
