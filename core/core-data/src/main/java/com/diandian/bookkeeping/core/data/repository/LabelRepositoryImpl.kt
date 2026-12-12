package com.diandian.bookkeeping.core.data.repository

import com.diandian.bookkeeping.core.data.settings.UserPreferences
import com.diandian.bookkeeping.core.database.dao.LabelDao
import com.diandian.bookkeeping.core.database.entity.LabelEntity
import com.diandian.bookkeeping.core.model.BillType
import com.diandian.bookkeeping.core.model.Label
import com.diandian.bookkeeping.core.model.LabelStatistic
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import javax.inject.Inject

@OptIn(ExperimentalCoroutinesApi::class)
class LabelRepositoryImpl @Inject constructor(
    private val labelDao: LabelDao,
    private val userPreferences: UserPreferences,
) : LabelRepository {

    override fun getAllLabels(): Flow<List<Label>> =
        userPreferences.uid.flatMapLatest { uid ->
            val ownerUid = uid.normalizedOwnerUid()
            if (ownerUid.isBlank()) flowOf(emptyList())
            else labelDao.getAllLabels(ownerUid)
        }.map { list -> list.map { it.toModel() } }

    override fun getLabelsForBill(billId: Long): Flow<List<Label>> =
        userPreferences.uid.flatMapLatest { uid ->
            val ownerUid = uid.normalizedOwnerUid()
            if (ownerUid.isBlank()) flowOf(emptyList())
            else labelDao.getLabelsForBill(ownerUid, billId)
        }.map { list -> list.map { it.toModel() } }

    override fun getBillLabelNames(): Flow<Map<Long, List<String>>> =
        userPreferences.uid.flatMapLatest { uid ->
            val ownerUid = uid.normalizedOwnerUid()
            if (ownerUid.isBlank()) flowOf(emptyMap())
            else labelDao.getBillLabelMap(ownerUid).map { pairs ->
                pairs.groupBy({ it.billId }, { it.labelName })
            }
        }

    override fun getLabelStatistics(
        type: BillType,
        startDate: Long,
        endDate: Long,
    ): Flow<List<LabelStatistic>> =
        userPreferences.uid.flatMapLatest { uid ->
            val ownerUid = uid.normalizedOwnerUid()
            if (ownerUid.isBlank()) flowOf(emptyList())
            else labelDao.getLabelTotals(ownerUid, type.value, startDate, endDate).map { totals ->
                val grandTotal = totals.sumOf { it.totalAmount }
                totals.map { total ->
                    LabelStatistic(
                        labelName = total.labelName,
                        totalAmount = total.totalAmount,
                        percentage = if (grandTotal > 0) total.totalAmount.toFloat() / grandTotal else 0f,
                    )
                }
            }
        }

    override suspend fun getLabelsForBillOnce(billId: Long): List<Label> =
        labelDao.getLabelsForBillOnce(currentOwnerUid(), billId).map { it.toModel() }

    override suspend fun createLabel(name: String): Long {
        val ownerUid = currentOwnerUid()
        val id = labelDao.getMaxId(ownerUid) + 1
        labelDao.insertLabel(
            LabelEntity(
                ownerUid = ownerUid,
                id = id,
                name = name.trim(),
                createdAt = System.currentTimeMillis(),
            )
        )
        return id
    }

    override suspend fun deleteLabel(id: Long) {
        labelDao.deleteLabelAndRefs(currentOwnerUid(), id)
    }

    override suspend fun setLabelsForBill(billId: Long, labelIds: List<Long>) {
        labelDao.setLabelsForBill(currentOwnerUid(), billId, labelIds)
    }

    private fun LabelEntity.toModel(): Label = Label(
        id = id,
        name = name,
        createdAt = createdAt,
    )

    private fun currentOwnerUid(): String = userPreferences.getUidSync().normalizedOwnerUid()

    private fun String?.normalizedOwnerUid(): String = this?.trim().orEmpty()
}
