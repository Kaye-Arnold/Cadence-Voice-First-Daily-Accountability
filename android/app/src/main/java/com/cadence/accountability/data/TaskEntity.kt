package com.cadence.accountability.data

import androidx.room.Entity
import androidx.room.PrimaryKey

/**
 * A single daily-accountability task. All state lives on-device (Room/SQLite).
 * No network, no hosted DB — $0 budget, offline-first invariant.
 */
@Entity(tableName = "tasks")
data class TaskEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val title: String,
    val notes: String = "",
    /** Epoch millis when the prompt alarm should fire. */
    val dueAtMillis: Long,
    val status: TaskStatus = TaskStatus.PENDING,
    val createdAtMillis: Long = System.currentTimeMillis(),
    val updatedAtMillis: Long = System.currentTimeMillis(),
    /** Voice report captured at completion (transcript or typed fallback). */
    val reportText: String? = null,
    val reflectionText: String? = null,
    /** Number of times this task has been snoozed. */
    val snoozeCount: Int = 0
)
