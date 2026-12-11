package dev.cadence.app.service

import android.app.AlarmManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Build
import dev.cadence.app.data.TaskEntity
import dev.cadence.app.data.TaskDao
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import dev.cadence.app.data.TaskStatus
import dev.cadence.app.receiver.AlarmReceiver

/** Uses exact alarms only when the user has granted special access; otherwise schedules inexactly. */
class TaskScheduler(private val context: Context) {
    enum class Precision { EXACT, INEXACT_FALLBACK }

    /** Re-read Room under a shared lock to converge after concurrent state changes. */
    suspend fun reconcile(dao: TaskDao, taskId: String): Precision? = reconcileMutex.withLock {
        val current = dao.getById(taskId)
        if (current == null) { cancel(taskId); null } else schedule(current)
    }

    private fun schedule(task: TaskEntity): Precision? {
        if (task.status !in setOf(TaskStatus.PENDING, TaskStatus.SNOOZED, TaskStatus.RESCHEDULED) || task.reminderState != "PENDING") {
            cancel(task.id)
            return null
        }
        val alarmManager = context.getSystemService(AlarmManager::class.java) ?: return null
        val pendingIntent = pendingIntent(task.id, PendingIntent.FLAG_UPDATE_CURRENT, task.scheduledTime) ?: return null
        val triggerAt = maxOf(task.scheduledTime, System.currentTimeMillis() + 1_000L)
        return try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S && alarmManager.canScheduleExactAlarms()) {
                alarmManager.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, triggerAt, pendingIntent)
                Precision.EXACT
            } else {
                alarmManager.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, triggerAt, pendingIntent)
                Precision.INEXACT_FALLBACK
            }
        } catch (_: SecurityException) {
            // Permission can be revoked between canScheduleExactAlarms() and the exact call.
            alarmManager.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, triggerAt, pendingIntent)
            Precision.INEXACT_FALLBACK
        }
    }

    fun cancel(taskId: String) {
        val manager = context.getSystemService(AlarmManager::class.java) ?: return
        val existing = pendingIntent(taskId, PendingIntent.FLAG_NO_CREATE) ?: return
        manager.cancel(existing)
        existing.cancel()
    }

    /** With FLAG_NO_CREATE, returns null when no matching alarm intent exists. */
    private fun pendingIntent(taskId: String, flags: Int, scheduledTime: Long? = null): PendingIntent? {
        val intent = Intent(context, AlarmReceiver::class.java).apply {
            action = ACTION_TASK_REMINDER
            data = Uri.parse("cadence://reminder/$taskId")
            putExtra(EXTRA_TASK_ID, taskId)
            if (scheduledTime != null) putExtra(EXTRA_SCHEDULED_TIME, scheduledTime)
        }
        return PendingIntent.getBroadcast(
            context,
            0,
            intent,
            flags or PendingIntent.FLAG_IMMUTABLE
        )
    }

    companion object {
        private val reconcileMutex = Mutex()
        const val ACTION_TASK_REMINDER = "dev.cadence.app.action.TASK_REMINDER"
        const val EXTRA_TASK_ID = "extra_task_id"
        const val EXTRA_SCHEDULED_TIME = "extra_scheduled_time"
    }
}
