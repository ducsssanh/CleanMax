package com.cleanmax.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.cleanmax.core.settings.StorageAccessRepository
import com.cleanmax.feature.duplicate.DuplicateFinder
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

@HiltViewModel
class DuplicateViewModel @Inject constructor(
    private val duplicateFinder: DuplicateFinder,
    private val storageAccessRepository: StorageAccessRepository
) : ViewModel() {
    private val _uiState = MutableStateFlow(DuplicateUiState())
    val uiState: StateFlow<DuplicateUiState> = _uiState.asStateFlow()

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

    fun scan() {
        if (!uiState.value.canScan) {
            _uiState.update { it.copy(message = "Enable full scan de tim file trung lap") }
            return
        }
        val scope = storageAccessRepository.defaultScope()
        viewModelScope.launch {
            _uiState.update { it.copy(loading = true, message = null, groups = emptyList()) }
            runCatching { duplicateFinder.scan(scope) }
                .onSuccess { groups ->
                    _uiState.update {
                        it.copy(
                            loading = false,
                            groups = groups,
                            message = "Da tim thay ${groups.size} nhom trung"
                        )
                    }
                }
                .onFailure { error ->
                    _uiState.update { it.copy(loading = false, message = error.message ?: "Scan trung lap that bai") }
                }
        }
    }

    fun deleteCopies() {
        val groups = uiState.value.groups
        viewModelScope.launch {
            _uiState.update { it.copy(loading = true, message = null) }
            runCatching { duplicateFinder.deleteDuplicateCopies(groups) }
                .onSuccess { deleted ->
                    _uiState.update { it.copy(loading = false, groups = emptyList(), message = "Da xoa $deleted ban sao") }
                }
                .onFailure { error ->
                    _uiState.update { it.copy(loading = false, message = error.message ?: "Xoa trung lap that bai") }
                }
        }
    }
}
