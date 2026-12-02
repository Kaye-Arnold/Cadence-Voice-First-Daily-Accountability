package dev.cadence.app.data

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import dev.cadence.app.service.PromptOutcome
import dev.cadence.app.service.ReminderDelivery
import dev.cadence.app.service.ReminderDispatcher
import dev.cadence.app.service.SpeechPolicy
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.*
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class ReliabilityTest {
    private val context = ApplicationProvider.getApplicationContext<Context>()
    private val name = "reliability-test.db"
    @After fun cleanup() { context.deleteDatabase(name) }

    @Test fun submissionAndDenialAreDistinctAndRetriesAreExplicit() = runBlocking {
        context.deleteDatabase(name)
        val db = AppDatabase.build(context, name)
        try {
            val dao = db.taskDao()
            dao.insert(TaskEntity(id = "task", title = "Task", scheduledTime = 100))
            var attempts = 0
            val unavailable = ReminderDelivery(db) { attempts++; PromptOutcome.UNAVAILABLE }
            assertEquals(PromptOutcome.UNAVAILABLE, unavailable.deliver("task", 100, 101)!!.notificationOutcome)
            assertEquals("UNAVAILABLE", dao.getById("task")!!.reminderState)
            assertNull(dao.getById("task")!!.deliveredScheduledTime)
            assertNull(unavailable.deliver("task", 100, 102))
            assertEquals(1, attempts)
            assertEquals(1, dao.retryReminder("task"))
            val delivered = ReminderDelivery(db) { attempts++; PromptOutcome.SUBMITTED }
            assertNotNull(delivered.deliver("task", 100, 103))
            assertEquals("SUBMITTED", dao.getById("task")!!.reminderState)
            assertEquals(100L, dao.getById("task")!!.deliveredScheduledTime!!)
            assertNull(delivered.deliver("task", 100, 104))
            assertEquals(2, attempts)
            dao.insert(TaskEntity(id = "throws", title = "Throws", scheduledTime = 1))
            assertEquals(PromptOutcome.UNAVAILABLE, ReminderDelivery(db) { throw SecurityException("revoked") }.deliver("throws", 1, 2)!!.notificationOutcome)
            assertEquals("UNAVAILABLE", dao.getById("throws")!!.reminderState)
            assertNull(dao.getById("throws")!!.deliveredScheduledTime)
        } finally { db.close() }
    }

    @Test fun notificationOutcomesDoNotSuppressTheSpeechPath() = runBlocking {
        context.deleteDatabase(name)
        val db = AppDatabase.build(context, name)
        try {
            val dao = db.taskDao()
            for (outcome in PromptOutcome.entries) for (speechPermitted in listOf(false, true)) {
                val id = "${outcome.name}-$speechPermitted"
                dao.insert(TaskEntity(id = id, title = id, scheduledTime = 100))
                var submitCalls = 0
                var speechChecks = 0
                var spoken = 0
                val delivery = ReminderDelivery(db) { submitCalls++; outcome }
                val dispatcher = ReminderDispatcher(delivery::deliver) {
                    speechChecks++
                    // The same gate used by TtsService, with a fake speech engine.
                    if (SpeechPolicy.permitsSpeech(speechPermitted, true, true, true, true)) spoken++
                }
                assertNull(dispatcher.dispatch(id, 99, 101)) // stale alarm
                assertEquals(0, speechChecks)
                assertEquals(outcome, dispatcher.dispatch(id, 100, 101)!!.notificationOutcome)
                assertEquals(1, speechChecks)
                assertEquals(if (speechPermitted) 1 else 0, spoken)
                assertEquals(outcome.name, dao.getById(id)!!.reminderState)
                if (outcome == PromptOutcome.UNAVAILABLE) {
                    assertNull(dao.getById(id)!!.deliveredScheduledTime)
                } else {
                    assertEquals(100L, dao.getById(id)!!.deliveredScheduledTime!!)
                }
                assertNull(dispatcher.dispatch(id, 100, 102)) // duplicate must not speak
                assertEquals(1, submitCalls)
                assertEquals(1, speechChecks)
                if (outcome == PromptOutcome.UNAVAILABLE) assertEquals(1, dao.retryReminder(id))
            }
        } finally { db.close() }
    }

    @Test fun interruptedAndMissedRemindersRemainRecoverable() = runBlocking {
        context.deleteDatabase(name)
        val db = AppDatabase.build(context, name)
        try {
            val dao = db.taskDao()
            dao.insert(TaskEntity(id = "claim", title = "Claim", scheduledTime = 10))
            assertEquals(1, dao.claimDue("claim", 10, 100))
            assertEquals("CLAIMED", dao.getById("claim")!!.reminderState)
            assertEquals(0, dao.recoverInterrupted(99, 101))
            assertEquals(1, dao.recoverInterrupted(100, 200))
            assertEquals("RECOVERY", dao.getById("claim")!!.reminderState)
            assertNull(dao.getById("claim")!!.deliveredScheduledTime)
            assertEquals(0, dao.finishClaim("claim", 10, 100, "SUBMITTED"))
            assertEquals(1, dao.retryReminder("claim"))
            dao.insert(TaskEntity(id = "missed", title = "Missed", scheduledTime = 1))
            assertEquals(1, dao.markMissed("missed", 1))
            assertEquals("MISSED", dao.getById("missed")!!.reminderState)
            assertNull(dao.getById("missed")!!.deliveredScheduledTime)
            assertEquals(1, dao.retryReminder("missed"))
        } finally { db.close() }
    }

    @Test fun staleAlarmsAndCompletionCannotPartiallyWrite() = runBlocking {
        context.deleteDatabase(name)
        val db = AppDatabase.build(context, name)
        try {
            val dao = db.taskDao()
            dao.insert(TaskEntity(id = "task", title = "Task", scheduledTime = 100))
            assertEquals(0, dao.completeWithReport("task", "wrong state"))
            assertNull(dao.getById("task")!!.reportText)
            assertEquals(1, dao.transitionIfCurrent("task", TaskStatus.PENDING, TaskStatus.RESCHEDULED, 200))
            assertEquals(0, dao.claimDue("task", 100, 300))
            assertEquals(1, dao.transitionIfCurrent("task", TaskStatus.RESCHEDULED, TaskStatus.IN_PROGRESS, 200))
            assertEquals(0, dao.transitionIfCurrent("task", TaskStatus.IN_PROGRESS, TaskStatus.COMPLETED, 200))
            assertEquals(1, dao.completeWithReport("task", "Completed successfully"))
            val result = dao.getById("task")!!
            assertEquals(TaskStatus.COMPLETED, result.status)
            assertEquals("Completed successfully", result.reportText)
            assertEquals("Completed successfully", dao.getReports("task").single().reportText)
            assertEquals(0, dao.completeWithReport("task", "stale retry"))
            assertEquals("Completed successfully", dao.getById("task")!!.reportText)
            assertEquals(1, dao.transitionIfCurrent("task", TaskStatus.COMPLETED, TaskStatus.PENDING, 400))
            assertEquals(1, dao.transitionIfCurrent("task", TaskStatus.PENDING, TaskStatus.IN_PROGRESS, 400))
            assertEquals(1, dao.completeWithReport("task", "Second report"))
            assertEquals(listOf("Completed successfully", "Second report"), dao.getReports("task").map { it.reportText })
        } finally { db.close() }
    }

    @Test fun failedReportInsertRollsBackCompletion() = runBlocking {
        context.deleteDatabase(name)
        val db = AppDatabase.build(context, name)
        try {
            val dao = db.taskDao()
            dao.insert(TaskEntity(id = "rollback", title = "Rollback", scheduledTime = 10))
            assertEquals(1, dao.transitionIfCurrent("rollback", TaskStatus.PENDING, TaskStatus.IN_PROGRESS, 10))
            db.openHelper.writableDatabase.execSQL("CREATE TRIGGER fail_report BEFORE INSERT ON task_reports BEGIN SELECT RAISE(ABORT, 'test failure'); END")
            try {
                dao.completeWithReport("rollback", "not committed")
                fail("Expected report write to fail")
            } catch (_: android.database.sqlite.SQLiteException) { }
            assertEquals(TaskStatus.IN_PROGRESS, dao.getById("rollback")!!.status)
            assertNull(dao.getById("rollback")!!.reportText)
            assertTrue(dao.getReports("rollback").isEmpty())
        } finally { db.close() }
    }

    @Test fun versionTwoClaimsMigrateToUnknownNotSubmitted() = runBlocking {
        context.deleteDatabase(name)
        context.openOrCreateDatabase(name, 0, null).use { db ->
            db.execSQL("CREATE TABLE tasks (id TEXT NOT NULL PRIMARY KEY, title TEXT NOT NULL, scheduledTime INTEGER NOT NULL, status TEXT NOT NULL, category TEXT NOT NULL, createdAt INTEGER NOT NULL, reportText TEXT, deliveredScheduledTime INTEGER)")
            db.execSQL("CREATE TABLE daily_reflections (localDate TEXT NOT NULL PRIMARY KEY, text TEXT NOT NULL)")
            db.execSQL("INSERT INTO tasks VALUES ('old', 'Old', 10, 'PENDING', 'Personal', 0, NULL, 10)")
            db.version = 2
        }
        val db = AppDatabase.build(context, name)
        try {
            assertEquals("LEGACY_UNKNOWN", db.taskDao().getById("old")!!.reminderState)
            assertEquals(1, db.taskDao().retryReminder("old"))
        } finally { db.close() }
    }
}
