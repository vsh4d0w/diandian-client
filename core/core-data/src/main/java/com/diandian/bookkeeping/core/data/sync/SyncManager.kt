package com.diandian.bookkeeping.core.data.sync

import android.content.Context
import android.util.Log
import com.diandian.bookkeeping.core.data.settings.UserPreferences
import com.diandian.bookkeeping.core.database.dao.AccountDao
import com.diandian.bookkeeping.core.database.dao.BillDao
import com.diandian.bookkeeping.core.database.dao.CategoryDao
import com.diandian.bookkeeping.core.database.dao.SyncRecordDao
import com.diandian.bookkeeping.core.database.entity.AccountEntity
import com.diandian.bookkeeping.core.database.entity.BillEntity
import com.diandian.bookkeeping.core.database.entity.CategoryEntity
import com.diandian.bookkeeping.core.database.entity.SyncRecordEntity
import com.diandian.bookkeeping.core.model.SyncAction
import com.diandian.bookkeeping.core.network.api.SyncApi
import com.diandian.bookkeeping.core.network.model.AccountDto
import com.diandian.bookkeeping.core.network.model.BillDto
import com.diandian.bookkeeping.core.network.model.CategoryDto
import com.diandian.bookkeeping.core.network.model.DeletedRecordDto
import com.diandian.bookkeeping.core.network.model.OverwriteCloudRequest
import com.diandian.bookkeeping.core.network.model.SyncStatusDto
import com.diandian.bookkeeping.core.network.model.SyncRequest
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.sync.Mutex
import java.util.UUID
import javax.inject.Inject
import javax.inject.Singleton
import retrofit2.HttpException
import java.io.IOException

enum class SyncDirection { PUSH_ONLY, PULL_ONLY, BOTH }

sealed class SyncState {
    data object Idle : SyncState()
    data object Syncing : SyncState()
    data class Success(val timestamp: Long) : SyncState()
    data class Error(val message: String) : SyncState()
}

