package com.cleanmax.viewmodel

import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.cleanmax.core.settings.SettingsRepository
import com.cleanmax.core.settings.StorageAccessRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

@HiltViewModel
class PermissionViewModel @Inject constructor(
    private val settingsRepository: SettingsRepository,
    private val storageAccessRepository: StorageAccessRepository
) : ViewModel() {
    val uiState = combine(
        storageAccessRepository.permissionState,
        settingsRepository.onboardingCompleted
    ) { permission, onboardingCompleted ->
        PermissionUiState(
            permissionState = permission,
            onboardingCompleted = onboardingCompleted
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), PermissionUiState())

    fun saveTreeUri(uri: Uri?) {
        viewModelScope.launch {
            settingsRepository.setSelectedTreeUri(uri)
            storageAccessRepository.refresh()
        }
    }

    fun refreshPermissions() {
        storageAccessRepository.refresh()
    }

    fun completeOnboarding() {
        viewModelScope.launch {
            settingsRepository.setOnboardingCompleted(true)
        }
    }
}
