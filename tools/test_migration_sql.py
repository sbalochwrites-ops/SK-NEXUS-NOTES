"""Execute the SQL in AppDatabase.kt against historic synthetic SQLite schemas.
Not a substitute for Android Room validation; no Firebase/API calls."""
import sqlite3, pathlib, re, unittest
source = (pathlib.Path(__file__).resolve().parents[1] / 'app/src/main/java/com/example/data/local/AppDatabase.kt').read_text()
sql = re.findall(r'db\.execSQL\("([^"]+)"\)', source)
assert len(sql) == 11, sql
old = """CREATE TABLE notes (id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,title TEXT NOT NULL,content TEXT NOT NULL,category TEXT NOT NULL,tags TEXT NOT NULL,isPinned INTEGER NOT NULL,updatedAt INTEGER NOT NULL,createdAt INTEGER NOT NULL)"""
notes = (4, "عنوان", "Urdu body", "Study", "#tag", 1, 567, 123)
class MigrationTest(unittest.TestCase):
    def fixture(self, version, empty=False):
        c=sqlite3.connect(":memory:",isolation_level=None)
        c.execute(old)
        if not empty:
            c.execute("INSERT INTO notes VALUES(?,?,?,?,?,?,?,?)",notes)
        c.execute("INSERT INTO notes VALUES(123,'deleted','body','Personal','',0,1,1)")
        c.execute("DELETE FROM notes WHERE id=123")
        if version==3:
            c.execute(sql[0]); c.execute("INSERT INTO recent_searches VALUES('مثال',321)")
        c.execute(f'PRAGMA user_version={version}')
        return c
    def migrate(self,c,version,fail=False):
        c.execute("BEGIN")
        try:
            for i,stmt in enumerate(sql[0 if version==2 else 1:]):
                c.execute(stmt)
                if fail and 'DROP TABLE `notes`' in stmt: raise RuntimeError('injected error')
            c.execute('PRAGMA user_version=4')
            c.execute("COMMIT")
        except:
            c.execute("ROLLBACK")
            raise
    def check(self, version,empty=False):
        c=self.fixture(version,empty)
        self.migrate(c,version)
        self.assertEqual(c.execute('SELECT * FROM notes').fetchall(), [] if empty else [notes])
        self.assertEqual(c.execute('SELECT * FROM recent_searches').fetchall(), [('مثال',321)] if version==3 else [])
        self.assertEqual(c.execute('PRAGMA user_version').fetchone()[0],4)
        self.assertEqual({x[1] for x in c.execute('PRAGMA index_list(notes)')},{'index_notes_category','index_notes_isPinned_updatedAt'})
        self.assertEqual([x[2] for x in c.execute('PRAGMA index_info(index_notes_isPinned_updatedAt)')],['isPinned','updatedAt'])
        c.execute("INSERT INTO notes(title,content,updatedAt,createdAt) VALUES('new','note',1,2)")
        self.assertEqual(c.execute("SELECT id,category,tags,isPinned FROM notes WHERE title='new'").fetchone(),(124,'Personal','',0))
        self.assertEqual(c.execute('PRAGMA integrity_check').fetchone()[0],'ok')
        c.close()
    def test_2_to_4(self): self.check(2)
    def test_3_to_4(self): self.check(3)
    def test_empty_but_sequence(self): self.check(3,True)
    def test_rollback_v2(self):
        c=self.fixture(2)
        with self.assertRaises(RuntimeError): self.migrate(c,2,True)
        self.assertEqual(c.execute('SELECT * FROM notes').fetchall(),[notes])
        self.assertEqual(c.execute('PRAGMA user_version').fetchone()[0],2)
        self.assertEqual(c.execute("SELECT count(*) FROM sqlite_master WHERE name='recent_searches'").fetchone()[0],0)
        self.assertEqual(c.execute("SELECT seq FROM sqlite_sequence WHERE name='notes'").fetchone()[0],123)
    def test_no_destructive_fallback(self):
        self.assertNotIn('fallbackToDestructiveMigration',source)
        self.assertIn('.addMigrations(MIGRATION_2_3, MIGRATION_3_4)',source)
if __name__=='__main__': unittest.main(verbosity=2)
