package com.cleanmax.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.cleanmax.core.settings.StorageAccessRepository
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
    private val storageAccessRepository: StorageAccessRepository
) : ViewModel() {
    private val _uiState = MutableStateFlow(ScanUiState())
    val uiState: StateFlow<ScanUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            storageAccessRepository.permissionState.collect { permission ->
                _uiState.update {
                    it.copy(
                        accessLabel = permission.statusLabel,
                        canScan = permission.canRunFullScan
                    )
                }
            }
        }
    }

    fun analyze() {
        if (!uiState.value.canScan) {
            _uiState.update { it.copy(message = "Enable full scan de phan tich bo nho") }
            return
        }
        val scope = storageAccessRepository.defaultScope()
        viewModelScope.launch {
            _uiState.update { it.copy(loading = true, message = null, selectedIds = emptySet()) }
            runCatching { analyzer.analyze(scope) }
                .onSuccess { items ->
                    _uiState.update {
                        it.copy(
                            loading = false,
                            items = items.take(300),
                            selectedIds = emptySet(),
                            message = "Da quet ${items.size} muc"
                        )
                    }
                }
                .onFailure { error ->
                    _uiState.update { it.copy(loading = false, message = error.message ?: "Scan that bai") }
                }
        }
    }

    fun toggle(id: String) {
        _uiState.update { state ->
            val selected = if (id in state.selectedIds) state.selectedIds - id else state.selectedIds + id
            state.copy(selectedIds = selected)
        }
    }

    fun selectAllVisible() {
        _uiState.update { state ->
            state.copy(selectedIds = state.items.map { it.id }.toSet())
        }
    }

    fun clearSelection() {
        _uiState.update { it.copy(selectedIds = emptySet()) }
    }

    fun deleteSelected() {
        val selected = uiState.value.items.filter { it.id in uiState.value.selectedIds }
        if (selected.isEmpty()) return
        viewModelScope.launch {
            _uiState.update { it.copy(loading = true, message = null) }
            runCatching { analyzer.delete(selected) }
                .onSuccess { deleted ->
                    _uiState.update { state ->
                        state.copy(
                            loading = false,
                            items = state.items.filterNot { it.id in state.selectedIds },
                            selectedIds = emptySet(),
                            message = "Da xoa $deleted muc"
                        )
                    }
                }
                .onFailure { error ->
                    _uiState.update { it.copy(loading = false, message = error.message ?: "Xoa that bai") }
                }
        }
    }
}
