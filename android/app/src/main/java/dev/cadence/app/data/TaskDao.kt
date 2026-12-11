package dev.cadence.app.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import kotlinx.coroutines.flow.Flow

@Dao
interface TaskDao {
    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insert(task: TaskEntity)

    @Query("SELECT * FROM tasks WHERE (scheduledTime >= :startMillis AND scheduledTime < :endMillis) OR (scheduledTime < :startMillis AND status IN ('PENDING','IN_PROGRESS','SNOOZED','RESCHEDULED')) ORDER BY scheduledTime ASC")
    fun observeForDay(startMillis: Long, endMillis: Long): Flow<List<TaskEntity>>
    @Query("SELECT * FROM tasks WHERE status IN ('PENDING','IN_PROGRESS','SNOOZED','RESCHEDULED') ORDER BY scheduledTime ASC, id ASC")
    fun observeActive(): Flow<List<TaskEntity>>
    @Query("""SELECT * FROM tasks WHERE status IN ('COMPLETED','SKIPPED') OR EXISTS
        (SELECT 1 FROM task_reports WHERE task_reports.taskId = tasks.id)
        ORDER BY COALESCE((SELECT MAX(createdAt) FROM task_reports WHERE task_reports.taskId = tasks.id), tasks.createdAt) DESC, id ASC""")
    fun observeHistory(): Flow<List<TaskEntity>>
    @Query("SELECT * FROM task_reports WHERE taskId = :id ORDER BY id DESC")
    fun observeReports(id: String): Flow<List<TaskReport>>

    @Query("SELECT * FROM tasks ORDER BY scheduledTime ASC")
    fun observeAll(): Flow<List<TaskEntity>>
    @Query("SELECT * FROM task_draft WHERE id = 1")
    suspend fun getDraft(): TaskDraft?
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun saveDraft(draft: TaskDraft)
    @Query("DELETE FROM task_draft WHERE id = 1 AND title = :title AND scheduledTime = :scheduledTime")
    suspend fun deleteMatchingDraft(title: String, scheduledTime: Long): Int
    @Transaction
    suspend fun createFromDraft(draft: TaskDraft, task: TaskEntity) {
        check(getDraft() == draft) { "Draft changed. Please try again." }
        insert(task)
        check(deleteMatchingDraft(draft.title, draft.scheduledTime) == 1) { "Draft changed. Please try again." }
    }

    @Query("SELECT * FROM tasks WHERE id = :id LIMIT 1")
    suspend fun getById(id: String): TaskEntity?
    @Query("SELECT * FROM tasks WHERE status IN ('PENDING','SNOOZED','RESCHEDULED') AND reminderState = 'PENDING'")
    suspend fun getAlarmEligibleTasks(): List<TaskEntity>

    @Query("UPDATE tasks SET status = :nextStatus, scheduledTime = :nextScheduledTime, deliveredScheduledTime = NULL, reminderState = 'PENDING', reminderClaimedAt = NULL WHERE id = :id AND status = :expectedStatus AND :nextStatus != 'COMPLETED'")
    suspend fun transitionIfCurrent(id: String, expectedStatus: TaskStatus, nextStatus: TaskStatus, nextScheduledTime: Long): Int

    /** A claim is not a notification delivery. Timestamps guard stale recovery workers. */
    @Query("UPDATE tasks SET reminderState = 'CLAIMED', reminderClaimedAt = :now WHERE id = :id AND scheduledTime = :scheduled AND scheduledTime <= :now AND reminderState = 'PENDING' AND status IN ('PENDING','SNOOZED','RESCHEDULED')")
    suspend fun claimDue(id: String, scheduled: Long, now: Long): Int

    @Query("UPDATE tasks SET reminderState = :outcome, deliveredScheduledTime = CASE WHEN :outcome = 'SUBMITTED' THEN scheduledTime ELSE NULL END, reminderClaimedAt = NULL WHERE id = :id AND scheduledTime = :scheduled AND reminderState = 'CLAIMED' AND reminderClaimedAt = :claim AND status IN ('PENDING','SNOOZED','RESCHEDULED')")
    suspend fun finishClaim(id: String, scheduled: Long, claim: Long, outcome: String): Int

    @Query("UPDATE tasks SET reminderState = 'RECOVERY', reminderClaimedAt = NULL WHERE reminderState = 'CLAIMED' AND (reminderClaimedAt <= :cutoff OR reminderClaimedAt IS NULL OR reminderClaimedAt > :now)")
    suspend fun recoverInterrupted(cutoff: Long, now: Long): Int

    @Query("UPDATE tasks SET reminderState = 'MISSED' WHERE id = :id AND scheduledTime = :scheduled AND reminderState = 'PENDING' AND status IN ('PENDING','SNOOZED','RESCHEDULED')")
    suspend fun markMissed(id: String, scheduled: Long): Int

    @Query("UPDATE tasks SET reminderState = 'PENDING', deliveredScheduledTime = NULL, reminderClaimedAt = NULL WHERE id = :id AND reminderState IN ('UNAVAILABLE','RECOVERY','MISSED','LEGACY_UNKNOWN') AND status IN ('PENDING','SNOOZED','RESCHEDULED')")
    suspend fun retryReminder(id: String): Int

    @Query("UPDATE tasks SET status = 'COMPLETED', reportText = :report, reminderState = 'PENDING', reminderClaimedAt = NULL, deliveredScheduledTime = NULL WHERE id = :id AND status = 'IN_PROGRESS'")
    suspend fun updateCompletion(id: String, report: String): Int

    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insertReport(report: TaskReport)
    @Query("SELECT * FROM task_reports WHERE taskId = :id ORDER BY id")
    suspend fun getReports(id: String): List<TaskReport>
    @Transaction
    suspend fun completeWithReport(id: String, report: String): Int {
        val changed = updateCompletion(id, report)
        if (changed == 1) insertReport(TaskReport(taskId = id, reportText = report, createdAt = System.currentTimeMillis()))
        return changed
    }

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun saveReflection(reflection: DailyReflection)
    @Query("SELECT * FROM daily_reflections WHERE localDate = :day LIMIT 1")
    fun observeReflection(day: String): Flow<DailyReflection?>
    @Query("DELETE FROM tasks WHERE id = :id")
    suspend fun deleteById(id: String)

    @Query("DELETE FROM task_reports WHERE taskId = :id")
    suspend fun deleteReports(id: String)

    /** Removes a task and its report history atomically; a failure leaves both intact. */
    @Transaction
    suspend fun deleteWithReports(id: String) {
        deleteById(id)
        deleteReports(id)
    }
}
