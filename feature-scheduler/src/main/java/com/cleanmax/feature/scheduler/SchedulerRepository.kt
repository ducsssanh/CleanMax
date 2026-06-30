package com.cleanmax.feature.scheduler

import android.content.Context
import androidx.work.Constraints
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.NetworkType
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import com.cleanmax.core.db.ScheduleConfigDao
import com.cleanmax.core.db.toEntity
import com.cleanmax.core.model.ScheduleConfig
import java.util.concurrent.TimeUnit
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class SchedulerRepository(
    private val context: Context,
    private val scheduleConfigDao: ScheduleConfigDao
) {
    fun observeConfig(): Flow<ScheduleConfig> =
        scheduleConfigDao.observe().map { it?.toDomain() ?: ScheduleConfig() }

    suspend fun save(config: ScheduleConfig) {
        scheduleConfigDao.upsert(config.toEntity())
        if (config.enabled) {
            schedule(config)
        } else {
            cancel()
        }
    }

    fun schedule(config: ScheduleConfig) {
        val constraints = Constraints.Builder()
            .setRequiredNetworkType(NetworkType.NOT_REQUIRED)
            .setRequiresCharging(config.requiresCharging)
            .setRequiresBatteryNotLow(config.requiresBatteryNotLow)
            .build()
        val request = PeriodicWorkRequestBuilder<CleanMaxScanWorker>(
            config.intervalHours.coerceAtLeast(1),
            TimeUnit.HOURS
        ).setConstraints(constraints).build()
        WorkManager.getInstance(context).enqueueUniquePeriodicWork(
            WORK_NAME,
            ExistingPeriodicWorkPolicy.UPDATE,
            request
        )
    }

    fun cancel() {
        WorkManager.getInstance(context).cancelUniqueWork(WORK_NAME)
    }

    companion object {
        const val WORK_NAME = "cleanmax-scheduled-scan"
    }
}
