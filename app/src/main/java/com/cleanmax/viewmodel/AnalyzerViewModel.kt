package com.cleanmax.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.cleanmax.core.settings.SettingsRepository
import com.cleanmax.feature.analyzer.StorageAnalyzer
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

@HiltViewModel
class AnalyzerViewModel @Inject constructor(
    private val analyzer: StorageAnalyzer,
    settingsRepository: SettingsRepository
) : ViewModel() {
    private val _uiState = MutableStateFlow(ScanUiState())
    val uiState: StateFlow<ScanUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            settingsRepository.scanRootPath.collect { path ->
                _uiState.update { it.copy(rootPath = path) }
            }
        }
    }

    fun analyze() {
        val rootPath = uiState.value.rootPath
        viewModelScope.launch {
            _uiState.update { it.copy(loading = true, message = null) }
            runCatching { analyzer.analyze(rootPath) }
                .onSuccess { items ->
                    _uiState.update {
                        it.copy(
                            loading = false,
                            items = items.take(300),
                            message = "Da quet ${items.size} muc"
                        )
                    }
                }
                .onFailure { error ->
                    _uiState.update { it.copy(loading = false, message = error.message ?: "Scan that bai") }
                }
        }
    }
}
