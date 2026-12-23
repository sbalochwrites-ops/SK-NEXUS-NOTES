package com.example.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase

@Database(
    entities = [NoteEntity::class, RecentSearchEntity::class],
    version = 4,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun noteDao(): NoteDao
    abstract fun recentSearchDao(): RecentSearchDao

    companion object {
        // V2 and V3 are the oldest schemas present in this repository's history.
        // Unsupported upgrades and downgrades deliberately fail instead of erasing data.
        internal val MIGRATION_2_3 = object : Migration(2, 3) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("CREATE TABLE `recent_searches` (`query` TEXT NOT NULL, `searchedAt` INTEGER NOT NULL, PRIMARY KEY(`query`))")
            }
        }

        internal val MIGRATION_3_4 = object : Migration(3, 4) {
            override fun migrate(db: SupportSQLiteDatabase) {
                // V4 added column defaults as well as indices. A table rebuild is
                // necessary for Room's schema validation. Room wraps migrations
                // in a transaction; preserve the AUTOINCREMENT high-water mark.
                db.execSQL("CREATE TEMP TABLE `notes_sequence_migration` AS SELECT seq FROM sqlite_sequence WHERE name = 'notes'")
                db.execSQL("CREATE TABLE `notes_v4_migration` (`id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, `title` TEXT NOT NULL, `content` TEXT NOT NULL, `category` TEXT NOT NULL DEFAULT 'Personal', `tags` TEXT NOT NULL DEFAULT '', `isPinned` INTEGER NOT NULL DEFAULT 0, `updatedAt` INTEGER NOT NULL, `createdAt` INTEGER NOT NULL)")
                db.execSQL("INSERT INTO `notes_v4_migration` (`id`, `title`, `content`, `category`, `tags`, `isPinned`, `updatedAt`, `createdAt`) SELECT `id`, `title`, `content`, `category`, `tags`, `isPinned`, `updatedAt`, `createdAt` FROM `notes`")
                db.execSQL("DROP TABLE `notes`")
                db.execSQL("ALTER TABLE `notes_v4_migration` RENAME TO `notes`")
                db.execSQL("INSERT INTO sqlite_sequence(name, seq) SELECT 'notes', seq FROM `notes_sequence_migration` WHERE NOT EXISTS (SELECT 1 FROM sqlite_sequence WHERE name = 'notes')")
                db.execSQL("UPDATE sqlite_sequence SET seq = MAX(seq, COALESCE((SELECT MAX(seq) FROM `notes_sequence_migration`), 0)) WHERE name = 'notes'")
                db.execSQL("DROP TABLE `notes_sequence_migration`")
                db.execSQL("CREATE INDEX `index_notes_category` ON `notes` (`category`)")
                db.execSQL("CREATE INDEX `index_notes_isPinned_updatedAt` ON `notes` (`isPinned`, `updatedAt`)")
            }
        }

        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getDatabase(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "nexus_notes_db"
                ).addMigrations(MIGRATION_2_3, MIGRATION_3_4).build()
                INSTANCE = instance
                instance
            }
        }
    }
}
