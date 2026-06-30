package com.cleanmax.viewmodel

import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.cleanmax.core.settings.SettingsRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

@HiltViewModel
class PermissionViewModel @Inject constructor(
    private val settingsRepository: SettingsRepository
) : ViewModel() {
    val uiState = combine(
        settingsRepository.scanRootPath,
        settingsRepository.selectedTreeUri
    ) { rootPath, treeUri ->
        DashboardUiState(rootPath = rootPath, selectedTreeUri = treeUri)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), DashboardUiState())

    fun saveRootPath(path: String) {
        viewModelScope.launch {
            settingsRepository.setScanRootPath(path)
        }
    }

    fun saveTreeUri(uri: Uri?) {
        viewModelScope.launch {
            settingsRepository.setSelectedTreeUri(uri)
        }
    }
}