@Singleton
@OptIn(ExperimentalCoroutinesApi::class)
class SyncManager @Inject constructor(
    @ApplicationContext private val context: Context,
    private val syncApi: SyncApi,
    private val syncRecordDao: SyncRecordDao,
    private val billDao: BillDao,
    private val categoryDao: CategoryDao,
    private val accountDao: AccountDao,
    private val userPreferences: UserPreferences,
) {
    private companion object {
        const val TAG = "SyncManager"
        const val LEGACY_LAST_SYNC_TIME_KEY = "last_sync_time"
        const val CATEGORY_ACCOUNT_BACKFILL_KEY = "category_account_backfill"
        const val SYNC_ID_BACKFILL_KEY = "sync_id_backfill"
    }

    private val prefs by lazy {
        context.getSharedPreferences("diandian_sync", Context.MODE_PRIVATE)
    }

    private val _syncState = MutableStateFlow<SyncState>(SyncState.Idle)
    val syncState: StateFlow<SyncState> = _syncState.asStateFlow()

    private val _statusSnapshot = MutableStateFlow(SyncStatusSnapshot())
    val statusSnapshot: StateFlow<SyncStatusSnapshot> = _statusSnapshot.asStateFlow()

    private val _lastDecision = MutableStateFlow<SmartSyncDecision?>(null)
    val lastDecision: StateFlow<SmartSyncDecision?> = _lastDecision.asStateFlow()

    private val _lastAdvancedResult = MutableStateFlow<AdvancedSyncResult?>(null)
    val lastAdvancedResult: StateFlow<AdvancedSyncResult?> = _lastAdvancedResult.asStateFlow()

    private val syncMutex = Mutex()

    val pendingCount: Flow<Int> = userPreferences.uid.flatMapLatest { uid ->
        val ownerUid = uid.normalizedOwnerUid()
        if (ownerUid.isBlank()) {
            flowOf(0)
        } else {
            syncRecordDao.getUnsyncedCountFlow(ownerUid)
        }
    }

    fun getLastSyncTime(): Long {
        val key = syncTimeKey()
        return when {
            prefs.contains(key) -> prefs.getLong(key, 0L)
            prefs.contains(LEGACY_LAST_SYNC_TIME_KEY) -> prefs.getLong(LEGACY_LAST_SYNC_TIME_KEY, 0L)
            else -> 0L
        }
    }

    private fun saveLastSyncTime(time: Long) {
        saveLastSyncTime(userPreferences.getUidSync(), time)
    }

    private fun saveLastSyncTime(uid: String?, time: Long) {
        prefs.edit()
            .putLong(syncTimeKey(uid), time)
            .remove(LEGACY_LAST_SYNC_TIME_KEY)
            .apply()
    }

    suspend fun refreshStatusSnapshot(): SyncStatusSnapshot {
        val ownerUid = userPreferences.getUidSync().normalizedOwnerUid()
        val local = buildLocalStatusSnapshot(ownerUid)
        val isLoggedIn = userPreferences.isLoggedIn.first()
        val remoteResult = if (isLoggedIn) {
            runCatching { fetchRemoteStatusSnapshot() }
        } else {
            null
        }
        val remoteErrorMessage = if (!isLoggedIn) {
            "本地模式：登录后可开启云同步"
        } else {
            remoteResult?.exceptionOrNull()?.let { throwable ->
                val exception = throwable as? Exception
                    ?: IllegalStateException(throwable.message ?: "获取云端状态失败")
                Log.w(TAG, "Failed to load remote sync status", exception)
                resolveErrorMessage(exception)
            }
        }
        val snapshot = SyncStatusSnapshot(
            local = local,
            remote = remoteResult?.getOrNull(),
            remoteErrorMessage = remoteErrorMessage,
        )
        _statusSnapshot.value = snapshot
        return snapshot
    }

    suspend fun resetSyncStateForUser(uid: String? = userPreferences.getUidSync()) {
        val ownerUid = uid.normalizedOwnerUid()
        if (ownerUid.isBlank()) return

        userPreferences.clearSyncVersionState(ownerUid)
        saveLastSyncTime(ownerUid, 0L)
        enqueueFullLocalSnapshot(ownerUid = ownerUid, clearExisting = true)

        _syncState.value = SyncState.Idle
    }

    suspend fun clearLocalData(uid: String? = userPreferences.getUidSync()) {
        val ownerUid = uid.normalizedOwnerUid()
        prefs.edit()
            .remove(syncTimeKey(ownerUid))
            .remove(categoryAccountBackfillKey(ownerUid))
            .remove(LEGACY_LAST_SYNC_TIME_KEY)
            .apply()

        if (ownerUid.isNotBlank()) {
            userPreferences.clearSyncVersionState(ownerUid)
            syncRecordDao.deleteAll(ownerUid)
            billDao.deleteAll(ownerUid)
            categoryDao.deleteAll(ownerUid)
            accountDao.deleteAll(ownerUid)
        }
        _syncState.value = SyncState.Idle
    }

    suspend fun ensureCategoryAndAccountBackfillQueued(uid: String? = userPreferences.getUidSync()) {
        val ownerUid = uid.normalizedOwnerUid()
        if (ownerUid.isBlank()) return

        val repairKey = categoryAccountBackfillKey(ownerUid)
        if (prefs.getBoolean(repairKey, false)) return

        val queuedAt = System.currentTimeMillis()

        categoryDao.getAllCategoriesOnce(ownerUid).forEach { category ->
            val normalized = category.takeUnless { it.updatedAt <= 0L } ?: category.copy(updatedAt = queuedAt)
            if (normalized !== category) {
                categoryDao.upsertCategory(normalized)
            }
            syncRecordDao.insert(
                SyncRecordEntity(
                    ownerUid = ownerUid,
                    tableName = "categories",
                    recordId = normalized.id,
                    action = SyncAction.UPDATE.value,
                    createdAt = queuedAt,
                )
            )
        }

        accountDao.getAllAccountsOnce(ownerUid).forEach { account ->
            val normalized = account.takeUnless { it.updatedAt <= 0L } ?: account.copy(updatedAt = queuedAt)
            if (normalized !== account) {
                accountDao.upsertAccount(normalized)
            }
            syncRecordDao.insert(
                SyncRecordEntity(
                    ownerUid = ownerUid,
                    tableName = "accounts",
                    recordId = normalized.id,
                    action = SyncAction.UPDATE.value,
                    createdAt = queuedAt,
                )
            )
        }

        prefs.edit()
            .putBoolean(repairKey, true)
            .apply()
    }

    fun markCategoryAndAccountBackfillCompleted(uid: String? = userPreferences.getUidSync()) {
        val ownerUid = uid.normalizedOwnerUid()
        if (ownerUid.isBlank()) return

        prefs.edit()
            .putBoolean(categoryAccountBackfillKey(ownerUid), true)
            .apply()
    }

    suspend fun ensureSyncIdBackfilled(uid: String? = userPreferences.getUidSync()) {
        val ownerUid = uid.normalizedOwnerUid()
        if (ownerUid.isBlank()) return

        val backfillKey = "${SYNC_ID_BACKFILL_KEY}_$ownerUid"
        if (prefs.getBoolean(backfillKey, false)) return

        var count = 0

        billDao.getBillsWithEmptySyncId(ownerUid).forEach { bill ->
            billDao.upsertBill(bill.copy(syncId = UUID.randomUUID().toString()))
            count++
        }

        categoryDao.getCategoriesWithEmptySyncId(ownerUid).forEach { category ->
            categoryDao.upsertCategory(category.copy(syncId = UUID.randomUUID().toString()))
            count++
        }

        accountDao.getAccountsWithEmptySyncId(ownerUid).forEach { account ->
            accountDao.upsertAccount(account.copy(syncId = UUID.randomUUID().toString()))
            count++
        }

        if (count > 0) {
            Log.i(TAG, "Backfilled syncId for $count records (uid=$ownerUid)")
        }

        prefs.edit().putBoolean(backfillKey, true).apply()
    }

    suspend fun restoreFromServerForFirstLogin(uid: String? = userPreferences.getUidSync()): Boolean {
        val ownerUid = uid.normalizedOwnerUid()
        if (ownerUid.isBlank()) return false

        syncMutex.lock()
        try {
            _syncState.value = SyncState.Syncing

            val response = syncApi.pull(0)
            if (response.code != 0) {
                throw IllegalStateException(response.message)
            }
            val data = response.data ?: throw IllegalStateException("同步响应为空")

            clearLocalData(ownerUid)

            data.upsertCategories.forEach { categoryDto ->
                categoryDao.upsertCategory(categoryDto.toCategoryEntity(ownerUid))
            }

            data.upsertAccounts.forEach { accountDto ->
                accountDao.upsertAccount(accountDto.toAccountEntity(ownerUid))
            }

            data.upsertBills.forEach { billDto ->
                billDao.upsertBill(billDto.toBillEntity(ownerUid))
            }

            val hasRemoteData = data.upsertBills.isNotEmpty() ||
                data.upsertCategories.isNotEmpty() ||
                data.upsertAccounts.isNotEmpty()

            if (hasRemoteData) {
                saveLastSyncTime(ownerUid, data.serverTime.takeIf { it > 0L } ?: System.currentTimeMillis())
                userPreferences.saveLastPulledServerVersion(data.serverVersion, ownerUid)
                markCategoryAndAccountBackfillCompleted(ownerUid)
            }

            _syncState.value = SyncState.Success(System.currentTimeMillis())
            refreshStatusSnapshot()
            return hasRemoteData
        } catch (e: Exception) {
            _syncState.value = SyncState.Error(resolveErrorMessage(e))
            throw e
        } finally {
            syncMutex.unlock()
        }
    }

    suspend fun smartSync(): SmartSyncDecision? {
        if (!userPreferences.isLoggedIn.first()) {
            _syncState.value = SyncState.Error("请先登录后再使用云同步")
            return null
        }
        if (!syncMutex.tryLock()) return null
        try {
            _syncState.value = SyncState.Syncing

            val ownerUid = userPreferences.getUidSync().normalizedOwnerUid()
            if (ownerUid.isBlank()) {
                _syncState.value = SyncState.Success(System.currentTimeMillis())
                return null
            }

            val local = buildLocalStatusSnapshot(ownerUid)
            val remote = fetchRemoteStatusSnapshot()
            val decision = decideSmartSync(local = local, remote = remote)
            _lastDecision.value = decision
            _statusSnapshot.value = SyncStatusSnapshot(local = local, remote = remote)

            Log.i(TAG, "Smart sync decision=${decision.action} reason=${decision.reason}")

            val syncedAt = executeSmartSync(ownerUid = ownerUid, decision = decision)
            saveLastSyncTime(syncedAt)
            _syncState.value = SyncState.Success(syncedAt)
            val refreshed = refreshStatusSnapshot()
            _lastDecision.value = decision.copy(
                local = refreshed.local,
                remote = refreshed.remote ?: decision.remote,
                reason = "已完成：${decision.label}，本机与云端已刷新。",
            )
            return decision
        } catch (e: Exception) {
            _syncState.value = SyncState.Error(resolveErrorMessage(e))
            throw e
        } finally {
            syncMutex.unlock()
        }
    }

    suspend fun sync(direction: SyncDirection = SyncDirection.BOTH) {
        if (!userPreferences.isLoggedIn.first()) {
            _syncState.value = SyncState.Error("请先登录后再使用云同步")
            return
        }
        if (!syncMutex.tryLock()) return
        try {
            _syncState.value = SyncState.Syncing
            val syncedAt = when (direction) {
                SyncDirection.PUSH_ONLY -> overwriteCloud()
                SyncDirection.PULL_ONLY -> restoreFromCloud()
                SyncDirection.BOTH -> {
                    val pushResult = pushChanges()
                    val pullResult = pullChanges(authoritativeRemote = false)
                    pullResult.serverTime.takeIf { it > 0L }
                        ?: pushResult?.serverTime
                        ?: System.currentTimeMillis()
                }
            }
            saveLastSyncTime(syncedAt ?: System.currentTimeMillis())
            _syncState.value = SyncState.Success(syncedAt ?: System.currentTimeMillis())
            refreshStatusSnapshot()
        } catch (e: Exception) {
            _syncState.value = SyncState.Error(resolveErrorMessage(e))
            throw e
        } finally {
            syncMutex.unlock()
        }
    }

    private suspend fun overwriteCloud(): Long {
        val ownerUid = userPreferences.getUidSync().normalizedOwnerUid()
        if (ownerUid.isBlank()) return System.currentTimeMillis()

        val allBills = billDao.getAllBillsOnce(ownerUid).map { it.toBillDto() }
        val allCategories = categoryDao.getAllCategoriesOnce(ownerUid).map { it.toCategoryDto() }
        val allAccounts = accountDao.getAllAccountsOnce(ownerUid).map { it.toAccountDto() }

        val request = OverwriteCloudRequest(
            bills = allBills,
            categories = allCategories,
            accounts = allAccounts,
            deviceId = userPreferences.getDeviceId(),
        )

        val response = syncApi.overwriteCloud(request)
        if (response.code != 0) throw IllegalStateException(response.message)
        val data = response.data ?: throw IllegalStateException("覆盖云端响应为空")

        syncRecordDao.deleteAll(ownerUid)
        userPreferences.saveLastAckServerVersion(data.serverVersion, ownerUid)
        userPreferences.saveLastPulledServerVersion(data.serverVersion, ownerUid)

        Log.i(TAG, "Overwrite cloud done: v${data.serverVersion} bills=${data.billCount} categories=${data.categoryCount} accounts=${data.accountCount}")
        _lastAdvancedResult.value = AdvancedSyncResult(
            action = "用本机覆盖云端",
            timestamp = System.currentTimeMillis(),
            billCount = data.billCount,
            categoryCount = data.categoryCount,
            accountCount = data.accountCount,
        )
        return data.serverTime.takeIf { it > 0L } ?: System.currentTimeMillis()
    }

    private suspend fun restoreFromCloud(): Long {
        val ownerUid = userPreferences.getUidSync().normalizedOwnerUid()
        if (ownerUid.isBlank()) return System.currentTimeMillis()

        val response = syncApi.restoreLocal()
        if (response.code != 0) throw IllegalStateException(response.message)
        val data = response.data ?: throw IllegalStateException("恢复本机响应为空")

        clearLocalData(ownerUid)

        data.upsertCategories.forEach { categoryDao.upsertCategory(it.toCategoryEntity(ownerUid)) }
        data.upsertAccounts.forEach { accountDao.upsertAccount(it.toAccountEntity(ownerUid)) }
        data.upsertBills.forEach { billDao.upsertBill(it.toBillEntity(ownerUid)) }

        userPreferences.saveLastAckServerVersion(data.serverVersion, ownerUid)
        userPreferences.saveLastPulledServerVersion(data.serverVersion, ownerUid)
        markCategoryAndAccountBackfillCompleted(ownerUid)

        Log.i(TAG, "Restore from cloud done: v${data.serverVersion}")
        val restoreBillCount = data.upsertBills.size
        val restoreCategoryCount = data.upsertCategories.size
        val restoreAccountCount = data.upsertAccounts.size
        _lastAdvancedResult.value = AdvancedSyncResult(
            action = "从云端恢复本机",
            timestamp = System.currentTimeMillis(),
            billCount = restoreBillCount,
            categoryCount = restoreCategoryCount,
            accountCount = restoreAccountCount,
        )
        return data.serverTime.takeIf { it > 0L } ?: System.currentTimeMillis()
    }

    private suspend fun buildLocalStatusSnapshot(ownerUid: String): LocalSyncStatus {
        if (ownerUid.isBlank()) return LocalSyncStatus()

        val counts = SyncEntityCounts(
            billCount = billDao.countAll(ownerUid),
            categoryCount = categoryDao.countAll(ownerUid),
            accountCount = accountDao.countAll(ownerUid),
        )
        val pending = syncRecordDao.getUnsyncedCount(ownerUid)
        return LocalSyncStatus(
            ownerUid = ownerUid,
            hasData = counts.totalCount > 0,
            hasPendingChanges = pending > 0,
            pendingCount = pending,
            lastSyncTime = getLastSyncTime(),
            lastAckServerVersion = userPreferences.getLastAckServerVersionSync(ownerUid),
            lastPulledServerVersion = userPreferences.getLastPulledServerVersionSync(ownerUid),
            counts = counts,
        )
    }

    private suspend fun fetchRemoteStatusSnapshot(): RemoteSyncStatus {
        val response = syncApi.getStatus()
        if (response.code != 0) {
            throw IllegalStateException(response.message)
        }
        val data = response.data ?: throw IllegalStateException("同步状态响应为空")
        return data.toRemoteSyncStatus()
    }

    private fun decideSmartSync(
        local: LocalSyncStatus,
        remote: RemoteSyncStatus,
    ): SmartSyncDecision {
        val hasSyncBaseline = local.lastKnownServerVersion > 0
        val remoteChangedSinceKnownVersion = remote.serverVersion > local.lastKnownServerVersion

        val action = when {
            !local.hasData && remote.hasData -> SmartSyncAction.RESTORE_LOCAL_FROM_CLOUD
            local.hasData && !remote.hasData -> SmartSyncAction.INITIALIZE_CLOUD_FROM_LOCAL
            !hasSyncBaseline && local.hasData && remote.hasData -> SmartSyncAction.MERGE_LOCAL_AND_REMOTE
            !local.hasPendingChanges && !remoteChangedSinceKnownVersion -> SmartSyncAction.ALREADY_UP_TO_DATE
            local.hasPendingChanges && !remoteChangedSinceKnownVersion -> SmartSyncAction.PUSH_LOCAL_CHANGES
            !local.hasPendingChanges && remoteChangedSinceKnownVersion -> SmartSyncAction.PULL_REMOTE_CHANGES
            else -> SmartSyncAction.MERGE_LOCAL_AND_REMOTE
        }

        val reason = when (action) {
            SmartSyncAction.ALREADY_UP_TO_DATE ->
                "本机没有待同步记录，且云端版本 v${remote.serverVersion} 没有超过本机已知版本 v${local.lastKnownServerVersion}。"
            SmartSyncAction.RESTORE_LOCAL_FROM_CLOUD ->
                "当前设备没有本地数据，但云端已有 ${remote.counts.totalCount} 条记录，优先恢复到本机。"
            SmartSyncAction.INITIALIZE_CLOUD_FROM_LOCAL ->
                "本机已有 ${local.counts.totalCount} 条记录，但云端为空，先用本机数据初始化云端。"
            SmartSyncAction.PUSH_LOCAL_CHANGES ->
                "本机仍有 ${local.pendingCount} 条待同步记录，且云端版本仍停留在 v${remote.serverVersion}，没有超过本机已知版本。"
            SmartSyncAction.PULL_REMOTE_CHANGES ->
                "本机没有待同步记录，但云端版本已从 v${local.lastKnownServerVersion} 前进到 v${remote.serverVersion}，先拉取云端更新。"
            SmartSyncAction.MERGE_LOCAL_AND_REMOTE ->
                if (!hasSyncBaseline && local.hasData && remote.hasData) {
                    "本机和云端同时已有数据，但当前设备还没有可靠服务端版本基线，先执行双向合并避免直接覆盖任一端。"
                } else {
                    "本机待同步记录与云端新版本同时存在，执行双向合并以收口双方增量。"
                }
        }

        return SmartSyncDecision(
            action = action,
            reason = reason,
            local = local,
            remote = remote,
        )
    }

    private suspend fun executeSmartSync(
        ownerUid: String,
        decision: SmartSyncDecision,
    ): Long {
        return when (decision.action) {
            SmartSyncAction.ALREADY_UP_TO_DATE -> System.currentTimeMillis()
            SmartSyncAction.RESTORE_LOCAL_FROM_CLOUD -> {
                syncRecordDao.deleteAll(ownerUid)
                pullChanges(authoritativeRemote = true, sinceVersionOverride = 0).syncedAtOrNow()
            }
            SmartSyncAction.INITIALIZE_CLOUD_FROM_LOCAL -> {
                enqueueFullLocalSnapshot(ownerUid = ownerUid, clearExisting = true)
                pushChanges()?.syncedAtOrNow() ?: System.currentTimeMillis()
            }
            SmartSyncAction.PUSH_LOCAL_CHANGES -> {
                pushChanges()?.syncedAtOrNow() ?: System.currentTimeMillis()
            }
            SmartSyncAction.PULL_REMOTE_CHANGES -> pullChanges(authoritativeRemote = true).syncedAtOrNow()
            SmartSyncAction.MERGE_LOCAL_AND_REMOTE -> {
                if (!decision.local.hasPendingChanges && decision.local.lastKnownServerVersion <= 0) {
                    enqueueFullLocalSnapshot(ownerUid = ownerUid, clearExisting = true)
                }
                val pushResult = pushChanges()
                val pullResult = pullChanges(authoritativeRemote = false)
                pullResult.serverTime.takeIf { it > 0L }
                    ?: pushResult?.serverTime
                    ?: System.currentTimeMillis()
            }
        }
    }

    private suspend fun pushChanges(): com.diandian.bookkeeping.core.network.model.SyncResponse? {
        val ownerUid = userPreferences.getUidSync().normalizedOwnerUid()
        if (ownerUid.isBlank()) return null

        val unsyncedRecords = syncRecordDao.getUnsyncedRecords(ownerUid)
        if (unsyncedRecords.isEmpty()) return null

        val latest = unsyncedRecords
            .groupBy { "${it.tableName}:${it.recordId}" }
            .mapValues { (_, records) -> records.maxByOrNull { it.id }!! }
            .values

        val billsToSync = mutableListOf<BillDto>()
        val categoriesToSync = mutableListOf<CategoryDto>()
        val accountsToSync = mutableListOf<AccountDto>()
        val deletedBills = mutableListOf<DeletedRecordDto>()
        val deletedCategories = mutableListOf<DeletedRecordDto>()
        val deletedAccounts = mutableListOf<DeletedRecordDto>()
        val deletedBillIds = mutableListOf<Long>()
        val deletedCategoryIds = mutableListOf<Long>()
        val deletedAccountIds = mutableListOf<Long>()

        for (record in latest) {
            when {
                record.tableName == "bills" && record.action != 2 -> {
                    billDao.getBillById(ownerUid, record.recordId)?.let { entity ->
                        billsToSync.add(entity.toBillDto())
                    }
                }
                record.tableName == "bills" && record.action == 2 -> {
                    deletedBills.add(DeletedRecordDto(id = record.recordId, deletedAt = record.createdAt))
                    deletedBillIds.add(record.recordId)
                }
                record.tableName == "categories" && record.action != 2 -> {
                    categoryDao.getCategoryById(ownerUid, record.recordId)?.let { entity ->
                        categoriesToSync.add(entity.toCategoryDto())
                    }
                }
                record.tableName == "categories" && record.action == 2 -> {
                    deletedCategories.add(DeletedRecordDto(id = record.recordId, deletedAt = record.createdAt))
                    deletedCategoryIds.add(record.recordId)
                }
                record.tableName == "accounts" && record.action != 2 -> {
                    accountDao.getAccountById(ownerUid, record.recordId)?.let { entity ->
                        accountsToSync.add(entity.toAccountDto())
                    }
                }
                record.tableName == "accounts" && record.action == 2 -> {
                    deletedAccounts.add(DeletedRecordDto(id = record.recordId, deletedAt = record.createdAt))
                    deletedAccountIds.add(record.recordId)
                }
            }
        }

        val request = SyncRequest(
            bills = billsToSync,
            categories = categoriesToSync,
            accounts = accountsToSync,
            deletedBills = deletedBills,
            deletedCategories = deletedCategories,
            deletedAccounts = deletedAccounts,
            deletedBillIds = deletedBillIds,
            deletedCategoryIds = deletedCategoryIds,
            deletedAccountIds = deletedAccountIds,
            lastSyncTime = getLastSyncTime(),
            baseServerVersion = userPreferences.getLastAckServerVersionSync(ownerUid),
            deviceId = userPreferences.getDeviceId(),
        )

        val response = syncApi.push(request)
        if (response.code != 0) {
            throw IllegalStateException(response.message)
        }
        val data = response.data ?: throw IllegalStateException("同步响应为空")

        for (record in unsyncedRecords) {
            syncRecordDao.markSynced(ownerUid, record.id)
        }
        syncRecordDao.deleteSyncedRecords(ownerUid)
        userPreferences.saveLastAckServerVersion(data.serverVersion, ownerUid)
        return data
    }

    private suspend fun pullChanges(
        authoritativeRemote: Boolean,
        sinceVersionOverride: Int? = null,
    ): com.diandian.bookkeeping.core.network.model.SyncResponse {
        val ownerUid = userPreferences.getUidSync().normalizedOwnerUid()
        if (ownerUid.isBlank()) {
            return com.diandian.bookkeeping.core.network.model.SyncResponse()
        }

        val sinceVersion = sinceVersionOverride ?: userPreferences.getLastPulledServerVersionSync(ownerUid)
        val response = syncApi.pull(sinceVersion)
        if (response.code != 0) {
            throw IllegalStateException(response.message)
        }
        val data = response.data ?: throw IllegalStateException("同步响应为空")

        for (billDto in data.upsertBills) {
            mergePulledBill(ownerUid, billDto, authoritativeRemote)
        }

        for (categoryDto in data.upsertCategories) {
            mergePulledCategory(ownerUid, categoryDto, authoritativeRemote)
        }

        for (accountDto in data.upsertAccounts) {
            mergePulledAccount(ownerUid, accountDto, authoritativeRemote)
        }

        applyPulledDeletes(
            ownerUid = ownerUid,
            tableName = "bills",
            ids = data.deletedBillIds,
            authoritativeRemote = authoritativeRemote,
        ) { id ->
            billDao.deleteById(ownerUid, id)
        }
        applyPulledDeletes(
            ownerUid = ownerUid,
            tableName = "categories",
            ids = data.deletedCategoryIds,
            authoritativeRemote = authoritativeRemote,
        ) { id ->
            categoryDao.deleteById(ownerUid, id)
        }
        applyPulledDeletes(
            ownerUid = ownerUid,
            tableName = "accounts",
            ids = data.deletedAccountIds,
            authoritativeRemote = authoritativeRemote,
        ) { id ->
            accountDao.deleteById(ownerUid, id)
        }

        userPreferences.saveLastPulledServerVersion(data.serverVersion, ownerUid)
        return data
    }

    private suspend fun enqueueFullLocalSnapshot(
        ownerUid: String,
        clearExisting: Boolean,
    ) {
        if (clearExisting) {
            syncRecordDao.deleteAll(ownerUid)
        }

        val queuedAt = System.currentTimeMillis()

        categoryDao.getAllCategoriesOnce(ownerUid).forEach { category ->
            syncRecordDao.insert(
                SyncRecordEntity(
                    ownerUid = ownerUid,
                    tableName = "categories",
                    recordId = category.id,
                    action = SyncAction.UPDATE.value,
                    createdAt = queuedAt,
                )
            )
        }

        accountDao.getAllAccountsOnce(ownerUid).forEach { account ->
            syncRecordDao.insert(
                SyncRecordEntity(
                    ownerUid = ownerUid,
                    tableName = "accounts",
                    recordId = account.id,
                    action = SyncAction.UPDATE.value,
                    createdAt = queuedAt,
                )
            )
        }

        billDao.getAllBillsOnce(ownerUid).forEach { bill ->
            syncRecordDao.insert(
                SyncRecordEntity(
                    ownerUid = ownerUid,
                    tableName = "bills",
                    recordId = bill.id,
                    action = SyncAction.UPDATE.value,
                    createdAt = queuedAt,
                )
            )
        }
    }

    private suspend fun mergePulledBill(
        ownerUid: String,
        billDto: BillDto,
        authoritativeRemote: Boolean,
    ) {
        val local = findLocalBill(ownerUid, billDto)
        if (local == null || billDto.updatedAt >= local.updatedAt) {
            billDao.upsertBill(billDto.toBillEntity(ownerUid))
            if (authoritativeRemote) {
                syncRecordDao.deleteByRecord(ownerUid, "bills", billDto.id)
            }
        }
    }

    private suspend fun mergePulledCategory(
        ownerUid: String,
        categoryDto: CategoryDto,
        authoritativeRemote: Boolean,
    ) {
        val local = findLocalCategory(ownerUid, categoryDto)
        if (local == null || categoryDto.updatedAt >= local.updatedAt) {
            categoryDao.upsertCategory(categoryDto.toCategoryEntity(ownerUid))
            if (authoritativeRemote) {
                syncRecordDao.deleteByRecord(ownerUid, "categories", categoryDto.id)
            }
        }
    }

    private suspend fun mergePulledAccount(
        ownerUid: String,
        accountDto: AccountDto,
        authoritativeRemote: Boolean,
    ) {
        val local = findLocalAccount(ownerUid, accountDto)
        if (local == null || accountDto.updatedAt >= local.updatedAt) {
            accountDao.upsertAccount(accountDto.toAccountEntity(ownerUid))
            if (authoritativeRemote) {
                syncRecordDao.deleteByRecord(ownerUid, "accounts", accountDto.id)
            }
        }
    }

    private suspend fun findLocalBill(ownerUid: String, dto: BillDto): BillEntity? {
        if (dto.syncId.isNotBlank()) {
            billDao.getBillBySyncId(ownerUid, dto.syncId)?.let { return it }
        }
        return billDao.getBillById(ownerUid, dto.id)
    }

    private suspend fun findLocalCategory(ownerUid: String, dto: CategoryDto): CategoryEntity? {
        if (dto.syncId.isNotBlank()) {
            categoryDao.getCategoryBySyncId(ownerUid, dto.syncId)?.let { return it }
        }
        return categoryDao.getCategoryById(ownerUid, dto.id)
    }

    private suspend fun findLocalAccount(ownerUid: String, dto: AccountDto): AccountEntity? {
        if (dto.syncId.isNotBlank()) {
            accountDao.getAccountBySyncId(ownerUid, dto.syncId)?.let { return it }
        }
        return accountDao.getAccountById(ownerUid, dto.id)
    }

    private suspend fun applyPulledDeletes(
        ownerUid: String,
        tableName: String,
        ids: List<Long>,
        authoritativeRemote: Boolean,
        deleteLocal: suspend (Long) -> Unit,
    ) {
        ids.distinct().forEach { id ->
            deleteLocal(id)
            if (authoritativeRemote) {
                syncRecordDao.deleteByRecord(ownerUid, tableName, id)
            }
        }
    }

    private fun BillEntity.toBillDto() = BillDto(
        id = id, type = type, amount = amount, categoryId = categoryId,
        accountId = accountId, targetAccountId = targetAccountId,
        note = note, excludeFromIncomeExpense = excludeFromIncomeExpense,
        date = date, createdAt = createdAt, updatedAt = updatedAt,
        syncId = syncId,
        entityId = entityId, mealType = mealType, partySize = partySize, city = city, scene = scene,
    )

    private fun BillDto.toBillEntity(ownerUid: String) = BillEntity(
        ownerUid = ownerUid,
        id = id, type = type, amount = amount, categoryId = categoryId,
        accountId = accountId, targetAccountId = targetAccountId,
        note = note, excludeFromIncomeExpense = excludeFromIncomeExpense,
        date = date, createdAt = createdAt, updatedAt = updatedAt,
        syncId = syncId,
        entityId = entityId, mealType = mealType, partySize = partySize, city = city, scene = scene,
    )

    private fun CategoryEntity.toCategoryDto() = CategoryDto(
        id = id, name = name, icon = icon, type = type,
        sortOrder = sortOrder, isDefault = isDefault, parentId = parentId,
        updatedAt = updatedAt, syncId = syncId,
    )

    private fun CategoryDto.toCategoryEntity(ownerUid: String) = CategoryEntity(
        ownerUid = ownerUid,
        id = id, name = name, icon = icon, type = type,
        sortOrder = sortOrder, isDefault = isDefault, parentId = parentId,
        updatedAt = updatedAt, syncId = syncId,
    )

    private fun AccountEntity.toAccountDto() = AccountDto(
        id = id, name = name, icon = icon,
        balance = balance, sortOrder = sortOrder,
        updatedAt = updatedAt, syncId = syncId,
    )

    private fun AccountDto.toAccountEntity(ownerUid: String) = AccountEntity(
        ownerUid = ownerUid,
        id = id, name = name, icon = icon,
        balance = balance, sortOrder = sortOrder,
        updatedAt = updatedAt, syncId = syncId,
    )

    private fun SyncStatusDto.toRemoteSyncStatus() = RemoteSyncStatus(
        serverVersion = serverVersion,
        lastUpdated = lastUpdated,
        hasData = hasData,
        counts = SyncEntityCounts(
            billCount = counts.billCount,
            categoryCount = counts.categoryCount,
            accountCount = counts.accountCount,
        ),
    )

    private fun com.diandian.bookkeeping.core.network.model.SyncResponse.syncedAtOrNow(): Long {
        return serverTime.takeIf { it > 0L } ?: System.currentTimeMillis()
    }

    private suspend fun resolveErrorMessage(error: Exception): String {
        return when (error) {
            is HttpException -> {
                if (error.code() == 401) {
                    userPreferences.clear()
                    "登录已失效，请重新登录"
                } else {
                    error.message().takeUnless { it.isNullOrBlank() }
                        ?: "同步失败（HTTP ${error.code()}）"
                }
            }
            is IOException -> "网络连接失败，请检查网络后重试"
            else -> error.message ?: "同步失败"
        }
    }

    private fun syncTimeKey(uid: String? = userPreferences.getUidSync()): String {
        val normalizedUid = uid.normalizedOwnerUid()
        return if (normalizedUid.isBlank()) {
            LEGACY_LAST_SYNC_TIME_KEY
        } else {
            "${LEGACY_LAST_SYNC_TIME_KEY}_$normalizedUid"
        }
    }

    private fun categoryAccountBackfillKey(uid: String): String =
        "${CATEGORY_ACCOUNT_BACKFILL_KEY}_${uid.normalizedOwnerUid()}"

    private fun String?.normalizedOwnerUid(): String = this?.trim().orEmpty()
}
