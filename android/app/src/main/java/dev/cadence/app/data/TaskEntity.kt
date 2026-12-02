package dev.cadence.app.data

import androidx.room.Entity
import androidx.room.Index
import androidx.room.ColumnInfo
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
    /** Legacy marker; in v3 it denotes notification submission, not user-visible delivery. */
    val deliveredScheduledTime: Long? = null,
    @ColumnInfo(defaultValue = "'PENDING'") val reminderState: String = "PENDING",
    val reminderClaimedAt: Long? = null
)

/** Immutable completion history; a reopened task does not overwrite prior reports. */
@Entity(tableName = "task_reports", indices = [Index(value = ["taskId", "createdAt"])])
data class TaskReport(@PrimaryKey(autoGenerate = true) val id: Long = 0, val taskId: String,
                      val reportText: String, val createdAt: Long)

@Entity(tableName = "daily_reflections")
data class DailyReflection(@PrimaryKey val localDate: String, val text: String)

enum class TaskStatus { PENDING, IN_PROGRESS, COMPLETED, SNOOZED, RESCHEDULED, SKIPPED }
