package com.example.vacones.data.repository

import android.content.Context
import com.example.vacones.BuildConfig
import com.example.vacones.Domain.CowDomain
import com.example.vacones.Domain.CowFormData
import com.example.vacones.Domain.CorralDomain
import com.example.vacones.Domain.LactationDomain
import com.example.vacones.Domain.PredictionDomain
import com.example.vacones.Domain.RanchDomain
import com.example.vacones.data.remote.api.AnalysisApiService
import com.example.vacones.data.remote.dto.ConfirmAnalysisRequest
import com.example.vacones.data.remote.dto.CreateAnalysisRequest
import com.example.vacones.data.remote.dto.CreateCowRequest
import com.example.vacones.security.SecureSessionStore
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.MultipartBody
import okhttp3.RequestBody.Companion.asRequestBody
import okhttp3.OkHttpClient
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.io.File
import java.util.concurrent.TimeUnit

class AnalysisRepository(context: Context) {
    private val session = SecureSessionStore(context)
    private val api = Retrofit.Builder()
        .baseUrl(BuildConfig.API_BASE_URL.trimEnd('/') + "/")
        .client(OkHttpClient.Builder()
            .connectTimeout(30, TimeUnit.SECONDS)
            .writeTimeout(120, TimeUnit.SECONDS)
            .readTimeout(210, TimeUnit.SECONDS)
            .callTimeout(240, TimeUnit.SECONDS)
            .build())
        .addConverterFactory(GsonConverterFactory.create())
        .build().create(AnalysisApiService::class.java)

    private fun bearer() = session.load()?.let { "Bearer $it" }
        ?: throw IllegalStateException("Sesión no disponible")

    suspend fun ranches() = api.ranches(bearer()).map { RanchDomain(it.id, it.name, it.timezone, it.role) }

    suspend fun cows(ranchId: String) = api.cows(bearer(), ranchId).map {
        CowDomain(it.id, it.name, it.earTag, it.corralName, it.breed,
            it.corralId, it.status ?: "active", it.notes, it.birthDate, it.ageMonths,
            it.weightKg, it.weightMeasuredOn, it.daysInMilk)
    }

    suspend fun corrals(ranchId: String): List<CorralDomain> =
        api.corrals(bearer(), ranchId).map { CorralDomain(it.id, it.name) }

    suspend fun lactations(ranchId: String, cowId: String): List<LactationDomain> =
        api.lactations(bearer(), ranchId, cowId).map { LactationDomain(it.calvingDate, it.endedOn) }

    suspend fun createCow(ranchId: String, data: CowFormData): CowDomain =
        api.createCow(bearer(), ranchId,
            CreateCowRequest(data.name, data.earTag, corralId = data.corralId, notes = data.notes,
                birthDate = data.birthDate, weightKg = data.weightKg,
                weightMeasuredOn = data.weightMeasuredOn)).let {
            CowDomain(it.id, it.name, it.earTag, it.corralName, it.breed,
                it.corralId, it.status ?: "active", it.notes, it.birthDate, it.ageMonths,
                it.weightKg, it.weightMeasuredOn, it.daysInMilk)
        }

    suspend fun create(ranchId: String, cowId: String, source: String, requestId: String): String =
        api.create(bearer(), ranchId, cowId, CreateAnalysisRequest(source, requestId)).id

    suspend fun upload(ranchId: String, analysisId: String, files: List<File>) {
        require(files.size == 3)
        val jpeg = "image/jpeg".toMediaType()
        val parts = files.mapIndexed { index, file ->
            MultipartBody.Part.createFormData("photos", "${index + 1}.jpg", file.asRequestBody(jpeg))
        }
        api.upload(bearer(), ranchId, analysisId, parts)
    }

    suspend fun predict(ranchId: String, analysisId: String): PredictionDomain {
        val response = api.predict(bearer(), ranchId, analysisId)
        val result = response.prediction
        require(result.analysisId == analysisId) { "Respuesta de predicción inválida" }
        return PredictionDomain(
            analysisId, result.bcs, result.continuousBcs, result.usedPhotos,
            result.rejectedPhotos?.size ?: 0, result.alertThin, result.error,
            response.analysis.modelVersion
        )
    }

    suspend fun confirm(ranchId: String, analysisId: String, notes: String?) =
        api.confirm(bearer(), ranchId, analysisId, ConfirmAnalysisRequest(notes))
}
