package com.cadence.accountability.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.TypeConverter
import androidx.room.TypeConverters
import androidx.sqlite.db.SupportSQLiteDatabase

class Converters {
    @TypeConverter fun fromStatus(s: TaskStatus): String = s.name
    @TypeConverter fun toStatus(s: String): TaskStatus = TaskStatus.valueOf(s)
}

@Database(entities = [TaskEntity::class], version = 1, exportSchema = false)
@TypeConverters(Converters::class)
abstract class CadenceDatabase : RoomDatabase() {
    abstract fun taskDao(): TaskDao

    companion object {
        @Volatile private var INSTANCE: CadenceDatabase? = null

        fun getInstance(context: Context): CadenceDatabase =
            INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    CadenceDatabase::class.java,
                    "cadence.db"
                ).addCallback(object : RoomDatabase.Callback() {
                    override fun onCreate(db: SupportSQLiteDatabase) {
                        db.execSQL("""CREATE TRIGGER task_status_insert BEFORE INSERT ON tasks
                            WHEN NEW.status != 'PENDING'
                            BEGIN SELECT RAISE(ABORT, 'Invalid initial task status'); END""")
                        db.execSQL("""CREATE TRIGGER task_status_update BEFORE UPDATE OF status ON tasks
                            WHEN NEW.status != OLD.status AND NOT (
                                (OLD.status = 'PENDING' AND NEW.status IN ('IN_PROGRESS','SKIPPED','RESCHEDULED')) OR
                                (OLD.status = 'IN_PROGRESS' AND NEW.status IN ('COMPLETED','SNOOZED','SKIPPED')) OR
                                (OLD.status IN ('COMPLETED','SKIPPED') AND NEW.status = 'PENDING'))
                            BEGIN SELECT RAISE(ABORT, 'Invalid task transition'); END""")
                    }
                }).build().also { INSTANCE = it }
            }
    }
}
