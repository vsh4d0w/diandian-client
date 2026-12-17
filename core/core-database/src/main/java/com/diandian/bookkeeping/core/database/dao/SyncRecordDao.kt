package com.diandian.bookkeeping.core.database.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import com.diandian.bookkeeping.core.database.entity.SyncRecordEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface SyncRecordDao {

    @Insert
    suspend fun insert(record: SyncRecordEntity): Long

    @Query("SELECT * FROM sync_records WHERE owner_uid = :ownerUid AND synced = 0")
    suspend fun getUnsyncedRecords(ownerUid: String): List<SyncRecordEntity>

    @Query("UPDATE sync_records SET synced = 1 WHERE owner_uid = :ownerUid AND id = :id")
    suspend fun markSynced(ownerUid: String, id: Long)

    @Query("DELETE FROM sync_records WHERE owner_uid = :ownerUid AND synced = 1")
    suspend fun deleteSyncedRecords(ownerUid: String)

    @Query("DELETE FROM sync_records WHERE owner_uid = :ownerUid AND table_name = :tableName AND record_id = :recordId")
    suspend fun deleteByRecord(ownerUid: String, tableName: String, recordId: Long)

    @Query("DELETE FROM sync_records WHERE owner_uid = :ownerUid")
    suspend fun deleteAll(ownerUid: String)

    @Query("SELECT COUNT(*) FROM sync_records WHERE owner_uid = :ownerUid AND synced = 0")
    suspend fun getUnsyncedCount(ownerUid: String): Int

    @Query("SELECT COUNT(*) FROM sync_records WHERE owner_uid = :ownerUid AND synced = 0")
    fun getUnsyncedCountFlow(ownerUid: String): Flow<Int>

    @Query("UPDATE sync_records SET owner_uid = :ownerUid WHERE owner_uid = '' OR owner_uid = '__local__'")
    suspend fun claimUnownedData(ownerUid: String)
}
