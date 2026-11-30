package dev.cadence.app.data

import androidx.room.Entity
import androidx.room.PrimaryKey
import java.util.UUID

@Entity(tableName = "tasks")
data class TaskEntity(
    @PrimaryKey val id: String = UUID.randomUUID().toString(),
    val title: String,
    val scheduledTime: Long,
    val status: TaskStatus = TaskStatus.PENDING,
    val category: String = "Personal",
    val createdAt: Long = System.currentTimeMillis(),
    val reportText: String? = null,
    /** The scheduled instant most recently claimed for delivery, or null if not claimed. */
    val deliveredScheduledTime: Long? = null
)

@Entity(tableName = "daily_reflections")
data class DailyReflection(@PrimaryKey val localDate: String, val text: String)

enum class TaskStatus { PENDING, IN_PROGRESS, COMPLETED, SNOOZED, RESCHEDULED, SKIPPED }
