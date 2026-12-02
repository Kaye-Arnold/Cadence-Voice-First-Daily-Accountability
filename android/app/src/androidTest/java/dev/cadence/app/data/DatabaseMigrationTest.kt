package dev.cadence.app.data

import android.content.Context
import android.database.sqlite.SQLiteException
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.*
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class DatabaseMigrationTest {
    private val context = ApplicationProvider.getApplicationContext<Context>()
    private val name = "migration-test.db"
    @After fun cleanup() { context.deleteDatabase(name) }

    @Test fun freshDatabaseRejectsEveryUnlistedTransition() = runBlocking {
        context.deleteDatabase(name)
        val db = AppDatabase.build(context, name)
        val paths = mapOf(
            TaskStatus.PENDING to emptyList(),
            TaskStatus.IN_PROGRESS to listOf(TaskStatus.IN_PROGRESS),
            TaskStatus.COMPLETED to listOf(TaskStatus.IN_PROGRESS, TaskStatus.COMPLETED),
            TaskStatus.SNOOZED to listOf(TaskStatus.IN_PROGRESS, TaskStatus.SNOOZED),
            TaskStatus.RESCHEDULED to listOf(TaskStatus.RESCHEDULED),
            TaskStatus.SKIPPED to listOf(TaskStatus.SKIPPED)
        )
        try {
            val dao = db.taskDao()
            for (from in TaskStatus.entries) for (to in TaskStatus.entries) {
                if (from == to) continue
                val id = "$from-$to"
                dao.insert(TaskEntity(id = id, title = id, scheduledTime = 10))
                var state = TaskStatus.PENDING
                for (next in paths.getValue(from)) {
                    val changed = if (next == TaskStatus.COMPLETED) dao.completeWithReport(id, "report") else dao.transitionIfCurrent(id, state, next, 10)
                    assertEquals(1, changed); state = next
                }
                val expected = dev.cadence.app.domain.TaskStateMachine.canTransition(from, to)
                try {
                    val changed = if (to == TaskStatus.COMPLETED) dao.completeWithReport(id, "report") else dao.transitionIfCurrent(id, from, to, 10)
                    if (expected) assertEquals(1, changed) else assertEquals(0, changed)
                } catch (e: SQLiteException) {
                    assertFalse("Unexpectedly rejected $from -> $to", expected)
                }
            }
        } finally { db.close() }
    }

    @Test fun migratesVersionOneAndEnforcesTransitionsAndDelivery() = runBlocking {
        context.deleteDatabase(name)
        context.openOrCreateDatabase(name, 0, null).use { db ->
            db.execSQL("CREATE TABLE IF NOT EXISTS tasks (id TEXT NOT NULL PRIMARY KEY, title TEXT NOT NULL, scheduledTime INTEGER NOT NULL, status TEXT NOT NULL, category TEXT NOT NULL, createdAt INTEGER NOT NULL)")
            db.execSQL("INSERT INTO tasks VALUES ('old', 'Existing task', 1, 'PENDING', 'Personal', 0)")
            db.version = 1
        }
        val db = AppDatabase.build(context, name)
        try {
            val dao = db.taskDao()
            val old = dao.getById("old")!!
            assertEquals("Existing task", old.title)
            assertEquals(1L, old.deliveredScheduledTime!!)
            try {
                dao.transitionIfCurrent("old", TaskStatus.PENDING, TaskStatus.COMPLETED, 1)
                fail("Database accepted illegal transition")
            } catch (_: SQLiteException) { }
            assertEquals(1, dao.transitionIfCurrent("old", TaskStatus.PENDING, TaskStatus.IN_PROGRESS, 1))
            assertEquals(0, dao.claimDue("old", 1, 2))
            assertEquals(1, dao.transitionIfCurrent("old", TaskStatus.IN_PROGRESS, TaskStatus.SNOOZED, 10))
            assertEquals(0, dao.claimDue("old", 10, 9))
            assertEquals(0, dao.claimDue("old", 1, 11))
            assertEquals(1, dao.claimDue("old", 10, 11))
            assertEquals(0, dao.claimDue("old", 10, 11))
            assertEquals(1, dao.transitionIfCurrent("old", TaskStatus.SNOOZED, TaskStatus.IN_PROGRESS, 10))
            assertEquals(1, dao.completeWithReport("old", "Made progress"))
            assertEquals("Made progress", dao.getById("old")!!.reportText)
            dao.saveReflection(DailyReflection("2026-11-30", "A good day"))
        } finally { db.close() }
    }
}
