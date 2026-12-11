package dev.cadence.app.service

import android.Manifest
import android.annotation.SuppressLint
import android.app.PendingIntent
import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import dev.cadence.app.MainActivity
import dev.cadence.app.data.TaskEntity

/** SUBMITTED means Android accepted notify(), not that the user saw or heard it. */
enum class PromptOutcome { SUBMITTED, UNAVAILABLE }

object NotificationHelper {
    const val CHANNEL_ID = "cadence_execution_prompts"

    fun cancelTaskPrompt(context: Context, taskId: String) {
        NotificationManagerCompat.from(context).cancel(taskId, 0)
    }

    fun ensureChannel(context: Context) {
        val manager = context.getSystemService(NotificationManager::class.java) ?: return
        if (manager.getNotificationChannel(CHANNEL_ID) == null) {
            manager.createNotificationChannel(NotificationChannel(CHANNEL_ID, "Execution prompts", NotificationManager.IMPORTANCE_HIGH).apply {
                description = "Time-based prompts for tasks you chose to schedule."
                enableVibration(true)
                setSound(null, null)
                setShowBadge(true)
            })
        }
    }
    @SuppressLint("MissingPermission")
    fun postTaskPrompt(context: Context, task: TaskEntity): PromptOutcome {
        return try {
            ensureChannel(context)
            val manager = context.getSystemService(NotificationManager::class.java) ?: return PromptOutcome.UNAVAILABLE
            if (Build.VERSION.SDK_INT >= 33 && ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED) return PromptOutcome.UNAVAILABLE
            val channel = manager.getNotificationChannel(CHANNEL_ID) ?: return PromptOutcome.UNAVAILABLE
            val groupBlocked = channel.group?.let { manager.getNotificationChannelGroup(it)?.isBlocked } == true
            if (!NotificationManagerCompat.from(context).areNotificationsEnabled() ||
                channel.importance == NotificationManager.IMPORTANCE_NONE || groupBlocked) return PromptOutcome.UNAVAILABLE
            val notification = NotificationCompat.Builder(context, CHANNEL_ID)
                .setSmallIcon(android.R.drawable.ic_lock_idle_alarm)
                .setContentIntent(PendingIntent.getActivity(context, 0,
                    Intent(context, MainActivity::class.java).addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP),
                    PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE))
                .setContentTitle("Time for your next step")
                .setContentText(task.title)
                .setStyle(NotificationCompat.BigTextStyle().bigText(task.title))
                .setCategory(NotificationCompat.CATEGORY_REMINDER)
                .setPriority(NotificationCompat.PRIORITY_HIGH)
                .setAutoCancel(true).build()
            NotificationManagerCompat.from(context).notify(task.id, 0, notification)
            PromptOutcome.SUBMITTED
        } catch (_: SecurityException) { PromptOutcome.UNAVAILABLE }
        catch (_: RuntimeException) { PromptOutcome.UNAVAILABLE }
    }
}
