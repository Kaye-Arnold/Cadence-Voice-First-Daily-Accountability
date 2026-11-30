package com.cadence.accountability.alarm

import android.app.AlarmManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build
import android.provider.Settings
import com.cadence.accountability.data.TaskEntity

/**
 * Exact-alarm scheduling with HiOS/Android-12 survival rules:
 *  - If [AlarmManager.canScheduleExactAlarms] is false on API 31+, the caller
 *    should prompt via [exactAlarmPermissionIntent]; scheduling then falls back
 *    to [AlarmManager.setAndAllowWhileIdle] (inexact, Doze-friendly).
 *  - Every alarm carries the task id so [PromptReceiver] can load it from Room.
 */
object AlarmScheduler {

    const val ACTION_PROMPT = "com.cadence.accountability.ACTION_PROMPT"
    const val EXTRA_TASK_ID = "extra_task_id"

    fun canScheduleExactAlarms(context: Context): Boolean {
        val manager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            manager.canScheduleExactAlarms()
        } else true
    }

    /** Intent to ask the user for exact-alarm permission (Android 12+). */
    fun exactAlarmPermissionIntent(context: Context): Intent? {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            Intent(Settings.ACTION_REQUEST_SCHEDULE_EXACT_ALARM).apply {
                data = android.net.Uri.parse("package:${context.packageName}")
            }
        } else null
    }

    fun schedule(context: Context, task: TaskEntity) {
        val manager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
        val intent = Intent(context, PromptReceiver::class.java).apply {
            action = ACTION_PROMPT
            putExtra(EXTRA_TASK_ID, task.id)
        }
        val pending = PendingIntent.getBroadcast(
            context, task.id.toInt(), intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        val triggerAt = task.dueAtMillis
        if (canScheduleExactAlarms(context)) {
            try {
                manager.setExactAndAllowWhileIdle(
                    AlarmManager.RTC_WAKEUP, triggerAt, pending
                )
                return
            } catch (_: SecurityException) {
                // Fall through to inexact scheduling below.
            }
        }
        // Fallback: inexact but Doze-tolerant — never drop the prompt silently.
        manager.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, triggerAt, pending)
    }

    fun cancel(context: Context, taskId: Long) {
        val manager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
        val intent = Intent(context, PromptReceiver::class.java).apply {
            action = ACTION_PROMPT
        }
        val pending = PendingIntent.getBroadcast(
            context, taskId.toInt(), intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        manager.cancel(pending)
    }

    /** Re-register every upcoming alarm — called after reboot / time / timezone changes. */
    fun rescheduleAll(context: Context, tasks: List<TaskEntity>) {
        tasks.forEach { schedule(context, it) }
    }
}
