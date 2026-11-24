package com.example.vacones.Domain

data class CowAssessmentDomain(
    val id: String,
    val bcs: Double,
    val assessedAt: String,
    val notes: String?
)
