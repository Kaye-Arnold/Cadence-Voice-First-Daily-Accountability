package dev.cadence.app.service

import dev.cadence.app.data.TaskEntity

/** A persisted notification attempt can trigger speech regardless of notification outcome. */
class ReminderDispatcher(
    private val deliver: suspend (String, Long, Long) -> ReminderResult?,
    private val announce: suspend (TaskEntity) -> Unit
) {
    suspend fun dispatch(id: String, scheduled: Long, now: Long): ReminderResult? {
        val result = deliver(id, scheduled, now) ?: return null
        announce(result.task)
        return result
    }
}
