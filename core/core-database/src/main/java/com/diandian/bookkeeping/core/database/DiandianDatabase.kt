package com.diandian.bookkeeping.core.database

import androidx.room.Database
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase
import com.diandian.bookkeeping.core.database.dao.AccountDao
import com.diandian.bookkeeping.core.database.dao.BillDao
import com.diandian.bookkeeping.core.database.dao.CategoryDao
import com.diandian.bookkeeping.core.database.dao.LabelDao
import com.diandian.bookkeeping.core.database.dao.SyncRecordDao
import com.diandian.bookkeeping.core.database.entity.AccountEntity
import com.diandian.bookkeeping.core.database.entity.BillEntity
import com.diandian.bookkeeping.core.database.entity.BillLabelCrossRef
import com.diandian.bookkeeping.core.database.entity.CategoryEntity
import com.diandian.bookkeeping.core.database.entity.LabelEntity
import com.diandian.bookkeeping.core.database.entity.SyncRecordEntity

@Database(
    entities = [
        BillEntity::class,
        CategoryEntity::class,
        AccountEntity::class,
        SyncRecordEntity::class,
        LabelEntity::class,
        BillLabelCrossRef::class,
    ],
    version = 10,
    exportSchema = true
)
abstract class DiandianDatabase : RoomDatabase() {

    abstract fun billDao(): BillDao

    abstract fun categoryDao(): CategoryDao

    abstract fun accountDao(): AccountDao

    abstract fun syncRecordDao(): SyncRecordDao

    abstract fun labelDao(): LabelDao

