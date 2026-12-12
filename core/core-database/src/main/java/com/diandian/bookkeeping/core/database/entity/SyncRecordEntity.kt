package com.diandian.bookkeeping.core.database.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "sync_records",
    indices = [Index(value = ["owner_uid", "synced"])],
)
data class SyncRecordEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    @ColumnInfo(name = "owner_uid") val ownerUid: String = "",
    @ColumnInfo(name = "table_name") val tableName: String,
    @ColumnInfo(name = "record_id") val recordId: Long,
    val action: Int,         // 0=insert, 1=update, 2=delete
    val synced: Boolean = false,
    @ColumnInfo(name = "created_at") val createdAt: Long,
    @ColumnInfo(name = "mutation_id") val mutationId: String = "",
    @ColumnInfo(name = "record_sync_id") val recordSyncId: String = "",
    @ColumnInfo(name = "base_server_version") val baseServerVersion: Int = 0,
    @ColumnInfo(name = "device_id") val deviceId: String = "",
)
