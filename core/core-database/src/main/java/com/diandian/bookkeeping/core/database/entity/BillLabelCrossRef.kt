package com.diandian.bookkeeping.core.database.entity

import androidx.room.ColumnInfo
import androidx.room.Entity

@Entity(
    tableName = "bill_label_cross_ref",
    primaryKeys = ["owner_uid", "bill_id", "label_id"],
)
data class BillLabelCrossRef(
    @ColumnInfo(name = "owner_uid") val ownerUid: String = "",
    @ColumnInfo(name = "bill_id") val billId: Long,
    @ColumnInfo(name = "label_id") val labelId: Long,
)
