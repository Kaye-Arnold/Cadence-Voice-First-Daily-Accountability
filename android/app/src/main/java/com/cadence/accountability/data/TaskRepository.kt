package com.cadence.accountability.data

import kotlinx.coroutines.flow.Flow
import androidx.room.withTransaction

/**
 * Single source of truth for task mutations. Every status change is validated
 * through [TaskStateMachine] before it touches Room — illegal transitions throw
 * and never reach the database.
 */
class TaskRepository(private val db: CadenceDatabase) {

    private val dao = db.taskDao()

    fun observeAll(): Flow<List<TaskEntity>> = dao.observeAll()
    fun observeActive(): Flow<List<TaskEntity>> = dao.observeActive()
    fun observeCompletedCount(): Flow<Int> = dao.observeCompletedCount()

    suspend fun addTask(title: String, dueAtMillis: Long, notes: String = ""): Long {
        require(title.isNotBlank()) { "Task title must not be blank" }
        return dao.insert(
            TaskEntity(title = title.trim(), dueAtMillis = dueAtMillis, notes = notes.trim())
        )
    }

    suspend fun transition(id: Long, to: TaskStatus, reportText: String? = null): TaskEntity = db.withTransaction {
        val task = dao.getById(id) ?: throw NoSuchElementException("Task $id not found")
        TaskStateMachine.requireTransition(task.status, to)
        val now = System.currentTimeMillis()
        val updated = when (to) {
            TaskStatus.SNOOZED -> task.copy(
                status = to,
                dueAtMillis = now + TaskStateMachine.SNOOZE_MILLIS,
                snoozeCount = task.snoozeCount + 1,
                updatedAtMillis = now
            )
            TaskStatus.COMPLETED -> task.copy(
                status = to,
                reportText = reportText ?: task.reportText,
                updatedAtMillis = now
            )
            // One-tap revert / rollover: COMPLETED & SKIPPED -> PENDING pushes to tomorrow.
            TaskStatus.PENDING -> if (task.status == TaskStatus.COMPLETED ||
                task.status == TaskStatus.SKIPPED
            ) {
                val next = java.util.Calendar.getInstance().apply {
                    timeInMillis = task.dueAtMillis
                    do { add(java.util.Calendar.DAY_OF_YEAR, 1) } while (timeInMillis <= now)
                }
                task.copy(status = to, dueAtMillis = next.timeInMillis, updatedAtMillis = now)
            } else task.copy(status = to, updatedAtMillis = now)
            else -> task.copy(status = to, updatedAtMillis = now)
        }
        dao.update(updated)
        updated
    }

    suspend fun reschedule(id: Long, newDueAtMillis: Long): TaskEntity = db.withTransaction {
        val task = dao.getById(id) ?: throw NoSuchElementException("Task $id not found")
        TaskStateMachine.requireTransition(task.status, TaskStatus.RESCHEDULED)
        val updated = task.copy(
            status = TaskStatus.RESCHEDULED,
            dueAtMillis = newDueAtMillis,
            updatedAtMillis = System.currentTimeMillis()
        )
        dao.update(updated)
        updated
    }

    suspend fun saveReflection(id: Long, text: String) = db.withTransaction {
        val task = dao.getById(id) ?: throw NoSuchElementException("Task $id not found")
        dao.update(task.copy(reflectionText = text.trim(), updatedAtMillis = System.currentTimeMillis()))
    }

    suspend fun delete(id: Long) = dao.deleteById(id)

    suspend fun upcoming(): List<TaskEntity> =
        dao.getUpcoming()
}
