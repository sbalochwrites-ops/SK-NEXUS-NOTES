package com.example.data.local

import android.content.Context
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import org.junit.Assert.*
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import java.util.UUID

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [28], application = android.app.Application::class)
class AppDatabaseMigrationTest {
    private val context = ApplicationProvider.getApplicationContext<Context>()

    // RoomDatabase 2.7.0 does not implement java.io.Closeable.
    private inline fun <T> AppDatabase.withRoom(block: (AppDatabase) -> T): T =
        try { block(this) } finally { close() }

    private fun fixture(version: Int, name: String) {
        context.openOrCreateDatabase(name, Context.MODE_PRIVATE, null).use { db ->
            db.execSQL("CREATE TABLE notes (id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, title TEXT NOT NULL, content TEXT NOT NULL, category TEXT NOT NULL, tags TEXT NOT NULL, isPinned INTEGER NOT NULL, updatedAt INTEGER NOT NULL, createdAt INTEGER NOT NULL)")
            db.execSQL("INSERT INTO notes VALUES (4, 'عنوان', 'Urdu content', 'Study', '#tag', 1, 567, 123)")
            db.execSQL("INSERT INTO notes VALUES (123, 'deleted', 'deleted', 'Personal', '', 0, 1, 1)")
            db.execSQL("DELETE FROM notes WHERE id=123")
            if (version == 3) {
                db.execSQL("CREATE TABLE recent_searches (query TEXT NOT NULL, searchedAt INTEGER NOT NULL, PRIMARY KEY(query))")
                db.execSQL("INSERT INTO recent_searches VALUES ('مثال', 321)")
            }
            db.version = version
        }
    }
    private fun verify(version: Int) {
        val name = "migration-" + UUID.randomUUID().toString()
        try {
            fixture(version, name)
            Room.databaseBuilder(context, AppDatabase::class.java, name)
                .addMigrations(AppDatabase.MIGRATION_2_3, AppDatabase.MIGRATION_3_4)
                .allowMainThreadQueries().build().withRoom { room ->
                    val db = room.openHelper.writableDatabase // invokes real Room validation
                    assertEquals(4, db.version)
                    db.query("SELECT * FROM notes").use { c ->
                        assertTrue(c.moveToFirst())
                        assertEquals(4L, c.getLong(c.getColumnIndexOrThrow("id")))
                        assertEquals("عنوان", c.getString(c.getColumnIndexOrThrow("title")))
                        assertEquals("Urdu content", c.getString(c.getColumnIndexOrThrow("content")))
                        assertEquals("Study", c.getString(c.getColumnIndexOrThrow("category")))
                        assertEquals("#tag", c.getString(c.getColumnIndexOrThrow("tags")))
                        assertEquals(1, c.getInt(c.getColumnIndexOrThrow("isPinned")))
                        assertEquals(567L,c.getLong(c.getColumnIndexOrThrow("updatedAt")))
                        assertEquals(123L,c.getLong(c.getColumnIndexOrThrow("createdAt")))
                        assertFalse(c.moveToNext())
                    }
                    db.query("SELECT query, searchedAt FROM recent_searches").use { c ->
                        assertEquals(if (version == 3) 1 else 0, c.count)
                        if (version == 3) { assertTrue(c.moveToFirst()); assertEquals("مثال", c.getString(0)); assertEquals(321L, c.getLong(1)) }
                    }
                    db.execSQL("INSERT INTO notes (title,content,updatedAt,createdAt) VALUES ('new','body',1,2)")
                    db.query("SELECT id,category,tags,isPinned FROM notes WHERE title='new'").use { c ->
                        assertTrue(c.moveToFirst())
                        assertEquals(124L,c.getLong(0))
                        assertEquals("Personal",c.getString(1))
                        assertEquals("",c.getString(2))
                        assertEquals(0,c.getInt(3))
                    }
                }
        } finally { context.deleteDatabase(name) }
    }
    @Test fun migrate2To4PreservesNotes() = verify(2)
    @Test fun migrate3To4PreservesNotesAndSearches() = verify(3)

    @Test fun unknownVersionFailsClosed() {
        val name = "migration-" + UUID.randomUUID().toString()
        try {
            fixture(1,name)
            Room.databaseBuilder(context,AppDatabase::class.java,name)
                .addMigrations(AppDatabase.MIGRATION_2_3,AppDatabase.MIGRATION_3_4)
                .allowMainThreadQueries().build().withRoom { room ->
                    try { room.openHelper.writableDatabase; fail("Unsupported schema unexpectedly opened") }
                    catch(expected: IllegalStateException) { assertTrue(expected.message.orEmpty().contains("migration",ignoreCase=true)) }
                }
            context.openOrCreateDatabase(name,Context.MODE_PRIVATE,null).use { db ->
                assertEquals(1,db.version)
                db.rawQuery("SELECT COUNT(*) FROM notes",null).use { cursor -> assertTrue(cursor.moveToFirst()); assertEquals(1,cursor.getInt(0)) }
            }
        } finally { context.deleteDatabase(name) }
    }
}
