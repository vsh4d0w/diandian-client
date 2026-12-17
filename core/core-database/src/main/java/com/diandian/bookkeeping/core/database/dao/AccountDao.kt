package com.diandian.bookkeeping.core.database.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Update
import androidx.room.Upsert
import com.diandian.bookkeeping.core.database.entity.AccountEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface AccountDao {

    @Insert
    suspend fun insert(account: AccountEntity): Long

    @Update
    suspend fun update(account: AccountEntity)

    @Delete
    suspend fun delete(account: AccountEntity)

    @Query("SELECT * FROM accounts WHERE owner_uid = :ownerUid ORDER BY sort_order ASC")
    fun getAllAccounts(ownerUid: String): Flow<List<AccountEntity>>

    @Query("SELECT * FROM accounts WHERE owner_uid = :ownerUid AND id = :id")
    suspend fun getAccountById(ownerUid: String, id: Long): AccountEntity?

    @Query("SELECT * FROM accounts WHERE owner_uid = :ownerUid AND sync_id = :syncId LIMIT 1")
    suspend fun getAccountBySyncId(ownerUid: String, syncId: String): AccountEntity?

    @Query("SELECT MAX(sort_order) FROM accounts WHERE owner_uid = :ownerUid")
    suspend fun getMaxSortOrder(ownerUid: String): Int?

    @Query("SELECT * FROM accounts WHERE owner_uid = :ownerUid")
    suspend fun getAllAccountsOnce(ownerUid: String): List<AccountEntity>

    @Query("SELECT COUNT(*) FROM accounts WHERE owner_uid = :ownerUid")
    suspend fun countAll(ownerUid: String): Int

    @Upsert
    suspend fun upsertAccount(account: AccountEntity)

    @Query("DELETE FROM accounts WHERE owner_uid = :ownerUid AND id = :id")
    suspend fun deleteById(ownerUid: String, id: Long)

    @Query("DELETE FROM accounts WHERE owner_uid = :ownerUid")
    suspend fun deleteAll(ownerUid: String)

    @Query("SELECT COALESCE(MAX(id), 0) FROM accounts WHERE owner_uid = :ownerUid")
    suspend fun getMaxId(ownerUid: String): Long

    @Query("DELETE FROM accounts WHERE (owner_uid = '' OR owner_uid = '__local__') AND EXISTS (SELECT 1 FROM accounts AS owned WHERE owned.owner_uid = :ownerUid AND owned.id = accounts.id)")
    suspend fun deleteUnownedDuplicates(ownerUid: String)

    @Query("UPDATE accounts SET owner_uid = :ownerUid WHERE owner_uid = '' OR owner_uid = '__local__'")
    suspend fun claimUnownedData(ownerUid: String)

    @Query("SELECT * FROM accounts WHERE owner_uid = :ownerUid AND (sync_id IS NULL OR sync_id = '')")
    suspend fun getAccountsWithEmptySyncId(ownerUid: String): List<AccountEntity>
}
