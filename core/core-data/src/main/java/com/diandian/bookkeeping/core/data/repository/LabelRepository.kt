package com.diandian.bookkeeping.core.data.repository

import com.diandian.bookkeeping.core.model.BillType
import com.diandian.bookkeeping.core.model.Label
import com.diandian.bookkeeping.core.model.LabelStatistic
import kotlinx.coroutines.flow.Flow

interface LabelRepository {
    fun getAllLabels(): Flow<List<Label>>
    fun getLabelsForBill(billId: Long): Flow<List<Label>>
    fun getBillLabelNames(): Flow<Map<Long, List<String>>>
    fun getLabelStatistics(type: BillType, startDate: Long, endDate: Long): Flow<List<LabelStatistic>>
    suspend fun getLabelsForBillOnce(billId: Long): List<Label>
    suspend fun createLabel(name: String): Long
    suspend fun deleteLabel(id: Long)
    suspend fun setLabelsForBill(billId: Long, labelIds: List<Long>)
}
