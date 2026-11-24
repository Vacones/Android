package com.example.vacones.data.remote.dto

import com.google.gson.annotations.SerializedName

data class HistoryCowDto(
    val id: String,
    val name: String?,
    @SerializedName("ear_tag") val earTag: String,
    @SerializedName("corral_name") val corralName: String?
)

data class HistoryAnalysisDto(
    val id: String,
    val status: String,
    @SerializedName("predicted_bcs") val predictedBcs: Double?,
    @SerializedName("created_at") val createdAt: String,
    @SerializedName("completed_at") val completedAt: String?
)
