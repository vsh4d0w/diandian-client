package com.diandian.bookkeeping.core.database.entity

import androidx.room.ColumnInfo
import androidx.room.Entity

@Entity(
    tableName = "categories",
    primaryKeys = ["owner_uid", "id"],
)
data class CategoryEntity(
    @ColumnInfo(name = "owner_uid") val ownerUid: String = "",
    val id: Long = 0,
    val name: String,
    val icon: String,
    val type: Int,           // 0=expense, 1=income
    @ColumnInfo(name = "sort_order") val sortOrder: Int = 0,
    @ColumnInfo(name = "is_default") val isDefault: Boolean = false,
    @ColumnInfo(name = "parent_id") val parentId: Long = 0L,
    @ColumnInfo(name = "updated_at") val updatedAt: Long = 0L,
    @ColumnInfo(name = "sync_id") val syncId: String = "",
)
