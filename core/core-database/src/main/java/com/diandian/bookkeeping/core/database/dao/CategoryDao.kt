package com.diandian.bookkeeping.core.database.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Update
import androidx.room.Upsert
import com.diandian.bookkeeping.core.database.entity.CategoryEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface CategoryDao {

    @Insert
    suspend fun insert(category: CategoryEntity): Long

    @Update
    suspend fun update(category: CategoryEntity)

    @Delete
    suspend fun delete(category: CategoryEntity)

    @Query("SELECT * FROM categories WHERE owner_uid = :ownerUid ORDER BY sort_order ASC")
    fun getAllCategories(ownerUid: String): Flow<List<CategoryEntity>>

    @Query("SELECT * FROM categories WHERE owner_uid = :ownerUid AND type = :type ORDER BY sort_order ASC")
    fun getCategoriesByType(ownerUid: String, type: Int): Flow<List<CategoryEntity>>

    @Query("SELECT * FROM categories WHERE owner_uid = :ownerUid AND id = :id")
    suspend fun getCategoryById(ownerUid: String, id: Long): CategoryEntity?

    @Query("SELECT * FROM categories WHERE owner_uid = :ownerUid AND sync_id = :syncId LIMIT 1")
    suspend fun getCategoryBySyncId(ownerUid: String, syncId: String): CategoryEntity?

    @Query("SELECT MAX(sort_order) FROM categories WHERE owner_uid = :ownerUid AND type = :type AND parent_id = :parentId")
    suspend fun getMaxSortOrder(ownerUid: String, type: Int, parentId: Long): Int?

    @Query("SELECT * FROM categories WHERE owner_uid = :ownerUid")
    suspend fun getAllCategoriesOnce(ownerUid: String): List<CategoryEntity>

    @Query("SELECT COUNT(*) FROM categories WHERE owner_uid = :ownerUid")
    suspend fun countAll(ownerUid: String): Int

    @Upsert
    suspend fun upsertCategory(category: CategoryEntity)

    @Query("DELETE FROM categories WHERE owner_uid = :ownerUid AND id = :id")
    suspend fun deleteById(ownerUid: String, id: Long)

    @Query("DELETE FROM categories WHERE owner_uid = :ownerUid")
    suspend fun deleteAll(ownerUid: String)

    @Query("SELECT COALESCE(MAX(id), 0) FROM categories WHERE owner_uid = :ownerUid")
    suspend fun getMaxId(ownerUid: String): Long

    @Query("DELETE FROM categories WHERE (owner_uid = '' OR owner_uid = '__local__') AND EXISTS (SELECT 1 FROM categories AS owned WHERE owned.owner_uid = :ownerUid AND owned.id = categories.id)")
    suspend fun deleteUnownedDuplicates(ownerUid: String)

    @Query("UPDATE categories SET owner_uid = :ownerUid WHERE owner_uid = '' OR owner_uid = '__local__'")
    suspend fun claimUnownedData(ownerUid: String)

    @Query("SELECT * FROM categories WHERE owner_uid = :ownerUid AND (sync_id IS NULL OR sync_id = '')")
    suspend fun getCategoriesWithEmptySyncId(ownerUid: String): List<CategoryEntity>
}
