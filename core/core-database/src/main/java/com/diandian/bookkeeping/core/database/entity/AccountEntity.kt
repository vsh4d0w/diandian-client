package com.diandian.bookkeeping.core.database.entity

import androidx.room.ColumnInfo
import androidx.room.Entity

@Entity(
    tableName = "accounts",
    primaryKeys = ["owner_uid", "id"],
)
data class AccountEntity(
    @ColumnInfo(name = "owner_uid") val ownerUid: String = "",
    val id: Long = 0,
    val name: String,
    val icon: String,
    val balance: Long = 0,   // in cents
    @ColumnInfo(name = "sort_order") val sortOrder: Int = 0,
    @ColumnInfo(name = "updated_at") val updatedAt: Long = 0L,
    @ColumnInfo(name = "sync_id") val syncId: String = "",
)
