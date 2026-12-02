package dev.cadence.app.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase

@Database(entities = [TaskEntity::class, DailyReflection::class, TaskReport::class, TaskDraft::class], version = 4, exportSchema = false)
@TypeConverters(TaskConverters::class)
abstract class AppDatabase : RoomDatabase() {
    abstract fun taskDao(): TaskDao
    companion object {
        val MIGRATION_1_2 = object : Migration(1, 2) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE tasks ADD COLUMN reportText TEXT")
                db.execSQL("ALTER TABLE tasks ADD COLUMN deliveredScheduledTime INTEGER")
                db.execSQL("CREATE TABLE IF NOT EXISTS daily_reflections (localDate TEXT NOT NULL PRIMARY KEY, text TEXT NOT NULL)")
                // v1 did not track delivery. Conservatively avoid replaying past reminders after upgrade.
                db.execSQL("UPDATE tasks SET deliveredScheduledTime = scheduledTime WHERE scheduledTime <= strftime('%s','now') * 1000")
            }
        }
        val MIGRATION_2_3 = object : Migration(2, 3) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE tasks ADD COLUMN reminderState TEXT NOT NULL DEFAULT 'PENDING'")
                db.execSQL("ALTER TABLE tasks ADD COLUMN reminderClaimedAt INTEGER")
                db.execSQL("CREATE TABLE IF NOT EXISTS task_reports (id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, taskId TEXT NOT NULL, reportText TEXT NOT NULL, createdAt INTEGER NOT NULL)")
                // Preserve existing v2 reports even if a task was reopened before migration.
                db.execSQL("INSERT INTO task_reports (taskId, reportText, createdAt) SELECT id, reportText, createdAt FROM tasks WHERE reportText IS NOT NULL")
                // v2 recorded claims as delivery, so the actual outcome is unknowable.
                db.execSQL("UPDATE tasks SET reminderState = 'LEGACY_UNKNOWN' WHERE deliveredScheduledTime IS NOT NULL")
            }
        }
        val MIGRATION_3_4 = object : Migration(3, 4) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("CREATE TABLE IF NOT EXISTS task_draft (id INTEGER NOT NULL PRIMARY KEY, title TEXT NOT NULL, scheduledTime INTEGER NOT NULL)")
                db.execSQL("CREATE INDEX IF NOT EXISTS index_task_reports_taskId_createdAt ON task_reports (taskId, createdAt)")
            }
        }
        private fun installTriggers(db: SupportSQLiteDatabase) {
            db.execSQL("""CREATE TRIGGER IF NOT EXISTS tasks_initial_status BEFORE INSERT ON tasks
                WHEN NEW.status != 'PENDING' OR EXISTS (SELECT 1 FROM tasks WHERE id = NEW.id) BEGIN SELECT RAISE(ABORT, 'Invalid initial task status'); END""")
            db.execSQL("""CREATE TRIGGER IF NOT EXISTS tasks_complete_report BEFORE UPDATE OF status ON tasks
                WHEN NEW.status = 'COMPLETED' AND OLD.status != 'COMPLETED' AND NEW.reportText IS NULL
                BEGIN SELECT RAISE(ABORT, 'Completion requires a report'); END""")
            db.execSQL("""CREATE TRIGGER IF NOT EXISTS tasks_valid_transition BEFORE UPDATE OF status ON tasks
                WHEN NEW.status != OLD.status AND NOT (
                    (OLD.status = 'PENDING' AND NEW.status IN ('IN_PROGRESS','SKIPPED','RESCHEDULED')) OR
                    (OLD.status = 'IN_PROGRESS' AND NEW.status IN ('COMPLETED','SNOOZED','SKIPPED')) OR
                    (OLD.status IN ('COMPLETED','SKIPPED') AND NEW.status = 'PENDING') OR
                    (OLD.status IN ('SNOOZED','RESCHEDULED') AND NEW.status IN ('IN_PROGRESS','SKIPPED'))
                ) BEGIN SELECT RAISE(ABORT, 'Invalid task transition'); END""")
        }
        @Volatile private var INSTANCE: AppDatabase? = null
        fun getInstance(context: Context): AppDatabase = INSTANCE ?: synchronized(this) {
            INSTANCE ?: build(context, "cadence.db").also { INSTANCE = it }
        }
        fun build(context: Context, name: String): AppDatabase =
            Room.databaseBuilder(context.applicationContext, AppDatabase::class.java, name)
                .addMigrations(MIGRATION_1_2, MIGRATION_2_3, MIGRATION_3_4)
                .addCallback(object : RoomDatabase.Callback() {
                    override fun onOpen(db: SupportSQLiteDatabase) { installTriggers(db) }
                }).build()
    }
}
