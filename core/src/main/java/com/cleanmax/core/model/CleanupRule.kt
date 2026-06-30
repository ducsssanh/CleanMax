package com.cleanmax.core.model

data class CleanupRule(
    val id: String,
    val name: String,
    val pattern: String,
    val reason: String,
    val riskLevel: RiskLevel
)
