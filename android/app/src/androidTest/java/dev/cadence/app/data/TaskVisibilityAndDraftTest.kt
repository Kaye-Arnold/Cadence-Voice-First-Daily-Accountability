package dev.cadence.app.data

import android.content.Context
import android.database.sqlite.SQLiteException
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.*
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class TaskVisibilityAndDraftTest {
    private val context = ApplicationProvider.getApplicationContext<Context>()
    private val name = "visibility-draft-test.db"
    @After fun cleanup() { context.deleteDatabase(name) }

    @Test fun failedCreationPreservesTheDraftAndSuccessClearsItAtomically() = runBlocking {
        context.deleteDatabase(name)
        val db = AppDatabase.build(context, name)
        try {
            val dao = db.taskDao()
            val draft = TaskDraft(title = "My draft", scheduledTime = 100)
            dao.saveDraft(draft)
            db.openHelper.writableDatabase.execSQL("CREATE TRIGGER fail_task BEFORE INSERT ON tasks BEGIN SELECT RAISE(ABORT, 'test failure'); END")
            try {
                dao.createFromDraft(draft, TaskEntity(id = "one", title = "My draft", scheduledTime = 100))
                fail("Expected insertion failure")
            } catch (_: SQLiteException) { }
            assertEquals(draft, dao.getDraft())
            assertNull(dao.getById("one"))
            db.openHelper.writableDatabase.execSQL("DROP TRIGGER fail_task")
            try {
                dao.createFromDraft(draft.copy(title = "stale"), TaskEntity(id = "two", title = "stale", scheduledTime = 100))
                fail("Expected stale draft rejection")
            } catch (_: IllegalStateException) { }
            assertNull(dao.getById("two"))
            assertEquals(draft, dao.getDraft())
            dao.createFromDraft(draft, TaskEntity(id = "one", title = "My draft", scheduledTime = 100))
            assertNotNull(dao.getById("one"))
            assertNull(dao.getDraft())
        } finally { db.close() }
    }

    @Test fun activeAndHistoryQueriesIncludeReopenedTasksAndAllTheirReports() = runBlocking {
        context.deleteDatabase(name)
        val db = AppDatabase.build(context, name)
        try {
            val dao = db.taskDao()
            dao.insert(TaskEntity(id = "future", title = "Future", scheduledTime = 200))
            dao.insert(TaskEntity(id = "repeat", title = "Repeat", scheduledTime = 10))
            dao.insert(TaskEntity(id = "skipped", title = "Skipped", scheduledTime = 10))
            assertEquals(1, dao.transitionIfCurrent("skipped", TaskStatus.PENDING, TaskStatus.SKIPPED, 10))
            assertEquals(1, dao.transitionIfCurrent("repeat", TaskStatus.PENDING, TaskStatus.IN_PROGRESS, 10))
            assertEquals(1, dao.completeWithReport("repeat", "first"))
            assertEquals(1, dao.transitionIfCurrent("repeat", TaskStatus.COMPLETED, TaskStatus.PENDING, 100))
            assertEquals(1, dao.transitionIfCurrent("repeat", TaskStatus.PENDING, TaskStatus.IN_PROGRESS, 100))
            assertEquals(1, dao.completeWithReport("repeat", "second"))
            assertEquals(1, dao.transitionIfCurrent("repeat", TaskStatus.COMPLETED, TaskStatus.PENDING, 300))
            assertEquals(listOf("future", "repeat"), dao.observeActive().first().map { it.id })
            assertEquals(setOf("repeat", "skipped"), dao.observeHistory().first().map { it.id }.toSet())
            assertEquals(listOf("second", "first"), dao.observeReports("repeat").first().map { it.reportText })
        } finally { db.close() }
    }

    @Test fun deletionRemovesReportsAndRejectsAStaleReminder() = runBlocking {
        val db = AppDatabase.build(context, name)
        try {
            val dao = db.taskDao()
            val task = TaskEntity(title = "Delete me", scheduledTime = 100)
            dao.insert(task)
            assertEquals(1, dao.transitionIfCurrent(task.id, TaskStatus.PENDING, TaskStatus.IN_PROGRESS, 100))
            assertEquals(1, dao.completeWithReport(task.id, "Saved report"))
            assertEquals(1, dao.transitionIfCurrent(task.id, TaskStatus.COMPLETED, TaskStatus.PENDING, 200))
            assertEquals(200L, dao.getById(task.id)!!.scheduledTime)
            val other = TaskEntity(title = "Keep me", scheduledTime = 300)
            dao.insert(other)

            db.openHelper.writableDatabase.execSQL("CREATE TRIGGER fail_delete BEFORE DELETE ON task_reports BEGIN SELECT RAISE(ABORT, 'test failure'); END")
            try {
                dao.deleteWithReports(task.id)
                fail("Expected report deletion to fail")
            } catch (_: SQLiteException) { }
            assertNotNull(dao.getById(task.id))
            assertEquals(1, dao.getReports(task.id).size)
            db.openHelper.writableDatabase.execSQL("DROP TRIGGER fail_delete")

            assertNull(TaskRepository(context, dao).deleteTask(task.id))
            assertNull(dao.getById(task.id))
            assertTrue(dao.getReports(task.id).isEmpty())
            assertEquals(0, dao.claimDue(task.id, 200, 201))
            assertNotNull(dao.getById(other.id))
        } finally { db.close() }
    }

    @Test fun migratesV3DataAndStartsWithNoCreationDraft() = runBlocking {
        context.deleteDatabase(name)
        context.openOrCreateDatabase(name, 0, null).use { db ->
            db.execSQL("CREATE TABLE tasks (id TEXT NOT NULL PRIMARY KEY, title TEXT NOT NULL, scheduledTime INTEGER NOT NULL, status TEXT NOT NULL, category TEXT NOT NULL, createdAt INTEGER NOT NULL, reportText TEXT, deliveredScheduledTime INTEGER, reminderState TEXT NOT NULL DEFAULT 'PENDING', reminderClaimedAt INTEGER)")
            db.execSQL("CREATE TABLE daily_reflections (localDate TEXT NOT NULL PRIMARY KEY, text TEXT NOT NULL)")
            db.execSQL("CREATE TABLE task_reports (id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, taskId TEXT NOT NULL, reportText TEXT NOT NULL, createdAt INTEGER NOT NULL)")
            db.execSQL("INSERT INTO tasks VALUES ('old', 'Old', 10, 'COMPLETED', 'Personal', 0, 'report', NULL, 'PENDING', NULL)")
            db.execSQL("INSERT INTO task_reports (taskId, reportText, createdAt) VALUES ('old', 'report', 1)")
            db.version = 3
        }
        val db = AppDatabase.build(context, name)
        try {
            val dao = db.taskDao()
            assertNull(dao.getDraft())
            assertEquals("report", dao.observeReports("old").first().single().reportText)
            assertEquals("old", dao.observeHistory().first().single().id)
            dao.saveDraft(TaskDraft(title = "new", scheduledTime = 100))
            assertEquals("new", dao.getDraft()!!.title)
        } finally { db.close() }
    }
}