    companion object {
        val MIGRATION_1_2 = object : Migration(1, 2) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    """CREATE TABLE IF NOT EXISTS books (
                        id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                        name TEXT NOT NULL,
                        is_default INTEGER NOT NULL DEFAULT 0,
                        created_at INTEGER NOT NULL
                    )"""
                )
                db.execSQL(
                    "INSERT INTO books (id, name, is_default, created_at) VALUES (1, '默认账本', 1, ${System.currentTimeMillis()})"
                )
                db.execSQL("ALTER TABLE bills ADD COLUMN book_id INTEGER NOT NULL DEFAULT 1")
                db.execSQL("ALTER TABLE accounts ADD COLUMN book_ids TEXT NOT NULL DEFAULT '1'")
            }
        }

        val MIGRATION_2_3 = object : Migration(2, 3) {
            override fun migrate(db: SupportSQLiteDatabase) {
                // Drop books table
                db.execSQL("DROP TABLE IF EXISTS books")

                // Rebuild bills table without book_id
                db.execSQL(
                    """CREATE TABLE IF NOT EXISTS bills_new (
                        id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                        type INTEGER NOT NULL,
                        amount INTEGER NOT NULL,
                        category_id INTEGER NOT NULL,
                        account_id INTEGER NOT NULL,
                        target_account_id INTEGER,
                        note TEXT,
                        date INTEGER NOT NULL,
                        created_at INTEGER NOT NULL,
                        updated_at INTEGER NOT NULL
                    )"""
                )
                db.execSQL(
                    """INSERT INTO bills_new (id, type, amount, category_id, account_id, target_account_id, note, date, created_at, updated_at)
                       SELECT id, type, amount, category_id, account_id, target_account_id, note, date, created_at, updated_at FROM bills"""
                )
                db.execSQL("DROP TABLE bills")
                db.execSQL("ALTER TABLE bills_new RENAME TO bills")

                // Rebuild accounts table without book_ids
                db.execSQL(
                    """CREATE TABLE IF NOT EXISTS accounts_new (
                        id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                        name TEXT NOT NULL,
                        icon TEXT NOT NULL,
                        balance INTEGER NOT NULL DEFAULT 0,
                        sort_order INTEGER NOT NULL DEFAULT 0
                    )"""
                )
                db.execSQL(
                    """INSERT INTO accounts_new (id, name, icon, balance, sort_order)
                       SELECT id, name, icon, balance, sort_order FROM accounts"""
                )
                db.execSQL("DROP TABLE accounts")
                db.execSQL("ALTER TABLE accounts_new RENAME TO accounts")
            }
        }

        val MIGRATION_3_4 = object : Migration(3, 4) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE categories ADD COLUMN updated_at INTEGER NOT NULL DEFAULT 0")
                db.execSQL("ALTER TABLE accounts ADD COLUMN updated_at INTEGER NOT NULL DEFAULT 0")
            }
        }

        val MIGRATION_4_5 = object : Migration(4, 5) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    """CREATE TABLE IF NOT EXISTS bills_new (
                        owner_uid TEXT NOT NULL,
                        id INTEGER NOT NULL,
                        type INTEGER NOT NULL,
                        amount INTEGER NOT NULL,
                        category_id INTEGER NOT NULL,
                        account_id INTEGER NOT NULL,
                        target_account_id INTEGER,
                        note TEXT,
                        date INTEGER NOT NULL,
                        created_at INTEGER NOT NULL,
                        updated_at INTEGER NOT NULL,
                        PRIMARY KEY(owner_uid, id)
                    )"""
                )
                db.execSQL(
                    """INSERT INTO bills_new (owner_uid, id, type, amount, category_id, account_id, target_account_id, note, date, created_at, updated_at)
                       SELECT '', id, type, amount, category_id, account_id, target_account_id, note, date, created_at, updated_at FROM bills"""
                )
                db.execSQL("DROP TABLE bills")
                db.execSQL("ALTER TABLE bills_new RENAME TO bills")

                db.execSQL(
                    """CREATE TABLE IF NOT EXISTS categories_new (
                        owner_uid TEXT NOT NULL,
                        id INTEGER NOT NULL,
                        name TEXT NOT NULL,
                        icon TEXT NOT NULL,
                        type INTEGER NOT NULL,
                        sort_order INTEGER NOT NULL,
                        is_default INTEGER NOT NULL,
                        updated_at INTEGER NOT NULL,
                        PRIMARY KEY(owner_uid, id)
                    )"""
                )
                db.execSQL(
                    """INSERT INTO categories_new (owner_uid, id, name, icon, type, sort_order, is_default, updated_at)
                       SELECT '', id, name, icon, type, sort_order, is_default, updated_at FROM categories"""
                )
                db.execSQL("DROP TABLE categories")
                db.execSQL("ALTER TABLE categories_new RENAME TO categories")

                db.execSQL(
                    """CREATE TABLE IF NOT EXISTS accounts_new (
                        owner_uid TEXT NOT NULL,
                        id INTEGER NOT NULL,
                        name TEXT NOT NULL,
                        icon TEXT NOT NULL,
                        balance INTEGER NOT NULL,
                        sort_order INTEGER NOT NULL,
                        updated_at INTEGER NOT NULL,
                        PRIMARY KEY(owner_uid, id)
                    )"""
                )
                db.execSQL(
                    """INSERT INTO accounts_new (owner_uid, id, name, icon, balance, sort_order, updated_at)
                       SELECT '', id, name, icon, balance, sort_order, updated_at FROM accounts"""
                )
                db.execSQL("DROP TABLE accounts")
                db.execSQL("ALTER TABLE accounts_new RENAME TO accounts")

                db.execSQL(
                    """CREATE TABLE IF NOT EXISTS sync_records_new (
                        id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                        owner_uid TEXT NOT NULL,
                        table_name TEXT NOT NULL,
                        record_id INTEGER NOT NULL,
                        action INTEGER NOT NULL,
                        synced INTEGER NOT NULL,
                        created_at INTEGER NOT NULL
                    )"""
                )
                db.execSQL(
                    """INSERT INTO sync_records_new (id, owner_uid, table_name, record_id, action, synced, created_at)
                       SELECT id, '', table_name, record_id, action, synced, created_at FROM sync_records"""
                )
                db.execSQL("DROP TABLE sync_records")
                db.execSQL("ALTER TABLE sync_records_new RENAME TO sync_records")
                db.execSQL("CREATE INDEX IF NOT EXISTS index_sync_records_owner_uid_synced ON sync_records(owner_uid, synced)")
            }
        }

        val MIGRATION_5_6 = object : Migration(5, 6) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE bills ADD COLUMN sync_id TEXT NOT NULL DEFAULT ''")
                db.execSQL("ALTER TABLE categories ADD COLUMN sync_id TEXT NOT NULL DEFAULT ''")
                db.execSQL("ALTER TABLE accounts ADD COLUMN sync_id TEXT NOT NULL DEFAULT ''")
                db.execSQL("ALTER TABLE sync_records ADD COLUMN mutation_id TEXT NOT NULL DEFAULT ''")
                db.execSQL("ALTER TABLE sync_records ADD COLUMN record_sync_id TEXT NOT NULL DEFAULT ''")
                db.execSQL("ALTER TABLE sync_records ADD COLUMN base_server_version INTEGER NOT NULL DEFAULT 0")
                db.execSQL("ALTER TABLE sync_records ADD COLUMN device_id TEXT NOT NULL DEFAULT ''")
            }
        }

        val MIGRATION_6_7 = object : Migration(6, 7) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE categories ADD COLUMN parent_id INTEGER NOT NULL DEFAULT 0")
            }
        }

        val MIGRATION_7_8 = object : Migration(7, 8) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    """CREATE TABLE IF NOT EXISTS labels (
                        owner_uid TEXT NOT NULL,
                        id INTEGER NOT NULL,
                        name TEXT NOT NULL,
                        created_at INTEGER NOT NULL,
                        PRIMARY KEY(owner_uid, id)
                    )"""
                )
                db.execSQL(
                    """CREATE TABLE IF NOT EXISTS bill_label_cross_ref (
                        owner_uid TEXT NOT NULL,
                        bill_id INTEGER NOT NULL,
                        label_id INTEGER NOT NULL,
                        PRIMARY KEY(owner_uid, bill_id, label_id)
                    )"""
                )
            }
        }

        val MIGRATION_8_9 = object : Migration(8, 9) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE bills ADD COLUMN exclude_from_income_expense INTEGER NOT NULL DEFAULT 0")
            }
        }

        val MIGRATION_9_10 = object : Migration(9, 10) {
            override fun migrate(db: SupportSQLiteDatabase) {
                // M1-04：账单挂实体与消费场景（均可空）
                db.execSQL("ALTER TABLE bills ADD COLUMN entity_id INTEGER")
                db.execSQL("ALTER TABLE bills ADD COLUMN meal_type INTEGER")
                db.execSQL("ALTER TABLE bills ADD COLUMN party_size INTEGER")
                db.execSQL("ALTER TABLE bills ADD COLUMN city TEXT")
                db.execSQL("ALTER TABLE bills ADD COLUMN scene TEXT")

                // M2 预留：实体库（评价与 AI 缓存表）
                db.execSQL(
                    """CREATE TABLE IF NOT EXISTS entities (
                        owner_uid TEXT NOT NULL,
                        id INTEGER NOT NULL,
                        name TEXT NOT NULL,
                        category TEXT NOT NULL DEFAULT '',
                        address TEXT,
                        city TEXT,
                        latitude REAL,
                        longitude REAL,
                        rating REAL,
                        review_count INTEGER NOT NULL DEFAULT 0,
                        created_at INTEGER NOT NULL DEFAULT 0,
                        updated_at INTEGER NOT NULL DEFAULT 0,
                        sync_id TEXT NOT NULL DEFAULT '',
                        PRIMARY KEY(owner_uid, id)
                    )"""
                )
                db.execSQL("CREATE INDEX IF NOT EXISTS index_entities_owner_name ON entities(owner_uid, name)")

                db.execSQL(
                    """CREATE TABLE IF NOT EXISTS reviews (
                        owner_uid TEXT NOT NULL,
                        id INTEGER NOT NULL,
                        entity_id INTEGER NOT NULL,
                        bill_id INTEGER,
                        rating REAL,
                        content TEXT,
                        images TEXT,
                        status INTEGER NOT NULL DEFAULT 0,
                        created_at INTEGER NOT NULL DEFAULT 0,
                        updated_at INTEGER NOT NULL DEFAULT 0,
                        sync_id TEXT NOT NULL DEFAULT '',
                        PRIMARY KEY(owner_uid, id)
                    )"""
                )
                db.execSQL("CREATE INDEX IF NOT EXISTS index_reviews_owner_entity ON reviews(owner_uid, entity_id)")

                db.execSQL(
                    """CREATE TABLE IF NOT EXISTS ai_cache (
                        cache_key TEXT PRIMARY KEY NOT NULL,
                        payload TEXT NOT NULL,
                        expires_at INTEGER NOT NULL
                    )"""
                )
            }
        }
    }
}
