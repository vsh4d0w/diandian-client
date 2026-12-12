package com.diandian.bookkeeping.core.data.repository

import com.diandian.bookkeeping.core.model.Bill
import com.diandian.bookkeeping.core.model.BillType
import com.diandian.bookkeeping.core.model.CategoryStatistic
import com.diandian.bookkeeping.core.model.CategoryStatisticLevel
import com.diandian.bookkeeping.core.model.DailyAmount
import com.diandian.bookkeeping.core.model.MonthlyAmount
import kotlinx.coroutines.flow.Flow

interface BillRepository {
    fun getAllBills(): Flow<List<Bill>>
    fun getBillsByDateRange(startDate: Long, endDate: Long): Flow<List<Bill>>
    fun getTotalByTypeAndDateRange(type: BillType, startDate: Long, endDate: Long): Flow<Long>
    fun searchBills(keyword: String): Flow<List<Bill>>
    fun searchBillsAdvanced(
        keyword: String? = null,
        type: BillType? = null,
        categoryId: Long? = null,
        accountId: Long? = null,
        minAmount: Long? = null,
        maxAmount: Long? = null,
        startDate: Long? = null,
        endDate: Long? = null,
    ): Flow<List<Bill>>
    fun getCategoryTotals(
        type: BillType,
        startDate: Long,
        endDate: Long,
        level: CategoryStatisticLevel,
    ): Flow<List<CategoryStatistic>>
    fun getDailyTotals(type: BillType, startDate: Long, endDate: Long): Flow<List<DailyAmount>>
    fun getMonthlyTotals(type: BillType, startDate: Long, endDate: Long): Flow<List<MonthlyAmount>>
    suspend fun getBillById(id: Long): Bill?
    suspend fun insertBill(bill: Bill): Long
    suspend fun updateBill(bill: Bill)
    suspend fun deleteBill(bill: Bill)
    suspend fun countBillsByCategoryId(categoryId: Long): Int
    suspend fun countBillsByAccountId(accountId: Long): Int
}
