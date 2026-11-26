package com.example.vacones.data.repository

import android.content.Context
import com.example.vacones.Domain.InvitationDomain
import com.example.vacones.Domain.SentInvitationDomain
import com.example.vacones.data.remote.api.InvitationApiService
import com.example.vacones.data.remote.api.VaconesApiClient
import com.example.vacones.data.remote.dto.CreateInvitationRequest
import com.example.vacones.security.SecureSessionStore

class InvitationRepository(
    context: Context,
    private val api: InvitationApiService = VaconesApiClient.create(InvitationApiService::class.java)
) {
    private val session = SecureSessionStore(context)
    private fun authorization(): String =
        session.load()?.let { "Bearer $it" } ?: throw IllegalStateException("Sesión no disponible")

    suspend fun inbox(): List<InvitationDomain> = api.inbox(authorization()).map {
        InvitationDomain(it.id, it.ranchId, it.ranchName, it.role, it.invitedByName)
    }

    suspend fun sent(ranchId: String): List<SentInvitationDomain> = api.sent(authorization(), ranchId).map {
        SentInvitationDomain(it.id, it.fullName, it.email, it.role)
    }

    suspend fun create(ranchId: String, email: String, role: String) {
        api.create(authorization(), ranchId, CreateInvitationRequest(email.trim(), role))
    }

    suspend fun accept(id: String): String = api.accept(authorization(), id).ranchId
    suspend fun decline(id: String) { api.decline(authorization(), id) }
}
