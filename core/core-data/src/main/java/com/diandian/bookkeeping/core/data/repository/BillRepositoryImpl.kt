package com.diandian.bookkeeping.core.data.repository

import com.diandian.bookkeeping.core.data.settings.UserPreferences
import com.diandian.bookkeeping.core.database.dao.BillDao
import com.diandian.bookkeeping.core.database.dao.CategoryDao
import com.diandian.bookkeeping.core.database.dao.SyncRecordDao
import com.diandian.bookkeeping.core.database.entity.BillEntity
import com.diandian.bookkeeping.core.database.entity.CategoryEntity
import com.diandian.bookkeeping.core.database.entity.SyncRecordEntity
import com.diandian.bookkeeping.core.model.Bill
import com.diandian.bookkeeping.core.model.BillType
import com.diandian.bookkeeping.core.model.Category
import com.diandian.bookkeeping.core.model.CategoryStatistic
import com.diandian.bookkeeping.core.model.CategoryStatisticLevel
import com.diandian.bookkeeping.core.model.DailyAmount
import com.diandian.bookkeeping.core.model.MonthlyAmount
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import java.util.UUID
import javax.inject.Inject

@OptIn(ExperimentalCoroutinesApi::class)
class BillRepositoryImpl @Inject constructor(
    private val billDao: BillDao,
    private val categoryDao: CategoryDao,
    private val syncRecordDao: SyncRecordDao,
    private val userPreferences: UserPreferences,
) : BillRepository {

    override fun getAllBills(): Flow<List<Bill>> =
        userPreferences.uid.flatMapLatest { uid ->
            val ownerUid = uid.normalizedOwnerUid()
            if (ownerUid.isBlank()) {
                flowOf(emptyList())
            } else {
                billDao.getAllBills(ownerUid)
            }
        }.map { list -> list.map { it.toModel() } }

    override fun getBillsByDateRange(startDate: Long, endDate: Long): Flow<List<Bill>> =
        userPreferences.uid.flatMapLatest { uid ->
            val ownerUid = uid.normalizedOwnerUid()
            if (ownerUid.isBlank()) {
                flowOf(emptyList())
            } else {
                billDao.getBillsByDateRange(ownerUid, startDate, endDate)
            }
        }.map { list -> list.map { it.toModel() } }

    override fun getTotalByTypeAndDateRange(
        type: BillType,
        startDate: Long,
        endDate: Long,
    ): Flow<Long> =
        userPreferences.uid.flatMapLatest { uid ->
            val ownerUid = uid.normalizedOwnerUid()
            if (ownerUid.isBlank()) {
                flowOf(0L)
            } else {
                billDao.getTotalByTypeAndDateRange(ownerUid, type.value, startDate, endDate)
                    .map { it ?: 0L }
            }
        }

    override fun searchBills(keyword: String): Flow<List<Bill>> =
        userPreferences.uid.flatMapLatest { uid ->
            val ownerUid = uid.normalizedOwnerUid()
            if (ownerUid.isBlank()) {
                flowOf(emptyList())
            } else {
                billDao.searchBills(ownerUid, keyword)
            }
        }.map { list -> list.map { it.toModel() } }

    override fun searchBillsAdvanced(
        keyword: String?,
        type: BillType?,
        categoryId: Long?,
        accountId: Long?,
        minAmount: Long?,
        maxAmount: Long?,
        startDate: Long?,
        endDate: Long?,
    ): Flow<List<Bill>> =
        userPreferences.uid.flatMapLatest { uid ->
            val ownerUid = uid.normalizedOwnerUid()
            if (ownerUid.isBlank()) {
                flowOf(emptyList())
            } else {
                billDao.searchBillsAdvanced(
                    ownerUid = ownerUid,
                    keyword = keyword,
                    type = type?.value,
                    categoryId = categoryId,
                    accountId = accountId,
                    minAmount = minAmount,
                    maxAmount = maxAmount,
                    startDate = startDate,
                    endDate = endDate,
                )
            }
        }.map { list -> list.map { it.toModel() } }

    override fun getCategoryTotals(
        type: BillType,
        startDate: Long,
        endDate: Long,
        level: CategoryStatisticLevel,
    ): Flow<List<CategoryStatistic>> =
        userPreferences.uid.flatMapLatest { uid ->
            val ownerUid = uid.normalizedOwnerUid()
            if (ownerUid.isBlank()) {
                flowOf(emptyList())
            } else {
                combine(
                    billDao.getBillsByDateRange(ownerUid, startDate, endDate),
                    categoryDao.getAllCategories(ownerUid),
                ) { bills, categories ->
                    buildCategoryStatistics(
                        bills = bills,
                        categories = categories.map { it.toCategoryModel() },
                        type = type,
                        level = level,
                    )
                }
            }
        }

    override suspend fun countBillsByCategoryId(categoryId: Long): Int =
        billDao.countBillsByCategoryId(currentOwnerUid(), categoryId)

    override suspend fun countBillsByAccountId(accountId: Long): Int =
        billDao.countBillsByAccountId(currentOwnerUid(), accountId)

    override fun getDailyTotals(
        type: BillType,
        startDate: Long,
        endDate: Long,
    ): Flow<List<DailyAmount>> =
        userPreferences.uid.flatMapLatest { uid ->
            val ownerUid = uid.normalizedOwnerUid()
            if (ownerUid.isBlank()) {
                flowOf(emptyList())
            } else {
                billDao.getDailyTotals(ownerUid, type.value, startDate, endDate)
                    .map { list ->
                        list.map { DailyAmount(dayOfMonth = it.day, amount = it.totalAmount) }
                    }
            }
        }

    override fun getMonthlyTotals(
        type: BillType,
        startDate: Long,
        endDate: Long,
    ): Flow<List<MonthlyAmount>> =
        userPreferences.uid.flatMapLatest { uid ->
            val ownerUid = uid.normalizedOwnerUid()
            if (ownerUid.isBlank()) {
                flowOf(emptyList())
            } else {
                billDao.getMonthlyTotals(ownerUid, type.value, startDate, endDate)
                    .map { list ->
                        list.map { MonthlyAmount(month = it.month, amount = it.totalAmount) }
                    }
            }
        }

    override suspend fun getBillById(id: Long): Bill? =
        billDao.getBillById(currentOwnerUid(), id)?.toModel()

    override suspend fun insertBill(bill: Bill): Long {
        val ownerUid = currentOwnerUid()
        val now = System.currentTimeMillis()
        val id = if (bill.id > 0L) bill.id else billDao.getMaxId(ownerUid) + 1
        val syncId = bill.syncId.ifBlank { UUID.randomUUID().toString() }
        val entity = bill.toEntity(ownerUid).copy(id = id, syncId = syncId, createdAt = now, updatedAt = now)
        billDao.insert(entity)
        syncRecordDao.insert(
            SyncRecordEntity(
                ownerUid = ownerUid,
                tableName = "bills",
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

    override suspend fun updateBill(bill: Bill) {
        val ownerUid = currentOwnerUid()
        val now = System.currentTimeMillis()
        val entity = bill.toEntity(ownerUid).copy(updatedAt = now)
        billDao.update(entity)
        syncRecordDao.insert(
            SyncRecordEntity(
                ownerUid = ownerUid,
                tableName = "bills",
                recordId = bill.id,
                action = 1,
                createdAt = now,
                mutationId = UUID.randomUUID().toString(),
                recordSyncId = bill.syncId,
                baseServerVersion = userPreferences.getLastAckServerVersionSync(ownerUid),
                deviceId = userPreferences.getDeviceId(),
            )
        )
    }

    override suspend fun deleteBill(bill: Bill) {
        val ownerUid = currentOwnerUid()
        val now = System.currentTimeMillis()
        billDao.delete(bill.toEntity(ownerUid))
        syncRecordDao.insert(
            SyncRecordEntity(
                ownerUid = ownerUid,
                tableName = "bills",
                recordId = bill.id,
                action = 2,
                createdAt = now,
                mutationId = UUID.randomUUID().toString(),
                recordSyncId = bill.syncId,
                baseServerVersion = userPreferences.getLastAckServerVersionSync(ownerUid),
                deviceId = userPreferences.getDeviceId(),
            )
        )
    }

    private fun BillEntity.toModel(): Bill = Bill(
        id = id,
        type = BillType.fromValue(type),
        amount = amount,
        categoryId = categoryId,
        accountId = accountId,
        targetAccountId = targetAccountId,
        note = note,
        excludeFromIncomeExpense = excludeFromIncomeExpense,
        date = date,
        createdAt = createdAt,
        updatedAt = updatedAt,
        syncId = syncId,
        entityId = entityId,
        mealType = mealType,
        partySize = partySize,
        city = city,
        scene = scene,
    )

    private fun Bill.toEntity(ownerUid: String): BillEntity = BillEntity(
        ownerUid = ownerUid,
        id = id,
        type = type.value,
        amount = amount,
        categoryId = categoryId,
        accountId = accountId,
        targetAccountId = targetAccountId,
        note = note,
        excludeFromIncomeExpense = excludeFromIncomeExpense,
        date = date,
        createdAt = createdAt,
        updatedAt = updatedAt,
        syncId = syncId,
        entityId = entityId,
        mealType = mealType,
        partySize = partySize,
        city = city,
        scene = scene,
    )

    private fun CategoryEntity.toCategoryModel(): Category = Category(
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

    private fun buildCategoryStatistics(
        bills: List<BillEntity>,
        categories: List<Category>,
        type: BillType,
        level: CategoryStatisticLevel,
    ): List<CategoryStatistic> {
        val categoryMap = categories.associateBy { it.id }
        val totals = bills
            .asSequence()
            .filter { it.type == type.value && !it.excludeFromIncomeExpense }
            .groupBy {
                when (level) {
                    CategoryStatisticLevel.PRIMARY -> resolvePrimaryCategoryId(it.categoryId, categoryMap)
                    CategoryStatisticLevel.SECONDARY -> it.categoryId
                }
            }
            .mapValues { (_, items) -> items.sumOf { it.amount } }
            .filterValues { it > 0L }

        val grandTotal = totals.values.sum()
        return totals.entries
            .sortedByDescending { it.value }
            .map { (categoryId, totalAmount) ->
                val category = when (categoryId) {
                    Category.NO_CATEGORY_ID -> Category.uncategorized(type)
                    else -> categoryMap[categoryId]
                }
                CategoryStatistic(
                    categoryId = categoryId,
                    categoryName = categoryNameForStatistic(category, categoryMap, level),
                    categoryIcon = category?.icon ?: Category.NO_CATEGORY_ICON,
                    totalAmount = totalAmount,
                    percentage = if (grandTotal > 0) totalAmount.toFloat() / grandTotal else 0f,
                )
            }
    }

    private fun resolvePrimaryCategoryId(
        categoryId: Long,
        categoryMap: Map<Long, Category>,
    ): Long {
        if (categoryId == Category.NO_CATEGORY_ID) return Category.NO_CATEGORY_ID
        val category = categoryMap[categoryId] ?: return categoryId
        return if (category.isSecondary) category.parentId else category.id
    }

    private fun categoryNameForStatistic(
        category: Category?,
        categoryMap: Map<Long, Category>,
        level: CategoryStatisticLevel,
    ): String {
        if (category == null) return "未知分类"
        if (category.id == Category.NO_CATEGORY_ID) return Category.NO_CATEGORY_NAME

        return when (level) {
            CategoryStatisticLevel.PRIMARY -> category.name
            CategoryStatisticLevel.SECONDARY -> {
                val parent = categoryMap[category.parentId]
                if (category.isSecondary && parent != null) {
                    "${parent.name}/${category.name}"
                } else {
                    "${category.name}/未细分"
                }
            }
        }
    }

    private fun currentOwnerUid(): String = userPreferences.getUidSync().normalizedOwnerUid()

    private fun String?.normalizedOwnerUid(): String = this?.trim().orEmpty()
}
