package com.cleanmax.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.cleanmax.core.data.DefaultSeedData
import com.cleanmax.core.data.OperationLogger
import com.cleanmax.core.db.CleanMaxDatabase
import com.cleanmax.core.devtools.DemoDataSeeder
import com.cleanmax.core.model.OperationType
import com.cleanmax.core.settings.StorageAccessRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

@HiltViewModel
class DashboardViewModel @Inject constructor(
    private val database: CleanMaxDatabase,
    private val demoDataSeeder: DemoDataSeeder,
    operationLogger: OperationLogger,
    storageAccessRepository: StorageAccessRepository
) : ViewModel() {
    private val actionMessage = MutableStateFlow<String?>(null)

    val uiState = combine(
        storageAccessRepository.permissionState,
        operationLogger.observeRecent(8),
        actionMessage
    ) { permission, logs, message ->
        DashboardUiState(
            accessLabel = permission.statusLabel,
            permissionState = permission,
            recentLogs = logs,
            totalBytes = logs.firstOrNull { it.type == OperationType.ANALYZE }?.affectedBytes ?: 0L,
            cleanableBytes = logs.firstOrNull { it.type == OperationType.CLEAN || it.type == OperationType.CORPSE_SCAN }?.affectedBytes ?: 0L,
            duplicateBytes = logs.firstOrNull { it.type == OperationType.DUPLICATE_SCAN }?.affectedBytes ?: 0L,
            squeezedBytes = logs.firstOrNull { it.type == OperationType.SQUEEZE }?.affectedBytes ?: 0L,
            actionMessage = message
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), DashboardUiState())

    init {
        viewModelScope.launch {
            DefaultSeedData.seedIfNeeded(database.cleanupRuleDao(), database.clutterRuleDao())
        }
    }

    fun seedDemoData() {
        viewModelScope.launch {
            actionMessage.value = runCatching { demoDataSeeder.seed().message }
                .getOrElse { error -> error.message ?: "Could not create demo data. Check storage access." }
        }
    }

    fun clearDemoData() {
        viewModelScope.launch {
            actionMessage.value = runCatching { demoDataSeeder.clear().message }
                .getOrElse { error -> error.message ?: "Could not clear demo data. Check storage access." }
        }
    }
}
