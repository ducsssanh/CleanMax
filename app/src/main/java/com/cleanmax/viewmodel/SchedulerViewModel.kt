package com.cleanmax.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.cleanmax.core.model.ScheduleConfig
import com.cleanmax.feature.scheduler.SchedulerRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

@HiltViewModel
class SchedulerViewModel @Inject constructor(
    private val schedulerRepository: SchedulerRepository
) : ViewModel() {
    private val _uiState = MutableStateFlow(SchedulerUiState())
    val uiState: StateFlow<SchedulerUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            schedulerRepository.observeConfig().collect { config ->
                _uiState.update { it.copy(config = config) }
            }
        }
    }

    fun setEnabled(enabled: Boolean) {
        save(uiState.value.config.copy(enabled = enabled))
    }

    fun setInterval(hours: Long) {
        save(uiState.value.config.copy(intervalHours = hours.coerceIn(1, 168)))
    }

    fun setRequiresCharging(value: Boolean) {
        save(uiState.value.config.copy(requiresCharging = value))
    }

    fun setRequiresBatteryNotLow(value: Boolean) {
        save(uiState.value.config.copy(requiresBatteryNotLow = value))
    }

    private fun save(config: ScheduleConfig) {
        viewModelScope.launch {
            schedulerRepository.save(config)
            _uiState.update { it.copy(config = config, message = if (config.enabled) "Da bat lich scan" else "Da tat lich scan") }
        }
    }
}
