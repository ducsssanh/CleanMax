package com.cleanmax.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.cleanmax.core.settings.SettingsRepository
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
    settingsRepository: SettingsRepository
) : ViewModel() {
    private val _uiState = MutableStateFlow(CleanerUiState())
    val uiState: StateFlow<CleanerUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            settingsRepository.scanRootPath.collect { path ->
                _uiState.update { it.copy(rootPath = path) }
            }
        }
    }

    fun scanSystemJunk() {
        val rootPath = uiState.value.rootPath
        viewModelScope.launch {
            _uiState.update { it.copy(loading = true, message = null, items = emptyList(), selectedIds = emptySet()) }
            runCatching { cleaner.scan(rootPath) }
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
        val rootPath = uiState.value.rootPath
        viewModelScope.launch {
            _uiState.update { it.copy(loading = true, message = null, items = emptyList(), selectedIds = emptySet()) }
            runCatching { corpseFinder.scan(rootPath) }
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
