package com.cadence.accountability.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface TaskDao {

    @Query("SELECT * FROM tasks ORDER BY dueAtMillis ASC")
    fun observeAll(): Flow<List<TaskEntity>>

    @Query("SELECT * FROM tasks WHERE status IN ('PENDING','IN_PROGRESS','SNOOZED','RESCHEDULED') ORDER BY dueAtMillis ASC")
    fun observeActive(): Flow<List<TaskEntity>>

    @Query("SELECT * FROM tasks WHERE id = :id")
    suspend fun getById(id: Long): TaskEntity?

    /** All tasks that still need an alarm (used by BootReceiver recovery). */
    @Query("SELECT * FROM tasks WHERE status IN ('PENDING','SNOOZED','RESCHEDULED') ORDER BY dueAtMillis ASC")
    suspend fun getUpcoming(): List<TaskEntity>

    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insert(task: TaskEntity): Long

    @Update
    suspend fun update(task: TaskEntity)

    @Query("DELETE FROM tasks WHERE id = :id")
    suspend fun deleteById(id: Long)

    @Query("SELECT COUNT(*) FROM tasks WHERE status = 'COMPLETED'")
    fun observeCompletedCount(): Flow<Int>
}
