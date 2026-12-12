package com.diandian.bookkeeping.core.network.model

import com.diandian.bookkeeping.core.model.BillType
import com.diandian.bookkeeping.core.model.Category
import com.google.gson.annotations.SerializedName

data class CategoryDto(
    @SerializedName("id")
    val id: Long = 0L,

    @SerializedName("name")
    val name: String,

    @SerializedName("icon")
    val icon: String,

    @SerializedName("type")
    val type: Int,

    @SerializedName("sort_order")
    val sortOrder: Int,

    @SerializedName("is_default")
    val isDefault: Boolean,

    @SerializedName("parent_id")
    val parentId: Long = 0L,

    @SerializedName("updated_at")
    val updatedAt: Long = 0L,

    @SerializedName("sync_id")
    val syncId: String = "",
) {
    fun toModel(): Category = Category(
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

    companion object {
        fun fromModel(category: Category): CategoryDto = CategoryDto(
            id = category.id,
            name = category.name,
            icon = category.icon,
            type = category.type.value,
            sortOrder = category.sortOrder,
            isDefault = category.isDefault,
            parentId = category.parentId,
            updatedAt = category.updatedAt,
            syncId = category.syncId,
        )
    }
}
