package com.example.vacones.data.remote.dto

import com.google.gson.annotations.SerializedName

data class CowDto(
    val id: String,
    val name: String?,
    @SerializedName("ear_tag") val earTag: String,
    @SerializedName("corral_name") val corralName: String?,
    val breed: String?,
    @SerializedName("corral_id") val corralId: String?,
    val status: String?,
    val notes: String?,
    @SerializedName("birth_date") val birthDate: String?,
    @SerializedName("age_months") val ageMonths: Int?,
    @SerializedName("weight_kg") val weightKg: Double?,
    @SerializedName("weight_measured_on") val weightMeasuredOn: String?,
    @SerializedName("days_in_milk") val daysInMilk: Int?
)

data class CorralDto(val id: String, val name: String)

data class LactationDto(
    @SerializedName("calving_date") val calvingDate: String,
    @SerializedName("ended_on") val endedOn: String?
)

data class CreateCowRequest(
    val name: String?,
    @SerializedName("ear_tag") val earTag: String,
    val breed: String? = "Holstein Friesian",
    @SerializedName("corral_id") val corralId: String? = null,
    val notes: String? = null,
    @SerializedName("birth_date") val birthDate: String? = null,
    @SerializedName("weight_kg") val weightKg: Double? = null,
    @SerializedName("weight_measured_on") val weightMeasuredOn: String? = null
)

data class CreateAnalysisRequest(
    @SerializedName("capture_source") val captureSource: String,
    @SerializedName("client_request_id") val clientRequestId: String
)

data class AnalysisDto(
    val id: String,
    val status: String,
    @SerializedName("predicted_bcs") val predictedBcs: String?,
    @SerializedName("model_version") val modelVersion: String?
)

data class RejectedPhotoDto(
    val foto: String,
    val motivo: String
)

data class PredictionDto(
    @SerializedName("analysis_id") val analysisId: String,
    val bcs: Double?,
    @SerializedName("bcs_continuo") val continuousBcs: Double?,
    @SerializedName("n_fotos_usadas") val usedPhotos: Int,
    @SerializedName("fotos_rechazadas") val rejectedPhotos: List<RejectedPhotoDto>?,
    @SerializedName("alerta_flaca") val alertThin: Boolean?,
    val error: String?
)

data class PredictAnalysisResponse(
    val analysis: AnalysisDto,
    val prediction: PredictionDto
)

data class ConfirmAnalysisRequest(val notes: String?)

data class AssessmentDto(val id: String, val bcs: String?)
