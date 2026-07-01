package com.cleanmax.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.cleanmax.core.settings.StorageAccessRepository
import com.cleanmax.feature.cleaner.CorpseFinder
import com.cleanmax.feature.cleaner.SystemCleaner
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

@HiltViewModel
class CleanerViewModel @Inject constructor(
    private val cleaner: SystemCleaner,
    private val corpseFinder: CorpseFinder,
    private val storageAccessRepository: StorageAccessRepository
) : ViewModel() {
    private val _uiState = MutableStateFlow(CleanerUiState())
    val uiState: StateFlow<CleanerUiState> = _uiState.asStateFlow()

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

    fun scanSystemJunk() {
        if (!uiState.value.canScan) {
            _uiState.update { it.copy(message = "Enable full scan de tim file rac") }
            return
        }
        val scope = storageAccessRepository.defaultScope()
        viewModelScope.launch {
            _uiState.update { it.copy(loading = true, message = null, items = emptyList(), selectedIds = emptySet()) }
            runCatching { cleaner.scan(scope) }
                .onSuccess { items ->
                    _uiState.update {
                        it.copy(
                            loading = false,
                            items = items,
                            selectedIds = items.map { item -> item.id }.toSet(),
                            message = "Da tim thay ${items.size} muc rac"
                        )
                    }
                }
                .onFailure { error ->
                    _uiState.update { it.copy(loading = false, message = error.message ?: "Scan that bai") }
                }
        }
    }

    fun scanCorpses() {
        if (!uiState.value.canScan) {
            _uiState.update { it.copy(message = "Enable full scan de quet Android/data va Android/media") }
            return
        }
        val scope = storageAccessRepository.defaultScope()
        viewModelScope.launch {
            _uiState.update { it.copy(loading = true, message = null, items = emptyList(), selectedIds = emptySet()) }
            runCatching { corpseFinder.scan(scope) }
                .onSuccess { items ->
                    val defaultSelection = items.filter { it.riskLevel.name != "KEEPER" }.map { it.id }.toSet()
                    _uiState.update {
                        it.copy(
                            loading = false,
                            items = items,
                            selectedIds = defaultSelection,
                            message = "Da tim thay ${items.size} corpse folder"
                        )
                    }
                }
                .onFailure { error ->
                    _uiState.update { it.copy(loading = false, message = error.message ?: "Scan corpse that bai") }
                }
        }
    }

    fun toggle(id: String) {
        _uiState.update { state ->
            val selected = if (id in state.selectedIds) state.selectedIds - id else state.selectedIds + id
            state.copy(selectedIds = selected)
        }
    }

    fun deleteSelected() {
        val selected = uiState.value.items.filter { it.id in uiState.value.selectedIds }
        viewModelScope.launch {
            _uiState.update { it.copy(loading = true, message = null) }
            runCatching { cleaner.delete(selected) }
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
