package com.diandian.bookkeeping.core.model

data class BillItemUiModel(
    val bill: Bill,
    val categoryName: String,
    val categoryIcon: String,
    val accountName: String = "",
    val labels: List<String> = emptyList(),
)
