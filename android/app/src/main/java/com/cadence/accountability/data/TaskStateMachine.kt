package com.cadence.accountability.data

/**
 * Strict task state machine — enforced at the Room/Repository layer.
 *
 * Valid states: PENDING, IN_PROGRESS, COMPLETED, SNOOZED, RESCHEDULED, SKIPPED.
 *
 * Transitions:
 *  PENDING     -> IN_PROGRESS (Start) | SKIPPED | RESCHEDULED
 *  IN_PROGRESS -> COMPLETED | SNOOZED (+10m) | SKIPPED
 *  COMPLETED   -> PENDING (one-tap revert / rollover)
 *  SKIPPED     -> PENDING (one-tap revert / rollover)
 */
enum class TaskStatus {
    PENDING, IN_PROGRESS, COMPLETED, SNOOZED, RESCHEDULED, SKIPPED
}

object TaskStateMachine {

    private val allowed: Map<TaskStatus, Set<TaskStatus>> = mapOf(
        TaskStatus.PENDING to setOf(
            TaskStatus.IN_PROGRESS, TaskStatus.SKIPPED, TaskStatus.RESCHEDULED
        ),
        TaskStatus.IN_PROGRESS to setOf(
            TaskStatus.COMPLETED, TaskStatus.SNOOZED, TaskStatus.SKIPPED
        ),
        TaskStatus.COMPLETED to setOf(TaskStatus.PENDING),
        TaskStatus.SKIPPED to setOf(TaskStatus.PENDING)
    )

    fun canTransition(from: TaskStatus, to: TaskStatus): Boolean =
        allowed[from]?.contains(to) == true

    /** Throws IllegalStateException on an illegal transition — callers must handle. */
    fun requireTransition(from: TaskStatus, to: TaskStatus) {
        if (!canTransition(from, to)) {
            throw IllegalStateException("Illegal task transition: $from -> $to")
        }
    }

    /** Snooze duration: +10 minutes, per spec. */
    const val SNOOZE_MILLIS: Long = 10L * 60L * 1000L
}
