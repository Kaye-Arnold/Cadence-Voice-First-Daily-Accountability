package dev.cadence.app.receiver

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import dev.cadence.app.data.AppDatabase
import dev.cadence.app.service.NotificationHelper
import dev.cadence.app.service.ReminderDelivery
import dev.cadence.app.service.TaskScheduler
import dev.cadence.app.service.TtsService
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class AlarmReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action != TaskScheduler.ACTION_TASK_REMINDER) return
        val id = intent.getStringExtra(TaskScheduler.EXTRA_TASK_ID) ?: return
        val scheduled = intent.getLongExtra(TaskScheduler.EXTRA_SCHEDULED_TIME, -1)
        if (scheduled < 0) return
        val pending = goAsync()
        val app = context.applicationContext
        CoroutineScope(Dispatchers.IO).launch {
            try {
                val db = AppDatabase.getInstance(app)
                val task = ReminderDelivery(db) { NotificationHelper.postTaskPrompt(app, it) }
                    .deliver(id, scheduled, System.currentTimeMillis()) ?: return@launch
                // Speech is optional; successful notify() is not proof the user saw it.
                withContext(Dispatchers.Main) { TtsService(app).announce(task) }
            } finally { pending.finish() }
        }
    }
}
