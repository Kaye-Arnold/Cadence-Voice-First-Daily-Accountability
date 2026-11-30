package com.cadence.accountability

import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.cadence.accountability.data.CadenceDatabase
import com.cadence.accountability.data.TaskEntity
import com.cadence.accountability.data.TaskStatus
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.fail
import org.junit.Test
import org.junit.runner.RunWith

/** Verify the SQLite trigger, not just the Kotlin state-machine helper. */
@RunWith(AndroidJUnit4::class)
class TaskDatabaseTest {
    @Test fun illegalDirectDaoUpdateIsRejected() = runBlocking {
        val db = CadenceDatabase.getInstance(ApplicationProvider.getApplicationContext())
        val dao = db.taskDao()
        val id = dao.insert(TaskEntity(title = "test", dueAtMillis = System.currentTimeMillis()))
        try {
            val task = dao.getById(id)!!
            try {
                dao.update(task.copy(status = TaskStatus.COMPLETED))
                fail("SQLite must reject PENDING -> COMPLETED")
            } catch (_: android.database.sqlite.SQLiteException) { }
            assertEquals(TaskStatus.PENDING, dao.getById(id)!!.status)
            dao.update(task.copy(status = TaskStatus.IN_PROGRESS))
            assertEquals(TaskStatus.IN_PROGRESS, dao.getById(id)!!.status)
        } finally { dao.deleteById(id) }
    }
}
