package com.diandian.bookkeeping.core.model

fun Category.displayName(categoryMap: Map<Long, Category>): String {
    val parent = categoryMap[parentId]
    return if (isSecondary && parent != null) {
        "${parent.name}/$name"
    } else {
        name
    }
}

fun resolveCategory(categoryId: Long, type: BillType, categoryMap: Map<Long, Category>): Category {
    return if (categoryId == Category.NO_CATEGORY_ID) {
        Category.uncategorized(type)
    } else {
        categoryMap[categoryId] ?: Category.uncategorized(type)
    }
}
