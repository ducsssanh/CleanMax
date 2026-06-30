package com.cleanmax.core.model

data class DashboardSummary(
    val scannedBytes: Long = 0L,
    val cleanableBytes: Long = 0L,
    val junkCount: Int = 0,
    val duplicateCount: Int = 0,
    val squeezedBytes: Long = 0L,
    val recentLogs: List<OperationLog> = emptyList()
)
