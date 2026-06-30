package com.cleanmax.core.model

enum class OperationType {
    ANALYZE,
    CLEAN,
    CORPSE_SCAN,
    DUPLICATE_SCAN,
    SQUEEZE,
    SCHEDULED_SCAN
}

enum class OperationStatus {
    SUCCESS,
    PARTIAL,
    FAILED
}

data class OperationLog(
    val id: Long = 0L,
    val type: OperationType,
    val status: OperationStatus,
    val message: String,
    val affectedItems: Int,
    val affectedBytes: Long,
    val createdAt: Long
)
