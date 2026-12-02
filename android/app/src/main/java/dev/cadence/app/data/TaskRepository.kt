package dev.cadence.app.data

import android.content.Context
import dev.cadence.app.domain.TaskStateMachine
import dev.cadence.app.service.TaskScheduler
import dev.cadence.app.receiver.AlarmBootReceiver
import kotlinx.coroutines.flow.Flow
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId

class TaskRepository(context: Context, private val dao: TaskDao) {
    private val scheduler = TaskScheduler(context.applicationContext)
    fun observeDay(day: LocalDate, zone: ZoneId): Flow<List<TaskEntity>> = dao.observeForDay(
        day.atStartOfDay(zone).toInstant().toEpochMilli(), day.plusDays(1).atStartOfDay(zone).toInstant().toEpochMilli())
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

    suspend fun add(title: String, scheduledTime: Long) {
        val clean = title.trim().take(120)
        require(clean.isNotEmpty()) { "Task title cannot be empty." }
        require(scheduledTime > System.currentTimeMillis()) { "Choose a time in the future." }
        val task = TaskEntity(title = clean, scheduledTime = scheduledTime)
        dao.insert(task)
        scheduler.reconcile(dao, task.id)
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
