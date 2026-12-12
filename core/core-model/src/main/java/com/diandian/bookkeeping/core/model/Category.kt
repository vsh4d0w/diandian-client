package com.diandian.bookkeeping.core.model

data class Category(
    val id: Long = 0L,
    val name: String,
    val icon: String,
    val type: BillType,
    val sortOrder: Int,
    val isDefault: Boolean,
    val parentId: Long = ROOT_PARENT_ID,
    val updatedAt: Long = 0L,
    val syncId: String = "",
) {
    val isPrimary: Boolean get() = parentId == ROOT_PARENT_ID

    val isSecondary: Boolean get() = parentId != ROOT_PARENT_ID

    companion object {
        const val NO_CATEGORY_ID = 0L
        const val ROOT_PARENT_ID = 0L
        const val NO_CATEGORY_NAME = "无类别"
        const val NO_CATEGORY_ICON = "block"

        fun uncategorized(type: BillType): Category = Category(
            id = NO_CATEGORY_ID,
            name = NO_CATEGORY_NAME,
            icon = NO_CATEGORY_ICON,
            type = type,
            sortOrder = Int.MIN_VALUE,
            isDefault = true,
            parentId = ROOT_PARENT_ID,
        )
    }
}
