package com.example.vacones.Domain

data class CowDomain(
    val id: String,
    val name: String?,
    val earTag: String,
    val corralName: String?,
    val breed: String? = null,
    val corralId: String? = null,
    val status: String = "active",
    val notes: String? = null,
    val birthDate: String? = null,
    val ageMonths: Int? = null,
    val weightKg: Double? = null,
    val weightMeasuredOn: String? = null,
    val daysInMilk: Int? = null
) {
    val displayName: String get() = name?.takeIf { it.isNotBlank() } ?: "Vaca $earTag"
}

data class CorralDomain(val id: String, val name: String)

data class CowFormData(
    val name: String?,
    val earTag: String,
    val corralId: String?,
    val notes: String?,
    val birthDate: String? = null,
    val weightKg: Double? = null,
    val weightMeasuredOn: String? = null
)

data class LactationDomain(
    val calvingDate: String,
    val endedOn: String?
)

data class PredictionDomain(
    val analysisId: String,
    val bcs: Double?,
    val continuousBcs: Double?,
    val usedPhotos: Int,
    val rejectedPhotos: Int,
    val alertThin: Boolean?,
    val message: String?,
    val modelVersion: String?
)
