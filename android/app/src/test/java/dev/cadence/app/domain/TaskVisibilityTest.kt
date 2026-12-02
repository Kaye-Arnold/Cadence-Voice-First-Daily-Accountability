package dev.cadence.app.domain

import dev.cadence.app.data.TaskEntity
import dev.cadence.app.data.TaskStatus
import org.junit.Assert.assertEquals
import org.junit.Test

class TaskVisibilityTest {
    @Test fun groupsAllActiveStatusesAtTheDueInstantInChronologicalOrder() {
        fun task(id: String, time: Long, status: TaskStatus) = TaskEntity(id = id, title = id, scheduledTime = time, status = status)
        val tasks = listOf(
            task("future", 200, TaskStatus.RESCHEDULED), task("due", 100, TaskStatus.PENDING),
            task("in-progress", 50, TaskStatus.IN_PROGRESS), task("snoozed", 150, TaskStatus.SNOOZED),
            task("completed", 10, TaskStatus.COMPLETED), task("skipped", 200, TaskStatus.SKIPPED)
        )
        assertEquals(listOf("in-progress", "due"), TaskVisibility.overdue(tasks, 100).map { it.id })
        assertEquals(listOf("snoozed", "future"), TaskVisibility.upcoming(tasks, 100).map { it.id })
        assertEquals(listOf("in-progress", "due", "snoozed"), TaskVisibility.overdue(tasks, 150).map { it.id })
    }
}
