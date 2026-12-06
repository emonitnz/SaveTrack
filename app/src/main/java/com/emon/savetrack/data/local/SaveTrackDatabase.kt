package com.emon.savetrack.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase

/**
 * Room database instance for SaveTrack.
 */
@Database(entities = [Transaction::class], version = 2, exportSchema = false)
@TypeConverters(TransactionTypeConverter::class)
abstract class SaveTrackDatabase : RoomDatabase() {

    abstract fun transactionDao(): TransactionDao

    companion object {
        /**
         * Version 1 -> 2: adds "reason" and "needsReason" for Google Wallet auto-tracking.
         * Existing data is kept.
         */
        val MIGRATION_1_2 = object : Migration(1, 2) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE transactions ADD COLUMN reason TEXT")
                db.execSQL("ALTER TABLE transactions ADD COLUMN needsReason INTEGER NOT NULL DEFAULT 0")
            }
        }

        @Volatile
        private var INSTANCE: SaveTrackDatabase? = null

        fun getDatabase(context: Context): SaveTrackDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    SaveTrackDatabase::class.java,
                    "savetrack_database"
                )
                    .addMigrations(MIGRATION_1_2)
                    .build()
                INSTANCE = instance
                instance
            }
        }
    }
}