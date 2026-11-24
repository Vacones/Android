package com.example.vacones.data.repository

import android.content.Context
import com.example.vacones.Domain.HistoryEntryDomain
import com.example.vacones.Domain.RanchDomain
import com.example.vacones.data.remote.api.HistoryApiService
import com.example.vacones.data.remote.api.HomeApiService
import com.example.vacones.data.remote.api.VaconesApiClient
import com.example.vacones.security.SecureSessionStore
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.sync.Semaphore
import kotlinx.coroutines.sync.withPermit
import java.time.Instant
import java.time.OffsetDateTime

class HistoryRepository(
    context: Context,
    private val api: HistoryApiService = VaconesApiClient.create(HistoryApiService::class.java),
    private val homeApi: HomeApiService = VaconesApiClient.create(HomeApiService::class.java)
) {
    private val session = SecureSessionStore(context)

    private fun authorization(): String =
        session.load()?.let { "Bearer $it" } ?: throw IllegalStateException("Sesión no disponible")

    suspend fun ranches(): List<RanchDomain> = homeApi.ranches(authorization()).map {
        RanchDomain(it.id, it.name, it.timezone, it.role)
    }

    suspend fun analyses(ranchId: String): List<HistoryEntryDomain> = coroutineScope {
        val authorization = authorization()
        val cows = api.cows(authorization, ranchId)
        val permits = Semaphore(6)
        cows.map { cow ->
            async {
                permits.withPermit {
                    api.analyses(authorization, ranchId, cow.id).map { analysis ->
                        HistoryEntryDomain(
                            id = analysis.id,
                            cowId = cow.id,
                            cowName = cow.name?.takeIf(String::isNotBlank) ?: cow.earTag,
                            earTag = cow.earTag,
                            corralName = cow.corralName,
                            status = analysis.status,
                            bcs = analysis.predictedBcs,
                            createdAt = parseInstant(analysis.createdAt),
                            completedAt = analysis.completedAt?.let(::parseInstant)
                        )
                    }
                }
            }
        }.awaitAll().flatten().sortedByDescending { it.createdAt }
    }

    private fun parseInstant(value: String): Instant = try {
        Instant.parse(value)
    } catch (_: Exception) {
        OffsetDateTime.parse(value).toInstant()
    }
}
