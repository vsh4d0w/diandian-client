package com.diandian.bookkeeping.core.data.repository

import com.diandian.bookkeeping.core.data.settings.UserPreferences
import com.diandian.bookkeeping.core.database.dao.AccountDao
import com.diandian.bookkeeping.core.database.dao.BillDao
import com.diandian.bookkeeping.core.database.dao.SyncRecordDao
import com.diandian.bookkeeping.core.database.entity.AccountEntity
import com.diandian.bookkeeping.core.database.entity.SyncRecordEntity
import com.diandian.bookkeeping.core.model.Account
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import java.util.UUID
import javax.inject.Inject

@OptIn(ExperimentalCoroutinesApi::class)
class AccountRepositoryImpl @Inject constructor(
    private val accountDao: AccountDao,
    private val billDao: BillDao,
    private val syncRecordDao: SyncRecordDao,
    private val userPreferences: UserPreferences,
) : AccountRepository {

    override fun getAllAccounts(): Flow<List<Account>> =
        userPreferences.uid.flatMapLatest { uid ->
            val ownerUid = uid.normalizedOwnerUid()
            if (ownerUid.isBlank()) {
                flowOf(emptyList())
            } else {
                accountDao.getAllAccounts(ownerUid)
            }
        }.map { list -> list.map { it.toModel() } }

    override fun getComputedBalance(accountId: Long): Flow<Long> =
        userPreferences.uid.flatMapLatest { uid ->
            val ownerUid = uid.normalizedOwnerUid()
            if (ownerUid.isBlank()) {
                flowOf(0L)
            } else {
                billDao.getComputedBalanceByAccountId(ownerUid, accountId)
            }
        }

    override suspend fun getAccountById(id: Long): Account? =
        accountDao.getAccountById(currentOwnerUid(), id)?.toModel()

    override suspend fun insertAccount(account: Account): Long {
        val ownerUid = currentOwnerUid()
        val now = System.currentTimeMillis()
        val id = if (account.id > 0L) account.id else accountDao.getMaxId(ownerUid) + 1
        val syncId = account.syncId.ifBlank { UUID.randomUUID().toString() }
        accountDao.insert(account.toEntity(ownerUid).copy(id = id, syncId = syncId, updatedAt = now))
        syncRecordDao.insert(
            SyncRecordEntity(
                ownerUid = ownerUid,
                tableName = "accounts",
                recordId = id,
                action = 0,
                createdAt = now,
                mutationId = UUID.randomUUID().toString(),
                recordSyncId = syncId,
                baseServerVersion = userPreferences.getLastAckServerVersionSync(ownerUid),
                deviceId = userPreferences.getDeviceId(),
            )
        )
        return id
    }

    override suspend fun updateAccount(account: Account) {
        val ownerUid = currentOwnerUid()
        val now = System.currentTimeMillis()
        accountDao.update(account.toEntity(ownerUid).copy(updatedAt = now))
        syncRecordDao.insert(
            SyncRecordEntity(
                ownerUid = ownerUid,
                tableName = "accounts",
                recordId = account.id,
                action = 1,
                createdAt = now,
                mutationId = UUID.randomUUID().toString(),
                recordSyncId = account.syncId,
                baseServerVersion = userPreferences.getLastAckServerVersionSync(ownerUid),
                deviceId = userPreferences.getDeviceId(),
            )
        )
    }

    override suspend fun deleteAccount(account: Account) {
        val ownerUid = currentOwnerUid()
        val now = System.currentTimeMillis()
        accountDao.delete(account.toEntity(ownerUid))
        syncRecordDao.insert(
            SyncRecordEntity(
                ownerUid = ownerUid,
                tableName = "accounts",
                recordId = account.id,
                action = 2,
                createdAt = now,
                mutationId = UUID.randomUUID().toString(),
                recordSyncId = account.syncId,
                baseServerVersion = userPreferences.getLastAckServerVersionSync(ownerUid),
                deviceId = userPreferences.getDeviceId(),
            )
        )
    }

    override suspend fun initDefaultAccounts() = Unit

    override suspend fun getMaxSortOrder(): Int =
        accountDao.getMaxSortOrder(currentOwnerUid()) ?: 0

    private fun AccountEntity.toModel(): Account = Account(
        id = id,
        name = name,
        icon = icon,
        balance = balance,
        sortOrder = sortOrder,
        updatedAt = updatedAt,
        syncId = syncId,
    )

    private fun Account.toEntity(ownerUid: String): AccountEntity = AccountEntity(
        ownerUid = ownerUid,
        id = id,
        name = name,
        icon = icon,
        balance = balance,
        sortOrder = sortOrder,
        updatedAt = updatedAt,
        syncId = syncId,
    )

    private fun currentOwnerUid(): String = userPreferences.getUidSync().normalizedOwnerUid()

    private fun String?.normalizedOwnerUid(): String = this?.trim().orEmpty()
}
