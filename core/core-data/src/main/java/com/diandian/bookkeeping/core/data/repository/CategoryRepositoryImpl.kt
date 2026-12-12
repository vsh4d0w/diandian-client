package com.diandian.bookkeeping.core.data.repository

import com.diandian.bookkeeping.core.data.settings.UserPreferences
import com.diandian.bookkeeping.core.database.DefaultDataProvider
import com.diandian.bookkeeping.core.database.dao.CategoryDao
import com.diandian.bookkeeping.core.database.dao.SyncRecordDao
import com.diandian.bookkeeping.core.database.entity.CategoryEntity
import com.diandian.bookkeeping.core.database.entity.SyncRecordEntity
import com.diandian.bookkeeping.core.model.BillType
import com.diandian.bookkeeping.core.model.Category
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import java.util.UUID
import javax.inject.Inject

@OptIn(ExperimentalCoroutinesApi::class)
class CategoryRepositoryImpl @Inject constructor(
    private val categoryDao: CategoryDao,
    private val syncRecordDao: SyncRecordDao,
    private val userPreferences: UserPreferences,
) : CategoryRepository {

    override fun getAllCategories(): Flow<List<Category>> =
        userPreferences.uid.flatMapLatest { uid ->
            val ownerUid = uid.normalizedOwnerUid()
            if (ownerUid.isBlank()) {
                flowOf(emptyList())
            } else {
                categoryDao.getAllCategories(ownerUid)
            }
        }.map { list -> list.map { it.toModel() }.sortedForDisplayAcrossTypes() }

    override fun getCategoriesByType(type: BillType): Flow<List<Category>> =
        userPreferences.uid.flatMapLatest { uid ->
            val ownerUid = uid.normalizedOwnerUid()
            if (ownerUid.isBlank()) {
                flowOf(emptyList())
            } else {
                categoryDao.getCategoriesByType(ownerUid, type.value)
            }
        }.map { list -> list.map { it.toModel() }.sortedForDisplay() }

    override suspend fun getCategoryById(id: Long): Category? =
        categoryDao.getCategoryById(currentOwnerUid(), id)?.toModel()

    override suspend fun insertCategory(category: Category): Long {
        val ownerUid = currentOwnerUid()
        val now = System.currentTimeMillis()
        val id = if (category.id > 0L) category.id else categoryDao.getMaxId(ownerUid) + 1
        val syncId = category.syncId.ifBlank { UUID.randomUUID().toString() }
        val entity = category.toEntity(ownerUid).copy(id = id, syncId = syncId, updatedAt = now)
        categoryDao.insert(entity)
        syncRecordDao.insert(
            SyncRecordEntity(
                ownerUid = ownerUid,
                tableName = "categories",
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

    override suspend fun updateCategory(category: Category) {
        val ownerUid = currentOwnerUid()
        val now = System.currentTimeMillis()
        val entity = category.toEntity(ownerUid).copy(updatedAt = now)
        categoryDao.update(entity)
        syncRecordDao.insert(
            SyncRecordEntity(
                ownerUid = ownerUid,
                tableName = "categories",
                recordId = category.id,
                action = 1,
                createdAt = now,
                mutationId = UUID.randomUUID().toString(),
                recordSyncId = category.syncId,
                baseServerVersion = userPreferences.getLastAckServerVersionSync(ownerUid),
                deviceId = userPreferences.getDeviceId(),
            )
        )
    }

    override suspend fun deleteCategory(category: Category) {
        val ownerUid = currentOwnerUid()
        val now = System.currentTimeMillis()
        categoryDao.delete(category.toEntity(ownerUid))
        syncRecordDao.insert(
            SyncRecordEntity(
                ownerUid = ownerUid,
                tableName = "categories",
                recordId = category.id,
                action = 2,
                createdAt = now,
                mutationId = UUID.randomUUID().toString(),
                recordSyncId = category.syncId,
                baseServerVersion = userPreferences.getLastAckServerVersionSync(ownerUid),
                deviceId = userPreferences.getDeviceId(),
            )
        )
    }

    override suspend fun initDefaultCategories() {
        val ownerUid = currentOwnerUid()
        if (ownerUid.isBlank()) return

        val existing = categoryDao.getAllCategories(ownerUid).first()
        if (existing.isEmpty()) {
            val now = System.currentTimeMillis()
            var nextId = categoryDao.getMaxId(ownerUid)
            DefaultDataProvider.getDefaultCategorySeeds().forEach { seed ->
                nextId += 1
                val rootId = nextId
                val syncId = UUID.randomUUID().toString()
                categoryDao.insert(
                    CategoryEntity(
                        ownerUid = ownerUid,
                        id = rootId,
                        name = seed.name,
                        icon = seed.icon,
                        type = seed.type,
                        sortOrder = seed.sortOrder,
                        isDefault = true,
                        parentId = Category.ROOT_PARENT_ID,
                        updatedAt = now,
                        syncId = syncId,
                    )
                )
                syncRecordDao.insert(
                    SyncRecordEntity(
                        ownerUid = ownerUid,
                        tableName = "categories",
                        recordId = rootId,
                        action = 0,
                        createdAt = now,
                        mutationId = UUID.randomUUID().toString(),
                        recordSyncId = syncId,
                        baseServerVersion = userPreferences.getLastAckServerVersionSync(ownerUid),
                        deviceId = userPreferences.getDeviceId(),
                    )
                )
                seed.children.forEach { child ->
                    nextId += 1
                    val childSyncId = UUID.randomUUID().toString()
                    categoryDao.insert(
                        CategoryEntity(
                            ownerUid = ownerUid,
                            id = nextId,
                            name = child.name,
                            icon = child.icon,
                            type = seed.type,
                            sortOrder = child.sortOrder,
                            isDefault = true,
                            parentId = rootId,
                            updatedAt = now,
                            syncId = childSyncId,
                        )
                    )
                    syncRecordDao.insert(
                        SyncRecordEntity(
                            ownerUid = ownerUid,
                            tableName = "categories",
                            recordId = nextId,
                            action = 0,
                            createdAt = now,
                            mutationId = UUID.randomUUID().toString(),
                            recordSyncId = childSyncId,
                            baseServerVersion = userPreferences.getLastAckServerVersionSync(ownerUid),
                            deviceId = userPreferences.getDeviceId(),
                        )
                    )
                }
            }
        }
    }

    override suspend fun getMaxSortOrder(type: BillType, parentId: Long): Int =
        categoryDao.getMaxSortOrder(currentOwnerUid(), type.value, parentId) ?: 0

    override suspend fun swapSortOrder(category1: Category, category2: Category) {
        val ownerUid = currentOwnerUid()
        val now = System.currentTimeMillis()
        val sort1 = category1.sortOrder
        val sort2 = category2.sortOrder
        categoryDao.update(category1.toEntity(ownerUid).copy(sortOrder = sort2, updatedAt = now))
        categoryDao.update(category2.toEntity(ownerUid).copy(sortOrder = sort1, updatedAt = now))
        syncRecordDao.insert(
            SyncRecordEntity(
                ownerUid = ownerUid,
                tableName = "categories",
                recordId = category1.id,
                action = 1,
                createdAt = now,
            )
        )
        syncRecordDao.insert(
            SyncRecordEntity(
                ownerUid = ownerUid,
                tableName = "categories",
                recordId = category2.id,
                action = 1,
                createdAt = now,
            )
        )
    }

    private fun CategoryEntity.toModel(): Category = Category(
        id = id,
        name = name,
        icon = icon,
        type = BillType.fromValue(type),
        sortOrder = sortOrder,
        isDefault = isDefault,
        parentId = parentId,
        updatedAt = updatedAt,
        syncId = syncId,
    )

    private fun Category.toEntity(ownerUid: String): CategoryEntity = CategoryEntity(
        ownerUid = ownerUid,
        id = id,
        name = name,
        icon = icon,
        type = type.value,
        sortOrder = sortOrder,
        isDefault = isDefault,
        parentId = parentId,
        updatedAt = updatedAt,
        syncId = syncId,
    )

    private fun currentOwnerUid(): String = userPreferences.getUidSync().normalizedOwnerUid()

    private fun String?.normalizedOwnerUid(): String = this?.trim().orEmpty()

    private fun List<Category>.sortedForDisplayAcrossTypes(): List<Category> {
        return listOf(BillType.EXPENSE, BillType.INCOME).flatMap { type ->
            filter { it.type == type }.sortedForDisplay()
        }
    }

    private fun List<Category>.sortedForDisplay(): List<Category> {
        val roots = filter { it.isPrimary }
            .sortedWith(compareBy<Category> { it.sortOrder }.thenBy { it.id })
        val childrenByParent = filter { it.isSecondary }
            .groupBy { it.parentId }
            .mapValues { (_, items) ->
                items.sortedWith(compareBy<Category> { it.sortOrder }.thenBy { it.id })
            }
        val orphanChildren = filter { it.isSecondary && roots.none { root -> root.id == it.parentId } }
            .sortedWith(compareBy<Category> { it.sortOrder }.thenBy { it.id })

        return buildList {
            roots.forEach { root ->
                add(root)
                addAll(childrenByParent[root.id].orEmpty())
            }
            addAll(orphanChildren)
        }
    }
}
