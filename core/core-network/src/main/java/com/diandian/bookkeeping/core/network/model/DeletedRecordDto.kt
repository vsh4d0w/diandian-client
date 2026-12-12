package com.diandian.bookkeeping.core.network.model

import com.google.gson.annotations.SerializedName

data class DeletedRecordDto(
    @SerializedName("id")
    val id: Long,

    @SerializedName("deleted_at")
    val deletedAt: Long,

    @SerializedName("sync_id")
    val syncId: String = "",
)
