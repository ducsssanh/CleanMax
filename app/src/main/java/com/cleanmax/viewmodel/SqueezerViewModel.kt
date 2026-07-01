package com.cleanmax.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.cleanmax.core.settings.StorageAccessRepository
import com.cleanmax.feature.squeezer.ImageSqueezer
import dagger.hilt.android.lifecycle.HiltViewModel
import java.io.File
import javax.inject.Inject
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

@HiltViewModel
class SqueezerViewModel @Inject constructor(
    private val imageSqueezer: ImageSqueezer,
    private val storageAccessRepository: StorageAccessRepository
) : ViewModel() {
    private val _uiState = MutableStateFlow(SqueezerUiState())
    val uiState: StateFlow<SqueezerUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            storageAccessRepository.permissionState.collect { permission ->
                _uiState.update {
                    it.copy(
                        accessLabel = permission.statusLabel,
                        canScan = permission.canRunMediaScan
                    )
                }
            }
        }
    }

    fun updateQuality(value: Int) {
        _uiState.update { it.copy(quality = value.coerceIn(35, 95)) }
    }

    fun findImages() {
        if (!uiState.value.canScan) {
            _uiState.update { it.copy(message = "Enable media or full scan de tim anh") }
            return
        }
        val scope = storageAccessRepository.defaultScope()
        viewModelScope.launch {
            _uiState.update { it.copy(loading = true, message = null, images = emptyList(), selectedPaths = emptySet()) }
            runCatching { imageSqueezer.findImages(scope) }
                .onSuccess { images ->
                    _uiState.update {
                        it.copy(
                            loading = false,
                            images = images,
                            selectedPaths = images.take(10).map(File::getAbsolutePath).toSet(),
                            message = "Da tim thay ${images.size} anh"
                        )
                    }
                }
                .onFailure { error ->
                    _uiState.update { it.copy(loading = false, message = error.message ?: "Tim anh that bai") }
                }
        }
    }

    fun toggle(path: String) {
        _uiState.update { state ->
            val selected = if (path in state.selectedPaths) state.selectedPaths - path else state.selectedPaths + path
            state.copy(selectedPaths = selected)
        }
    }

    fun squeezeSelected() {
        val state = uiState.value
        val selectedFiles = state.images.filter { it.absolutePath in state.selectedPaths }
        viewModelScope.launch {
            _uiState.update { it.copy(loading = true, message = null) }
            runCatching { imageSqueezer.squeeze(selectedFiles, state.quality) }
                .onSuccess { results ->
                    _uiState.update {
                        it.copy(
                            loading = false,
                            results = results,
                            message = "Da nen ${results.count { result -> result.replaced }} anh"
                        )
                    }
                }
                .onFailure { error ->
                    _uiState.update { it.copy(loading = false, message = error.message ?: "Nen anh that bai") }
                }
        }
    }
}
