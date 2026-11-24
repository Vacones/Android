package com.example.vacones.data.repository

import android.content.Context
import com.example.vacones.BuildConfig
import com.example.vacones.Domain.CorralDomain
import com.example.vacones.Domain.CowAssessmentDomain
import com.example.vacones.Domain.CowDomain
import com.example.vacones.Domain.CowFormData
import com.example.vacones.Domain.LactationDomain
import com.example.vacones.Domain.RanchDomain
import com.example.vacones.data.remote.api.CowsApiService
import com.example.vacones.data.remote.dto.CowDto
import com.example.vacones.data.remote.dto.CreateCowRequest
import com.google.gson.JsonNull
import com.google.gson.JsonObject
import com.example.vacones.security.SecureSessionStore
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

class CowsRepository(context: Context) {
    private val session = SecureSessionStore(context)
    private val api = Retrofit.Builder()
        .baseUrl(BuildConfig.API_BASE_URL.trimEnd('/') + "/")
        .addConverterFactory(GsonConverterFactory.create())
        .build().create(CowsApiService::class.java)

    private fun token() = session.load()?.let { "Bearer $it" }
        ?: throw IllegalStateException("Sesión no disponible")

    suspend fun ranches() = api.ranches(token()).map { RanchDomain(it.id, it.name, it.timezone, it.role) }

    suspend fun cows(ranchId: String, status: String) = api.cows(token(), ranchId, status).map { it.toDomain() }

    suspend fun corrals(ranchId: String) = api.corrals(token(), ranchId).map { CorralDomain(it.id, it.name) }

    suspend fun assessments(ranchId: String, cowId: String) =
        api.assessments(token(), ranchId, cowId).map {
            CowAssessmentDomain(it.id, it.bcs, it.assessedAt, it.notes)
        }

    suspend fun lactations(ranchId: String, cowId: String) =
        api.lactations(token(), ranchId, cowId).map { LactationDomain(it.calvingDate, it.endedOn) }

    suspend fun createCow(ranchId: String, data: CowFormData) = api.createCow(token(), ranchId,
        CreateCowRequest(data.name, data.earTag, corralId = data.corralId, notes = data.notes,
            birthDate = data.birthDate, weightKg = data.weightKg,
            weightMeasuredOn = data.weightMeasuredOn)).toDomain()

    suspend fun updateCow(ranchId: String, original: CowDomain, data: CowFormData): CowDomain {
        val changes = JsonObject()
        fun textField(key: String, old: String?, new: String?) {
            if (old != new) {
                if (new == null) changes.add(key, JsonNull.INSTANCE)
                else changes.addProperty(key, new)
            }
        }
        textField("name", original.name, data.name)
        textField("ear_tag", original.earTag, data.earTag)
        textField("corral_id", original.corralId, data.corralId)
        textField("notes", original.notes, data.notes)
        textField("birth_date", original.birthDate, data.birthDate)
        if (original.weightKg != data.weightKg) {
            if (data.weightKg == null) changes.add("weight_kg", JsonNull.INSTANCE)
            else changes.addProperty("weight_kg", data.weightKg)
        }
        if (original.weightMeasuredOn != data.weightMeasuredOn ||
            original.weightKg != data.weightKg) {
            if (data.weightMeasuredOn == null) changes.add("weight_measured_on", JsonNull.INSTANCE)
            else changes.addProperty("weight_measured_on", data.weightMeasuredOn)
        }
        return if (changes.size() == 0) original
        else api.updateCow(token(), ranchId, original.id, changes).toDomain()
    }

    private fun CowDto.toDomain() = CowDomain(id, name, earTag, corralName, breed,
        corralId, status ?: "active", notes, birthDate, ageMonths, weightKg,
        weightMeasuredOn, daysInMilk)
}
