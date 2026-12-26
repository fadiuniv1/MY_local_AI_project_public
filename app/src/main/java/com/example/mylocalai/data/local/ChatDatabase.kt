package com.example.mylocalai.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase

@Database(entities = [ChatSessionEntity::class, ChatMessageEntity::class], version = 5, exportSchema = false)
abstract class ChatDatabase : RoomDatabase() {
    abstract fun chatDao(): ChatDao

    companion object {
        private val MIGRATION_1_2 = object : Migration(1, 2) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE chat_messages ADD COLUMN toolResultsJson TEXT NOT NULL DEFAULT '[]'")
            }
        }

        private val MIGRATION_2_3 = object : Migration(2, 3) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE chat_messages ADD COLUMN jobStatus TEXT DEFAULT NULL")
                db.execSQL("ALTER TABLE chat_messages ADD COLUMN elapsedSeconds INTEGER DEFAULT NULL")
                db.execSQL("ALTER TABLE chat_messages ADD COLUMN isJobFailure INTEGER NOT NULL DEFAULT 0")
                db.execSQL("ALTER TABLE chat_messages ADD COLUMN latestEvent TEXT DEFAULT NULL")
                db.execSQL("ALTER TABLE chat_messages ADD COLUMN delegatedTaskId TEXT DEFAULT NULL")
                db.execSQL("ALTER TABLE chat_messages ADD COLUMN delegatedSummary TEXT DEFAULT NULL")
            }
        }

        private val MIGRATION_3_4 = object : Migration(3, 4) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE chat_sessions ADD COLUMN isPinned INTEGER NOT NULL DEFAULT 0")
            }
        }

        private val MIGRATION_4_5 = object : Migration(4, 5) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE chat_messages ADD COLUMN modelUsed TEXT DEFAULT NULL")
                db.execSQL("ALTER TABLE chat_messages ADD COLUMN tokenCount INTEGER DEFAULT NULL")
                db.execSQL("ALTER TABLE chat_messages ADD COLUMN verifiedByTool INTEGER DEFAULT NULL")
            }
        }

        @Volatile private var instance: ChatDatabase? = null

        fun getInstance(context: Context): ChatDatabase = instance ?: synchronized(this) {
            instance ?: Room.databaseBuilder(
                context.applicationContext,
                ChatDatabase::class.java,
                "chat_history.db"
            ).addMigrations(MIGRATION_1_2, MIGRATION_2_3, MIGRATION_3_4, MIGRATION_4_5).build().also { instance = it }
        }
    }
}
