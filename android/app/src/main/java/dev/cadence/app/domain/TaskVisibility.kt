package dev.cadence.app.domain

import dev.cadence.app.data.TaskEntity
import dev.cadence.app.data.TaskStatus

/** A due instant belongs in overdue at equality; completed and skipped items are never active. */
object TaskVisibility {
    fun overdue(tasks: List<TaskEntity>, now: Long): List<TaskEntity> =
        tasks.filter { it.status.isActive() && it.scheduledTime <= now }
            .sortedWith(compareBy(TaskEntity::scheduledTime, TaskEntity::id))

    fun upcoming(tasks: List<TaskEntity>, now: Long): List<TaskEntity> =
        tasks.filter { it.status.isActive() && it.scheduledTime > now }
            .sortedWith(compareBy(TaskEntity::scheduledTime, TaskEntity::id))

    private fun TaskStatus.isActive() = this in setOf(
        TaskStatus.PENDING, TaskStatus.IN_PROGRESS, TaskStatus.SNOOZED, TaskStatus.RESCHEDULED
    )
}
