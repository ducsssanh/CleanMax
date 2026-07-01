package com.cleanmax.viewmodel

import com.cleanmax.core.model.DuplicateGroup
import com.cleanmax.core.model.OperationLog
import com.cleanmax.core.model.ScanItem
import com.cleanmax.core.model.ScheduleConfig
import com.cleanmax.core.model.StoragePermissionState
import com.cleanmax.feature.squeezer.SqueezeResult
import java.io.File

data class DashboardUiState(
    val accessLabel: String = "Enable full scan",
    val permissionState: StoragePermissionState = StoragePermissionState(),
    val recentLogs: List<OperationLog> = emptyList(),
    val totalBytes: Long = 0L,
    val cleanableBytes: Long = 0L,
    val duplicateBytes: Long = 0L,
    val squeezedBytes: Long = 0L,
    val actionMessage: String? = null
)

data class ScanUiState(
    val accessLabel: String = "Enable full scan",
    val canScan: Boolean = false,
    val loading: Boolean = false,
    val message: String? = null,
    val items: List<ScanItem> = emptyList(),
    val selectedIds: Set<String> = emptySet()
)

data class CleanerUiState(
    val accessLabel: String = "Enable full scan",
    val canScan: Boolean = false,
    val loading: Boolean = false,
    val message: String? = null,
    val items: List<ScanItem> = emptyList(),
    val selectedIds: Set<String> = emptySet()
)

data class DuplicateUiState(
    val accessLabel: String = "Enable full scan",
    val canScan: Boolean = false,
    val loading: Boolean = false,
    val message: String? = null,
    val groups: List<DuplicateGroup> = emptyList()
)

data class SqueezerUiState(
    val accessLabel: String = "Enable full scan",
    val canScan: Boolean = false,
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

data class PermissionUiState(
    val permissionState: StoragePermissionState = StoragePermissionState(),
    val onboardingCompleted: Boolean = false
)
