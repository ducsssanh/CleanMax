package com.cleanmax.core.db

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
    entities = [
        OperationLogEntity::class,
        CleanupRuleEntity::class,
        ScheduleConfigEntity::class
    ],
    version = 2,
    exportSchema = false
)
abstract class CleanMaxDatabase : RoomDatabase() {
    abstract fun operationLogDao(): OperationLogDao
    abstract fun cleanupRuleDao(): CleanupRuleDao
    abstract fun scheduleConfigDao(): ScheduleConfigDao

    companion object {
        @Volatile
        private var instance: CleanMaxDatabase? = null

        fun getInstance(context: Context): CleanMaxDatabase = instance ?: synchronized(this) {
            instance ?: Room.databaseBuilder(
                context.applicationContext,
                CleanMaxDatabase::class.java,
                "cleanmax.db"
            ).fallbackToDestructiveMigration(true).build().also { instance = it }
        }
    }
}
