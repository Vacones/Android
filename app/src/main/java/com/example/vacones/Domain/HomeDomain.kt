package com.example.vacones.Domain

data class RanchDomain(
    val id: String,
    val name: String,
    val timezone: String,
    val role: String
)

data class DashboardDomain(
    val activeCows: Int,
    val corrals: Int,
    val completedAnalyses: Int,
    val averageSavedBcs: Double?,
    val lowBcsAssessments: Int
)
