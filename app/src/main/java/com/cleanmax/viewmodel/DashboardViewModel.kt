package com.cleanmax.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.cleanmax.core.data.DefaultSeedData
import com.cleanmax.core.data.OperationLogger
import com.cleanmax.core.db.CleanMaxDatabase
import com.cleanmax.core.model.OperationType
import com.cleanmax.core.settings.SettingsRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

@HiltViewModel
class DashboardViewModel @Inject constructor(
    private val database: CleanMaxDatabase,
    operationLogger: OperationLogger,
    settingsRepository: SettingsRepository
) : ViewModel() {
    val uiState = combine(
        settingsRepository.scanRootPath,
        settingsRepository.selectedTreeUri,
        operationLogger.observeRecent(8)
    ) { rootPath, treeUri, logs ->
        DashboardUiState(
            rootPath = rootPath,
            selectedTreeUri = treeUri,
            recentLogs = logs,
            totalBytes = logs.firstOrNull { it.type == OperationType.ANALYZE }?.affectedBytes ?: 0L,
            cleanableBytes = logs.firstOrNull { it.type == OperationType.CLEAN || it.type == OperationType.CORPSE_SCAN }?.affectedBytes ?: 0L,
            duplicateBytes = logs.firstOrNull { it.type == OperationType.DUPLICATE_SCAN }?.affectedBytes ?: 0L,
            squeezedBytes = logs.firstOrNull { it.type == OperationType.SQUEEZE }?.affectedBytes ?: 0L
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), DashboardUiState())

    init {
        viewModelScope.launch {
            DefaultSeedData.seedIfNeeded(database.cleanupRuleDao(), database.clutterRuleDao())
        }
    }
}
