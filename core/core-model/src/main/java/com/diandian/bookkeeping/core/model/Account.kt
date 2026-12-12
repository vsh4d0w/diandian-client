package com.diandian.bookkeeping.core.model

data class Account(
    val id: Long = 0L,
    val name: String,
    val icon: String,
    val balance: Long,
    val sortOrder: Int,
    val updatedAt: Long = 0L,
    val syncId: String = "",
)
