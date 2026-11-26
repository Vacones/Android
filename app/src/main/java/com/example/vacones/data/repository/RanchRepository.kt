package com.example.vacones.data.repository

import android.content.Context
import com.example.vacones.Domain.CorralDomain
import com.example.vacones.Domain.MemberDomain
import com.example.vacones.Domain.RanchDomain
import com.example.vacones.data.local.AppPreferences
import com.example.vacones.data.remote.api.RanchApiService
import com.example.vacones.data.remote.api.VaconesApiClient
import com.example.vacones.data.remote.dto.CreateCorralRequest
import com.example.vacones.data.remote.dto.CreateRanchRequest
import com.example.vacones.security.SecureSessionStore

class RanchRepository(
    context: Context,
    private val api: RanchApiService = VaconesApiClient.create(RanchApiService::class.java)
) {
    private val session = SecureSessionStore(context)
    private val prefs = AppPreferences(context)

    private fun authorization(): String =
        session.load()?.let { "Bearer $it" } ?: throw IllegalStateException("Sesión no disponible")

    suspend fun ranches(): List<RanchDomain> =
        api.ranches(authorization()).map { RanchDomain(it.id, it.name, it.timezone, it.role) }

    /** Crea el rancho, deja al usuario como dueño y lo marca como rancho activo. */
    suspend fun createRanch(name: String): RanchDomain {
        val dto = api.createRanch(authorization(), CreateRanchRequest(name))
        prefs.selectedRanchId = dto.id
        return RanchDomain(dto.id, dto.name, dto.timezone ?: "America/Mexico_City", dto.role ?: "owner")
    }

    suspend fun members(ranchId: String): List<MemberDomain> =
        api.members(authorization(), ranchId).map {
            MemberDomain(it.id, it.fullName, it.email, it.role, it.status == "active")
        }

    suspend fun corrals(ranchId: String): List<CorralDomain> =
        api.corrals(authorization(), ranchId).map { CorralDomain(it.id, it.name) }

    suspend fun createCorral(ranchId: String, name: String): CorralDomain =
        api.createCorral(authorization(), ranchId, CreateCorralRequest(name.trim()))
            .let { CorralDomain(it.id, it.name) }

}
