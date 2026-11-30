package dev.cadence.app.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface TaskDao {
    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insert(task: TaskEntity)

    @Query("SELECT * FROM tasks WHERE (scheduledTime >= :startMillis AND scheduledTime < :endMillis) OR (scheduledTime < :startMillis AND status IN ('PENDING','IN_PROGRESS','SNOOZED','RESCHEDULED')) ORDER BY scheduledTime ASC")
    fun observeForDay(startMillis: Long, endMillis: Long): Flow<List<TaskEntity>>
    @Query("SELECT * FROM tasks ORDER BY scheduledTime ASC")
    fun observeAll(): Flow<List<TaskEntity>>
    @Query("SELECT * FROM tasks WHERE id = :id LIMIT 1")
    suspend fun getById(id: String): TaskEntity?
    @Query("SELECT * FROM tasks WHERE status IN ('PENDING','SNOOZED','RESCHEDULED') AND deliveredScheduledTime IS NULL")
    suspend fun getAlarmEligibleTasks(): List<TaskEntity>

    @Query("UPDATE tasks SET status = :nextStatus, scheduledTime = :nextScheduledTime, deliveredScheduledTime = NULL WHERE id = :id AND status = :expectedStatus")
    suspend fun transitionIfCurrent(id: String, expectedStatus: TaskStatus, nextStatus: TaskStatus, nextScheduledTime: Long): Int

    /** Claim exactly once, only if the alarm still represents the current due task. */
    @Query("UPDATE tasks SET deliveredScheduledTime = scheduledTime WHERE id = :id AND scheduledTime = :scheduled AND scheduledTime <= :now AND deliveredScheduledTime IS NULL AND status IN ('PENDING','SNOOZED','RESCHEDULED')")
    suspend fun claimDue(id: String, scheduled: Long, now: Long): Int

    @Query("UPDATE tasks SET reportText = :report WHERE id = :id")
    suspend fun saveReport(id: String, report: String)
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun saveReflection(reflection: DailyReflection)
    @Query("SELECT * FROM daily_reflections WHERE localDate = :day LIMIT 1")
    fun observeReflection(day: String): Flow<DailyReflection?>
    @Query("DELETE FROM tasks WHERE id = :id")
    suspend fun deleteById(id: String)
}
