package com.diandian.bookkeeping.core.data.local

import com.diandian.bookkeeping.core.data.settings.UserPreferences
import com.diandian.bookkeeping.core.database.DefaultDataProvider
import com.diandian.bookkeeping.core.database.dao.AccountDao
import com.diandian.bookkeeping.core.database.dao.BillDao
import com.diandian.bookkeeping.core.database.dao.CategoryDao
import com.diandian.bookkeeping.core.database.dao.SyncRecordDao
import com.diandian.bookkeeping.core.database.entity.CategoryEntity
import com.diandian.bookkeeping.core.database.entity.SyncRecordEntity
import com.diandian.bookkeeping.core.model.Category
import java.util.UUID
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock

@Singleton
class UserScopedLocalDataManager @Inject constructor(
    private val userPreferences: UserPreferences,
    private val billDao: BillDao,
    private val categoryDao: CategoryDao,
    private val accountDao: AccountDao,
    private val syncRecordDao: SyncRecordDao,
) {
    private val ensureMutex = Mutex()

    suspend fun ensureCurrentUserDataScope() {
        ensureUserDataScope(userPreferences.getUidSync())
    }

    suspend fun ensureUserDataScope(uid: String?) {
        val ownerUid = uid?.trim().orEmpty()
        if (ownerUid.isBlank()) return

        ensureMutex.withLock {
            claimUserDataScopeLocked(ownerUid)
            ensureDefaultDataLocked(ownerUid)
        }
    }

    suspend fun ensureDefaultDataForUser(uid: String?) {
        val ownerUid = uid?.trim().orEmpty()
        if (ownerUid.isBlank()) return

        ensureMutex.withLock {
            ensureDefaultDataLocked(ownerUid)
        }
    }

    suspend fun hasLocalDataForUser(uid: String?): Boolean {
        val ownerUid = uid?.trim().orEmpty()
        if (ownerUid.isBlank()) return false

        return ensureMutex.withLock {
            billDao.getAllBillsOnce(ownerUid).isNotEmpty() ||
                categoryDao.getAllCategoriesOnce(ownerUid).isNotEmpty() ||
                accountDao.getAllAccountsOnce(ownerUid).isNotEmpty()
        }
    }

    suspend fun hasLocalBillsForUser(uid: String?): Boolean {
        val ownerUid = uid?.trim().orEmpty()
        if (ownerUid.isBlank()) return false
        return billDao.getAllBillsOnce(ownerUid).isNotEmpty()
    }

    private suspend fun claimUserDataScopeLocked(ownerUid: String) {
        billDao.deleteUnownedDuplicates(ownerUid)
        categoryDao.deleteUnownedDuplicates(ownerUid)
        accountDao.deleteUnownedDuplicates(ownerUid)

        billDao.claimUnownedData(ownerUid)
        categoryDao.claimUnownedData(ownerUid)
        accountDao.claimUnownedData(ownerUid)
        syncRecordDao.claimUnownedData(ownerUid)
    }

    private suspend fun ensureDefaultDataLocked(ownerUid: String) {
        ensureDefaultCategories(ownerUid)
        ensureDefaultAccounts(ownerUid)
    }

    private suspend fun ensureDefaultCategories(ownerUid: String) {
        val existing = categoryDao.getAllCategoriesOnce(ownerUid)
        if (existing.isEmpty()) {
            seedDefaultCategoryTree(ownerUid)
            return
        }

        backfillDefaultSubcategories(ownerUid, existing)
    }

    private suspend fun ensureDefaultAccounts(ownerUid: String) {
        if (accountDao.getAllAccountsOnce(ownerUid).isNotEmpty()) return
    }

    private suspend fun seedDefaultCategoryTree(ownerUid: String) {
        val now = System.currentTimeMillis()
        var nextId = categoryDao.getMaxId(ownerUid)
        DefaultDataProvider.getDefaultCategorySeeds().forEach { seed ->
            nextId += 1
            val rootId = nextId
            insertDefaultCategory(
                ownerUid = ownerUid,
                category = CategoryEntity(
                    ownerUid = ownerUid,
                    id = rootId,
                    name = seed.name,
                    icon = seed.icon,
                    type = seed.type,
                    sortOrder = seed.sortOrder,
                    isDefault = true,
                    parentId = Category.ROOT_PARENT_ID,
                    updatedAt = now,
                ),
                now = now,
            )
            seed.children.forEach { child ->
                nextId += 1
                insertDefaultCategory(
                    ownerUid = ownerUid,
                    category = CategoryEntity(
                        ownerUid = ownerUid,
                        id = nextId,
                        name = child.name,
                        icon = child.icon,
                        type = seed.type,
                        sortOrder = child.sortOrder,
                        isDefault = true,
                        parentId = rootId,
                        updatedAt = now,
                    ),
                    now = now,
                )
            }
        }
    }

    private suspend fun backfillDefaultSubcategories(
        ownerUid: String,
        existing: List<CategoryEntity>,
    ) {
        val roots = existing
            .filter { it.parentId == Category.ROOT_PARENT_ID }
            .associateBy { RootSeedKey(type = it.type, name = it.name) }
        val existingChildren = existing
            .filter { it.parentId != Category.ROOT_PARENT_ID }
            .map { ChildSeedKey(parentId = it.parentId, name = it.name) }
            .toMutableSet()

        val now = System.currentTimeMillis()
        var nextId = categoryDao.getMaxId(ownerUid)
        DefaultDataProvider.getDefaultCategorySeeds().forEach { seed ->
            val root = roots[RootSeedKey(type = seed.type, name = seed.name)] ?: return@forEach
            seed.children.forEach { child ->
                val childKey = ChildSeedKey(parentId = root.id, name = child.name)
                if (childKey in existingChildren) return@forEach

                nextId += 1
                insertDefaultCategory(
                    ownerUid = ownerUid,
                    category = CategoryEntity(
                        ownerUid = ownerUid,
                        id = nextId,
                        name = child.name,
                        icon = child.icon,
                        type = seed.type,
                        sortOrder = child.sortOrder,
                        isDefault = true,
                        parentId = root.id,
                        updatedAt = now,
                    ),
                    now = now,
                )
                existingChildren += childKey
            }
        }
    }

    private suspend fun insertDefaultCategory(
        ownerUid: String,
        category: CategoryEntity,
        now: Long,
    ) {
        val syncId = UUID.randomUUID().toString()
        categoryDao.insert(category.copy(syncId = syncId))
        syncRecordDao.insert(
            SyncRecordEntity(
                ownerUid = ownerUid,
                tableName = "categories",
                recordId = category.id,
                action = 0,
                createdAt = now,
                mutationId = UUID.randomUUID().toString(),
                recordSyncId = syncId,
                baseServerVersion = userPreferences.getLastAckServerVersionSync(ownerUid),
                deviceId = userPreferences.getDeviceId(),
            )
        )
    }

    private data class RootSeedKey(
        val type: Int,
        val name: String,
    )

    private data class ChildSeedKey(
        val parentId: Long,
        val name: String,
    )
}
