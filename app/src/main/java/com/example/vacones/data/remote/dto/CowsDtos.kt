package com.example.vacones.data.remote.dto

import com.google.gson.annotations.SerializedName

data class CowAssessmentDto(
    val id: String,
    val bcs: Double,
    @SerializedName("assessed_at") val assessedAt: String,
    val notes: String?
)
