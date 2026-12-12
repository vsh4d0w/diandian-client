package com.diandian.bookkeeping.core.database.entity

import androidx.room.ColumnInfo
import androidx.room.Entity

@Entity(
    tableName = "labels",
    primaryKeys = ["owner_uid", "id"],
)
data class LabelEntity(
    @ColumnInfo(name = "owner_uid") val ownerUid: String = "",
    val id: Long = 0,
    val name: String,
    @ColumnInfo(name = "created_at") val createdAt: Long,
)
