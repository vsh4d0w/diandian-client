package com.diandian.bookkeeping.core.model

data class SyncRecord(
    val id: Long = 0L,
    val tableName: String,
    val recordId: Long,
    val action: SyncAction,
    val synced: Boolean,
    val createdAt: Long,
)
