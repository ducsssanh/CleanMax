package com.cleanmax.core.model

data class ScheduleConfig(
    val enabled: Boolean = false,
    val intervalHours: Long = 24L,
    val requiresCharging: Boolean = true,
    val requiresBatteryNotLow: Boolean = true
)
