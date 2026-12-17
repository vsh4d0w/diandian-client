package com.diandian.bookkeeping.core.database.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Update
import androidx.room.Upsert
import com.diandian.bookkeeping.core.database.entity.BillEntity
import com.diandian.bookkeeping.core.database.entity.CategoryTotal
import com.diandian.bookkeeping.core.database.entity.DailyTotal
import com.diandian.bookkeeping.core.database.entity.MonthlyTotal
import kotlinx.coroutines.flow.Flow

@Dao
interface BillDao {

    @Insert
    suspend fun insert(bill: BillEntity): Long

    @Update
    suspend fun update(bill: BillEntity)

    @Delete
    suspend fun delete(bill: BillEntity)

    @Query("SELECT * FROM bills WHERE owner_uid = :ownerUid ORDER BY date DESC")
    fun getAllBills(ownerUid: String): Flow<List<BillEntity>>

    @Query("SELECT * FROM bills WHERE owner_uid = :ownerUid AND id = :id")
    suspend fun getBillById(ownerUid: String, id: Long): BillEntity?

    @Query("SELECT * FROM bills WHERE owner_uid = :ownerUid AND sync_id = :syncId LIMIT 1")
    suspend fun getBillBySyncId(ownerUid: String, syncId: String): BillEntity?

    @Query("SELECT * FROM bills WHERE owner_uid = :ownerUid AND date BETWEEN :start AND :end ORDER BY date DESC")
    fun getBillsByDateRange(ownerUid: String, start: Long, end: Long): Flow<List<BillEntity>>

    @Query(
        """
        SELECT SUM(amount) FROM bills
        WHERE owner_uid = :ownerUid
          AND type = :type
          AND exclude_from_income_expense = 0
          AND date BETWEEN :start AND :end
        """
    )
    fun getTotalByTypeAndDateRange(ownerUid: String, type: Int, start: Long, end: Long): Flow<Long?>

    @Query("SELECT * FROM bills WHERE owner_uid = :ownerUid AND note LIKE '%' || :keyword || '%' ORDER BY date DESC")
    fun searchBills(ownerUid: String, keyword: String): Flow<List<BillEntity>>

    @Query(
        """
        SELECT * FROM bills
        WHERE owner_uid = :ownerUid
          AND (:keyword IS NULL OR note LIKE '%' || :keyword || '%')
          AND (:type IS NULL OR type = :type)
          AND (:categoryId IS NULL OR category_id = :categoryId)
          AND (:accountId IS NULL OR account_id = :accountId)
          AND (:minAmount IS NULL OR amount >= :minAmount)
          AND (:maxAmount IS NULL OR amount <= :maxAmount)
          AND (:startDate IS NULL OR date >= :startDate)
          AND (:endDate IS NULL OR date <= :endDate)
        ORDER BY date DESC
        """
    )
    fun searchBillsAdvanced(
        ownerUid: String,
        keyword: String?,
        type: Int?,
        categoryId: Long?,
        accountId: Long?,
        minAmount: Long?,
        maxAmount: Long?,
        startDate: Long?,
        endDate: Long?,
    ): Flow<List<BillEntity>>

    @Query(
        """
        SELECT category_id AS categoryId, SUM(amount) AS totalAmount
        FROM bills
        WHERE owner_uid = :ownerUid
          AND type = :type
          AND exclude_from_income_expense = 0
          AND date BETWEEN :start AND :end
        GROUP BY category_id
        ORDER BY totalAmount DESC
        """
    )
    fun getCategoryTotals(ownerUid: String, type: Int, start: Long, end: Long): Flow<List<CategoryTotal>>

    @Query("SELECT COUNT(*) FROM bills WHERE owner_uid = :ownerUid AND category_id = :categoryId")
    suspend fun countBillsByCategoryId(ownerUid: String, categoryId: Long): Int

    @Query(
        """
        SELECT COUNT(*) FROM bills
        WHERE owner_uid = :ownerUid
          AND (account_id = :accountId OR target_account_id = :accountId)
        """
    )
    suspend fun countBillsByAccountId(ownerUid: String, accountId: Long): Int

    @Query(
        """
        SELECT CAST(strftime('%d', date / 1000, 'unixepoch', 'localtime') AS INTEGER) AS day, SUM(amount) AS totalAmount
        FROM bills
        WHERE owner_uid = :ownerUid
          AND type = :type
          AND exclude_from_income_expense = 0
          AND date BETWEEN :start AND :end
        GROUP BY day
        ORDER BY day ASC
        """
    )
    fun getDailyTotals(ownerUid: String, type: Int, start: Long, end: Long): Flow<List<DailyTotal>>

    @Query(
        """
        SELECT CAST(strftime('%m', date / 1000, 'unixepoch', 'localtime') AS INTEGER) AS month, SUM(amount) AS totalAmount
        FROM bills
        WHERE owner_uid = :ownerUid
          AND type = :type
          AND exclude_from_income_expense = 0
          AND date BETWEEN :start AND :end
        GROUP BY month
        ORDER BY month ASC
        """
    )
    fun getMonthlyTotals(ownerUid: String, type: Int, start: Long, end: Long): Flow<List<MonthlyTotal>>

    @Query("SELECT * FROM bills WHERE owner_uid = :ownerUid")
    suspend fun getAllBillsOnce(ownerUid: String): List<BillEntity>

    @Query("SELECT COUNT(*) FROM bills WHERE owner_uid = :ownerUid")
    suspend fun countAll(ownerUid: String): Int

    @Upsert
    suspend fun upsertBill(bill: BillEntity)

    @Query("DELETE FROM bills WHERE owner_uid = :ownerUid AND id = :id")
    suspend fun deleteById(ownerUid: String, id: Long)

    @Query("DELETE FROM bills WHERE owner_uid = :ownerUid")
    suspend fun deleteAll(ownerUid: String)

    @Query("SELECT COALESCE(MAX(id), 0) FROM bills WHERE owner_uid = :ownerUid")
    suspend fun getMaxId(ownerUid: String): Long

    @Query("DELETE FROM bills WHERE (owner_uid = '' OR owner_uid = '__local__') AND EXISTS (SELECT 1 FROM bills AS owned WHERE owned.owner_uid = :ownerUid AND owned.id = bills.id)")
    suspend fun deleteUnownedDuplicates(ownerUid: String)

    @Query("UPDATE bills SET owner_uid = :ownerUid WHERE owner_uid = '' OR owner_uid = '__local__'")
    suspend fun claimUnownedData(ownerUid: String)

    @Query("SELECT * FROM bills WHERE owner_uid = :ownerUid AND (sync_id IS NULL OR sync_id = '')")
    suspend fun getBillsWithEmptySyncId(ownerUid: String): List<BillEntity>

    @Query(
        """
        SELECT COALESCE(
            SUM(
                CASE
                    WHEN type = 1 AND account_id = :accountId THEN amount
                    WHEN type = 0 AND account_id = :accountId THEN -amount
                    WHEN type = 2 AND account_id = :accountId THEN -amount
                    WHEN type = 2 AND target_account_id = :accountId THEN amount
                    ELSE 0
                END
            ),
            0
        )
        FROM bills
        WHERE owner_uid = :ownerUid
          AND (account_id = :accountId OR target_account_id = :accountId)
        """
    )
    fun getComputedBalanceByAccountId(ownerUid: String, accountId: Long): Flow<Long>
}
