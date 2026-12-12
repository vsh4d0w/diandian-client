package com.diandian.bookkeeping.core.data.repository

import com.diandian.bookkeeping.core.model.BillType
import com.diandian.bookkeeping.core.model.Category
import kotlinx.coroutines.flow.Flow

interface CategoryRepository {
    fun getAllCategories(): Flow<List<Category>>
    fun getCategoriesByType(type: BillType): Flow<List<Category>>
    suspend fun getCategoryById(id: Long): Category?
    suspend fun insertCategory(category: Category): Long
    suspend fun updateCategory(category: Category)
    suspend fun deleteCategory(category: Category)
    suspend fun initDefaultCategories()
    suspend fun getMaxSortOrder(type: BillType, parentId: Long = Category.ROOT_PARENT_ID): Int
    suspend fun swapSortOrder(category1: Category, category2: Category)
}
