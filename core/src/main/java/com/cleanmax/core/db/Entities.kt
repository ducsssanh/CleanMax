package com.cleanmax.core.db

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.cleanmax.core.model.ClutterRule
import com.cleanmax.core.model.CleanupRule
import com.cleanmax.core.model.OperationLog
import com.cleanmax.core.model.OperationStatus
import com.cleanmax.core.model.OperationType
import com.cleanmax.core.model.RiskLevel
import com.cleanmax.core.model.ScheduleConfig

@Entity(tableName = "operation_logs")
data class OperationLogEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val type: String,
    val status: String,
    val message: String,
    val affectedItems: Int,
    val affectedBytes: Long,
    val createdAt: Long
) {
    fun toDomain(): OperationLog = OperationLog(
        id = id,
        type = OperationType.valueOf(type),
        status = OperationStatus.valueOf(status),
        message = message,
        affectedItems = affectedItems,
        affectedBytes = affectedBytes,
        createdAt = createdAt
    )
}

fun OperationLog.toEntity(): OperationLogEntity = OperationLogEntity(
    id = id,
    type = type.name,
    status = status.name,
    message = message,
    affectedItems = affectedItems,
    affectedBytes = affectedBytes,
    createdAt = createdAt
)

@Entity(tableName = "cleanup_rules")
data class CleanupRuleEntity(
    @PrimaryKey val id: String,
    val name: String,
    val pattern: String,
    val reason: String,
    val riskLevel: String
) {
    fun toDomain(): CleanupRule = CleanupRule(
        id = id,
        name = name,
        pattern = pattern,
        reason = reason,
        riskLevel = RiskLevel.valueOf(riskLevel)
    )
}

fun CleanupRule.toEntity(): CleanupRuleEntity = CleanupRuleEntity(
    id = id,
    name = name,
    pattern = pattern,
    reason = reason,
    riskLevel = riskLevel.name
)

@Entity(tableName = "clutter_rules")
data class ClutterRuleEntity(
    @PrimaryKey val packageName: String,
    val label: String,
    val relativePath: String,
    val riskLevel: String
) {
    fun toDomain(): ClutterRule = ClutterRule(
        packageName = packageName,
        label = label,
        relativePath = relativePath,
        riskLevel = RiskLevel.valueOf(riskLevel)
    )
}

fun ClutterRule.toEntity(): ClutterRuleEntity = ClutterRuleEntity(
    packageName = packageName,
    label = label,
    relativePath = relativePath,
    riskLevel = riskLevel.name
)

@Entity(tableName = "schedule_config")
data class ScheduleConfigEntity(
    @PrimaryKey val id: Int = 1,
    val enabled: Boolean,
    val intervalHours: Long,
    val requiresCharging: Boolean,
    val requiresBatteryNotLow: Boolean
) {
    fun toDomain(): ScheduleConfig = ScheduleConfig(
        enabled = enabled,
        intervalHours = intervalHours,
        requiresCharging = requiresCharging,
        requiresBatteryNotLow = requiresBatteryNotLow
    )
}

fun ScheduleConfig.toEntity(): ScheduleConfigEntity = ScheduleConfigEntity(
    enabled = enabled,
    intervalHours = intervalHours,
    requiresCharging = requiresCharging,
    requiresBatteryNotLow = requiresBatteryNotLow
)
