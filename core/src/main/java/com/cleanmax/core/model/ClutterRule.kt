package com.cleanmax.core.model

data class ClutterRule(
    val packageName: String,
    val label: String,
    val relativePath: String,
    val riskLevel: RiskLevel
)
