package com.cadence.accountability

import com.cadence.accountability.data.TaskStateMachine
import com.cadence.accountability.data.TaskStatus
import org.junit.Assert.*
import org.junit.Test

class TaskStateMachineTest {
    @Test fun onlySpecifiedTransitionsAreAllowed() {
        val allowed = setOf(
            TaskStatus.PENDING to TaskStatus.IN_PROGRESS, TaskStatus.PENDING to TaskStatus.SKIPPED,
            TaskStatus.PENDING to TaskStatus.RESCHEDULED, TaskStatus.IN_PROGRESS to TaskStatus.COMPLETED,
            TaskStatus.IN_PROGRESS to TaskStatus.SNOOZED, TaskStatus.IN_PROGRESS to TaskStatus.SKIPPED,
            TaskStatus.COMPLETED to TaskStatus.PENDING, TaskStatus.SKIPPED to TaskStatus.PENDING
        )
        for (from in TaskStatus.entries) for (to in TaskStatus.entries)
            assertEquals("$from -> $to", (from to to) in allowed, TaskStateMachine.canTransition(from, to))
    }
    @Test fun snoozeIsTenMinutes() { assertEquals(600_000L, TaskStateMachine.SNOOZE_MILLIS) }
    @Test(expected = IllegalStateException::class) fun rejectsIllegalTransition() {
        TaskStateMachine.requireTransition(TaskStatus.PENDING, TaskStatus.COMPLETED)
    }
}
