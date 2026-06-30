package com.cleanmax.viewmodel

import com.cleanmax.core.model.DuplicateGroup
import com.cleanmax.core.model.OperationLog
import com.cleanmax.core.model.ScanItem
import com.cleanmax.core.model.ScheduleConfig
import com.cleanmax.feature.squeezer.SqueezeResult
import java.io.File

data class DashboardUiState(
    val rootPath: String = "",
    val selectedTreeUri: String? = null,
    val recentLogs: List<OperationLog> = emptyList(),
    val totalBytes: Long = 0L,
    val cleanableBytes: Long = 0L,
    val duplicateBytes: Long = 0L,
    val squeezedBytes: Long = 0L
)

data class ScanUiState(
    val rootPath: String = "",
    val loading: Boolean = false,
    val message: String? = null,
    val items: List<ScanItem> = emptyList()
)

data class CleanerUiState(
    val rootPath: String = "",
    val loading: Boolean = false,
    val message: String? = null,
    val items: List<ScanItem> = emptyList(),
    val selectedIds: Set<String> = emptySet()
)

data class DuplicateUiState(
    val rootPath: String = "",
    val loading: Boolean = false,
    val message: String? = null,
    val groups: List<DuplicateGroup> = emptyList()
)

data class SqueezerUiState(
    val rootPath: String = "",
    val loading: Boolean = false,
    val quality: Int = 80,
    val message: String? = null,
    val images: List<File> = emptyList(),
    val selectedPaths: Set<String> = emptySet(),
    val results: List<SqueezeResult> = emptyList()
)

data class SchedulerUiState(
    val config: ScheduleConfig = ScheduleConfig(),
    val message: String? = null
)
