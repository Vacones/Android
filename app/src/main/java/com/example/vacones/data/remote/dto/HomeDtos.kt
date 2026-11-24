package com.example.vacones.data.remote.dto

import com.google.gson.annotations.SerializedName

data class RanchDto(
    val id: String,
    val name: String,
    val timezone: String,
    val role: String
)

data class DashboardDto(
    @SerializedName("active_cows") val activeCows: Int,
    val corrals: Int,
    @SerializedName("completed_analyses") val completedAnalyses: Int,
    @SerializedName("average_saved_bcs") val averageSavedBcs: String?,
    @SerializedName("low_bcs_assessments") val lowBcsAssessments: Int
)
