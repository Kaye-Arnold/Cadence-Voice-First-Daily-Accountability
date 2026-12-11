package dev.cadence.app.data

import android.content.Context
import dev.cadence.app.domain.TaskStateMachine
import dev.cadence.app.receiver.AlarmBootReceiver
import dev.cadence.app.service.NotificationHelper
import dev.cadence.app.service.TaskScheduler
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.withContext
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId

class TaskRepository(context: Context, private val dao: TaskDao) : TaskDraftStore {
    private val appContext = context.applicationContext
    private val scheduler = TaskScheduler(appContext)

    /**
     * Deletes the task and its report history in one Room transaction, then cancels its alarm and
     * notification. Room is authoritative: an already-queued alarm cannot claim a deleted task.
     * Returns a warning when Android-side cleanup failed after the delete committed.
     */
    suspend fun deleteTask(id: String): String? = withContext(NonCancellable) {
        dao.deleteWithReports(id)
        val alarm = runCatching { scheduler.reconcile(dao, id) }
        val notification = runCatching { NotificationHelper.cancelTaskPrompt(appContext, id) }
        if (alarm.isFailure || notification.isFailure) {
            "Task deleted, but Android may not have cleared its reminder."
        } else null
    }
    fun observeDay(day: LocalDate, zone: ZoneId): Flow<List<TaskEntity>> = dao.observeForDay(
        day.atStartOfDay(zone).toInstant().toEpochMilli(), day.plusDays(1).atStartOfDay(zone).toInstant().toEpochMilli())
    fun observeActive() = dao.observeActive()
    fun observeHistory() = dao.observeHistory()
    fun observeReports(id: String) = dao.observeReports(id)
    fun observeReflection(day: LocalDate) = dao.observeReflection(day.toString())
    suspend fun saveReflection(day: LocalDate, text: String) = dao.saveReflection(DailyReflection(day.toString(), text.trim()))
    suspend fun completeWithReport(id: String, report: String): Boolean {
        val changed = dao.completeWithReport(id, report.trim()) == 1
        if (changed) scheduler.reconcile(dao, id)
        return changed
    }
    suspend fun retryReminder(id: String): Boolean {
        if (dao.retryReminder(id) != 1) return false
        scheduler.reconcile(dao, id)
        return true
    }
    suspend fun recoverInterruptedClaims(now: Long) = dao.recoverInterrupted(now - AlarmBootReceiver.CLAIM_LEASE_MS, now)
    /** Recover alarms lost across force-stop, interrupted scheduling or app process death. */
    suspend fun recoverAlarmsOnStart(now: Long) {
        recoverInterruptedClaims(now)
        dao.getAlarmEligibleTasks().forEach { task ->
            if (task.scheduledTime < now - AlarmBootReceiver.MISSED_GRACE_MS) {
                dao.markMissed(task.id, task.scheduledTime)
            } else scheduler.reconcile(dao, task.id)
        }
    }

    override suspend fun loadDraft(): TaskDraft? = dao.getDraft()
    override suspend fun saveDraft(draft: TaskDraft) = dao.saveDraft(draft)
    /** Task insert and draft removal commit together. Scheduling is a separate best-effort step. */
    override suspend fun createFromDraft(draft: TaskDraft): String? {
        val clean = draft.title.trim().take(120)
        require(clean.isNotEmpty()) { "Task title cannot be empty." }
        require(draft.scheduledTime > System.currentTimeMillis()) { "Choose a time in the future." }
        val task = TaskEntity(title = clean, scheduledTime = draft.scheduledTime)
        dao.createFromDraft(draft, task)
        return try {
            if (scheduler.reconcile(dao, task.id) == null)
                "Task saved, but its reminder could not be scheduled. Open the app again to retry recovery."
            else null
        } catch (e: kotlinx.coroutines.CancellationException) {
            throw e
        } catch (_: Exception) {
            "Task saved, but its reminder could not be scheduled. Open the app again to retry recovery."
        }
    }
    suspend fun transition(id: String, target: TaskStatus, customTime: Long? = null): Boolean {
        if (target == TaskStatus.COMPLETED) return false // Completion must include its report.
        val current = dao.getById(id) ?: return false
        if (!TaskStateMachine.canTransition(current.status, target)) return false
        val nextTime = when (target) {
            TaskStatus.SNOOZED -> System.currentTimeMillis() + 10 * 60_000L
            TaskStatus.RESCHEDULED -> customTime?.takeIf { it > System.currentTimeMillis() } ?: return false
            else -> current.scheduledTime
        }
        val changed = dao.transitionIfCurrent(id, current.status, target, nextTime) == 1
        if (changed) {
            scheduler.reconcile(dao, id)
        }
        return changed
    }
    suspend fun reopenForTomorrow(id: String): Boolean {
        val current = dao.getById(id) ?: return false
        if (!TaskStateMachine.canTransition(current.status, TaskStatus.PENDING)) return false
        val zone = ZoneId.systemDefault()
        val previousTime = Instant.ofEpochMilli(current.scheduledTime).atZone(zone).toLocalTime()
        val next = LocalDate.now(zone).plusDays(1).atTime(previousTime).atZone(zone).toInstant().toEpochMilli()
        val changed = dao.transitionIfCurrent(id, current.status, TaskStatus.PENDING, next) == 1
        if (changed) scheduler.reconcile(dao, id)
        return changed
    }
    suspend fun rescheduleOneHour(id: String): Boolean = transition(id, TaskStatus.RESCHEDULED, System.currentTimeMillis() + 60 * 60_000L)
}
