package com.example.vacones.data.repository

import android.content.Context
import com.example.vacones.Domain.DashboardDomain
import com.example.vacones.Domain.RanchDomain
import com.example.vacones.data.remote.api.HomeApiService
import com.example.vacones.data.remote.api.VaconesApiClient
import com.example.vacones.security.SecureSessionStore

class HomeRepository(
    context: Context,
    private val api: HomeApiService = VaconesApiClient.create(HomeApiService::class.java)
) {
    private val session = SecureSessionStore(context)

    private fun authorization(): String =
        session.load()?.let { "Bearer $it" } ?: throw IllegalStateException("Sesión no disponible")

    suspend fun ranches(): List<RanchDomain> =
        api.ranches(authorization()).map { RanchDomain(it.id, it.name, it.timezone, it.role) }

    suspend fun dashboard(ranchId: String): DashboardDomain {
        val dto = api.dashboard(authorization(), ranchId)
        return DashboardDomain(
            activeCows = dto.activeCows,
            corrals = dto.corrals,
            completedAnalyses = dto.completedAnalyses,
            averageSavedBcs = dto.averageSavedBcs?.toDoubleOrNull(),
            lowBcsAssessments = dto.lowBcsAssessments
        )
    }
}
