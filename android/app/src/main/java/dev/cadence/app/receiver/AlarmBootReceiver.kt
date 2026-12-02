package dev.cadence.app.receiver

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import dev.cadence.app.data.AppDatabase
import dev.cadence.app.service.TaskScheduler
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

class AlarmBootReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action !in setOf(Intent.ACTION_BOOT_COMPLETED, Intent.ACTION_TIME_CHANGED,
                Intent.ACTION_TIMEZONE_CHANGED, Intent.ACTION_MY_PACKAGE_REPLACED,
                "android.app.action.SCHEDULE_EXACT_ALARM_PERMISSION_STATE_CHANGED")) return
        val pending = goAsync()
        val app = context.applicationContext
        CoroutineScope(Dispatchers.IO).launch {
            try {
                val dao = AppDatabase.getInstance(app).taskDao()
                val scheduler = TaskScheduler(app)
                val now = System.currentTimeMillis()
                dao.recoverInterrupted(now - CLAIM_LEASE_MS, now)
                dao.getAlarmEligibleTasks().forEach { task ->
                    if (task.scheduledTime < now - MISSED_GRACE_MS) {
                        // Old reminders stay visible in the task list but are not replayed.
                        dao.markMissed(task.id, task.scheduledTime)
                    } else scheduler.reconcile(dao, task.id)
                }
            } finally { pending.finish() }
        }
    }
    companion object { const val MISSED_GRACE_MS = 15 * 60_000L; const val CLAIM_LEASE_MS = 2 * 60_000L }
}
