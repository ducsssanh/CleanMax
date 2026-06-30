package com.cleanmax.feature.scheduler

import android.Manifest
import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.Context
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.cleanmax.core.data.DefaultSeedData
import com.cleanmax.core.data.OperationLogger
import com.cleanmax.core.db.CleanMaxDatabase
import com.cleanmax.core.model.OperationStatus
import com.cleanmax.core.model.OperationType
import com.cleanmax.core.scanner.DefaultRoots
import com.cleanmax.core.scanner.StandardFileGateway
import com.cleanmax.feature.cleaner.SystemCleaner

class CleanMaxScanWorker(
    context: Context,
    params: WorkerParameters
) : CoroutineWorker(context, params) {
    override suspend fun doWork(): Result {
        return runCatching {
            val db = CleanMaxDatabase.getInstance(applicationContext)
            DefaultSeedData.seedIfNeeded(db.cleanupRuleDao(), db.clutterRuleDao())
            val logger = OperationLogger(db.operationLogDao())
            val cleaner = SystemCleaner(db.cleanupRuleDao(), StandardFileGateway(), logger)
            val matches = cleaner.scan(DefaultRoots.downloads().absolutePath)
            logger.log(
                type = OperationType.SCHEDULED_SCAN,
                status = OperationStatus.SUCCESS,
                message = "Scheduler scan-only tim thay ${matches.size} muc trong Downloads",
                affectedItems = matches.size,
                affectedBytes = matches.sumOf { it.sizeBytes }
            )
            notifyResult(matches.size)
            Result.success()
        }.getOrElse {
            Result.retry()
        }
    }

    private fun notifyResult(count: Int) {
        createChannel()
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
            ContextCompat.checkSelfPermission(applicationContext, Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED
        ) {
            return
        }
        val notification = NotificationCompat.Builder(applicationContext, CHANNEL_ID)
            .setSmallIcon(android.R.drawable.ic_menu_search)
            .setContentTitle("CleanMax scheduled scan")
            .setContentText("Tim thay $count muc co the xem lai trong app")
            .setPriority(NotificationCompat.PRIORITY_DEFAULT)
            .build()
        NotificationManagerCompat.from(applicationContext).notify(1001, notification)
    }

    private fun createChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val manager = applicationContext.getSystemService(NotificationManager::class.java)
            val channel = NotificationChannel(CHANNEL_ID, "CleanMax scans", NotificationManager.IMPORTANCE_DEFAULT)
            manager.createNotificationChannel(channel)
        }
    }

    companion object {
        private const val CHANNEL_ID = "cleanmax_scan"
    }
}
