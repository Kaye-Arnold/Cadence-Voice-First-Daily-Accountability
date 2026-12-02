package dev.cadence.app.data

import androidx.room.Entity
import androidx.room.PrimaryKey

/** One locally persisted creation draft; it is not a scheduled task. */
@Entity(tableName = "task_draft")
data class TaskDraft(
    @PrimaryKey val id: Int = 1,
    val title: String,
    val scheduledTime: Long
)

interface TaskDraftStore {
    suspend fun loadDraft(): TaskDraft?
    suspend fun saveDraft(draft: TaskDraft)
    /** Returns a warning only when the task has already been committed. */
    suspend fun createFromDraft(draft: TaskDraft): String?
}
