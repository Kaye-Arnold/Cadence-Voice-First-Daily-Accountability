package dev.cadence.app.service

import androidx.room.withTransaction
import dev.cadence.app.data.AppDatabase
import dev.cadence.app.data.TaskEntity

data class ReminderResult(val task: TaskEntity, val notificationOutcome: PromptOutcome)

/** Stores claim separately from submission. A crashed claim is recoverable, not "delivered". */
class ReminderDelivery(private val db: AppDatabase, private val submit: (TaskEntity) -> PromptOutcome) {
    suspend fun deliver(id: String, scheduled: Long, now: Long): ReminderResult? {
        val dao = db.taskDao()
        if (dao.claimDue(id, scheduled, now) != 1) return null
        return db.withTransaction {
            val task = dao.getById(id) ?: return@withTransaction null
            if (task.scheduledTime != scheduled || task.reminderState != "CLAIMED" || task.reminderClaimedAt != now) return@withTransaction null
            val outcome = try { submit(task) } catch (_: RuntimeException) { PromptOutcome.UNAVAILABLE }
            if (dao.finishClaim(id, scheduled, now, outcome.name) != 1) return@withTransaction null
            ReminderResult(task, outcome)
        }
    }
}
