package com.cadence.accountability.alarm

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import com.cadence.accountability.data.CadenceDatabase
import com.cadence.accountability.data.TaskStatus
import com.cadence.accountability.notify.NotificationHelper
import com.cadence.accountability.voice.VoiceEngine
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class PromptReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action != AlarmScheduler.ACTION_PROMPT) return
        val id = intent.getLongExtra(AlarmScheduler.EXTRA_TASK_ID, -1)
        if (id < 0) return
        val pending = goAsync()
        val app = context.applicationContext
        CoroutineScope(Dispatchers.IO).launch {
            try {
                val task = CadenceDatabase.getInstance(app).taskDao().getById(id) ?: return@launch
                if (task.status !in setOf(TaskStatus.PENDING, TaskStatus.SNOOZED, TaskStatus.RESCHEDULED)) return@launch
                if (task.dueAtMillis > System.currentTimeMillis() + 1000) {
                    AlarmScheduler.schedule(app, task)
                    return@launch
                }
                NotificationHelper.showPrompt(app, id, "Time for your next step", task.title)
                withContext(Dispatchers.Main) { VoiceEngine.speak(app, "Time for: ${task.title}") }
            } finally { pending.finish() }
        }
    }
}
