package com.cleanmax.core.model

data class ScanItem(
    val id: String,
    val name: String,
    val path: String,
    val sizeBytes: Long,
    val isDirectory: Boolean,
    val category: ScanCategory,
    val reason: String,
    val riskLevel: RiskLevel = RiskLevel.NORMAL,
    val lastModified: Long = 0L,
    val selected: Boolean = true
)
