package com.diandian.bookkeeping.core.database

import android.content.Context
import androidx.room.Room
import com.diandian.bookkeeping.core.database.dao.AccountDao
import com.diandian.bookkeeping.core.database.dao.BillDao
import com.diandian.bookkeeping.core.database.dao.CategoryDao
import com.diandian.bookkeeping.core.database.dao.LabelDao
import com.diandian.bookkeeping.core.database.dao.SyncRecordDao
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object DatabaseModule {

    @Provides
    @Singleton
    fun provideDatabase(@ApplicationContext context: Context): DiandianDatabase {
        return Room.databaseBuilder(
            context,
            DiandianDatabase::class.java,
            "diandian_bookkeeping.db"
        )
            .addMigrations(
                DiandianDatabase.MIGRATION_1_2,
                DiandianDatabase.MIGRATION_2_3,
                DiandianDatabase.MIGRATION_3_4,
                DiandianDatabase.MIGRATION_4_5,
                DiandianDatabase.MIGRATION_5_6,
                DiandianDatabase.MIGRATION_6_7,
                DiandianDatabase.MIGRATION_7_8,
                DiandianDatabase.MIGRATION_8_9,
                DiandianDatabase.MIGRATION_9_10,
            )
            .build()
    }

    @Provides
    @Singleton
    fun provideBillDao(database: DiandianDatabase): BillDao {
        return database.billDao()
    }

    @Provides
    @Singleton
    fun provideCategoryDao(database: DiandianDatabase): CategoryDao {
        return database.categoryDao()
    }

    @Provides
    @Singleton
    fun provideAccountDao(database: DiandianDatabase): AccountDao {
        return database.accountDao()
    }

    @Provides
    @Singleton
    fun provideSyncRecordDao(database: DiandianDatabase): SyncRecordDao {
        return database.syncRecordDao()
    }

    @Provides
    @Singleton
    fun provideLabelDao(database: DiandianDatabase): LabelDao {
        return database.labelDao()
    }
}
