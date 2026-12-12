package com.diandian.bookkeeping.core.database.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Transaction
import com.diandian.bookkeeping.core.database.entity.BillLabelCrossRef
import com.diandian.bookkeeping.core.database.entity.LabelEntity
import kotlinx.coroutines.flow.Flow

data class BillLabelPair(
    val billId: Long,
    val labelName: String,
)

data class LabelTotal(
    val labelName: String,
    val totalAmount: Long,
)

@Dao
interface LabelDao {

    @Query("SELECT * FROM labels WHERE owner_uid = :ownerUid ORDER BY created_at DESC")
    fun getAllLabels(ownerUid: String): Flow<List<LabelEntity>>

    @Query(
        """
        SELECT l.* FROM labels l
        INNER JOIN bill_label_cross_ref blcr
            ON l.owner_uid = blcr.owner_uid AND l.id = blcr.label_id
        WHERE blcr.owner_uid = :ownerUid AND blcr.bill_id = :billId
        """
    )
    fun getLabelsForBill(ownerUid: String, billId: Long): Flow<List<LabelEntity>>

    @Query(
        """
        SELECT l.* FROM labels l
        INNER JOIN bill_label_cross_ref blcr
            ON l.owner_uid = blcr.owner_uid AND l.id = blcr.label_id
        WHERE blcr.owner_uid = :ownerUid AND blcr.bill_id = :billId
        """
    )
    suspend fun getLabelsForBillOnce(ownerUid: String, billId: Long): List<LabelEntity>

    @Query(
        """
        SELECT blcr.bill_id AS billId, l.name AS labelName
        FROM bill_label_cross_ref blcr
        INNER JOIN labels l
            ON blcr.owner_uid = l.owner_uid AND blcr.label_id = l.id
        WHERE blcr.owner_uid = :ownerUid
        """
    )
    fun getBillLabelMap(ownerUid: String): Flow<List<BillLabelPair>>

    @Query(
        """
        SELECT l.name AS labelName, SUM(b.amount) AS totalAmount
        FROM bill_label_cross_ref blcr
        INNER JOIN labels l
            ON blcr.owner_uid = l.owner_uid AND blcr.label_id = l.id
        INNER JOIN bills b
            ON blcr.owner_uid = b.owner_uid AND blcr.bill_id = b.id
        WHERE blcr.owner_uid = :ownerUid
            AND b.type = :type
            AND b.exclude_from_income_expense = 0
            AND b.date BETWEEN :start AND :end
        GROUP BY l.name
        ORDER BY totalAmount DESC
        """
    )
    fun getLabelTotals(ownerUid: String, type: Int, start: Long, end: Long): Flow<List<LabelTotal>>

    @Insert
    suspend fun insertLabel(label: LabelEntity)

    @Query("DELETE FROM labels WHERE owner_uid = :ownerUid AND id = :id")
    suspend fun deleteLabel(ownerUid: String, id: Long)

    @Query("DELETE FROM bill_label_cross_ref WHERE owner_uid = :ownerUid AND label_id = :labelId")
    suspend fun deleteCrossRefsByLabelId(ownerUid: String, labelId: Long)

    @Query("SELECT COALESCE(MAX(id), 0) FROM labels WHERE owner_uid = :ownerUid")
    suspend fun getMaxId(ownerUid: String): Long

    @Insert
    suspend fun insertCrossRef(crossRef: BillLabelCrossRef)

    @Query("DELETE FROM bill_label_cross_ref WHERE owner_uid = :ownerUid AND bill_id = :billId")
    suspend fun deleteCrossRefsByBillId(ownerUid: String, billId: Long)

    @Transaction
    suspend fun setLabelsForBill(ownerUid: String, billId: Long, labelIds: List<Long>) {
        deleteCrossRefsByBillId(ownerUid, billId)
        labelIds.forEach { labelId ->
            insertCrossRef(BillLabelCrossRef(ownerUid = ownerUid, billId = billId, labelId = labelId))
        }
    }

    @Transaction
    suspend fun deleteLabelAndRefs(ownerUid: String, labelId: Long) {
        deleteCrossRefsByLabelId(ownerUid, labelId)
        deleteLabel(ownerUid, labelId)
    }
}
