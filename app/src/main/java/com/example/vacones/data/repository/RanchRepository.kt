package com.example.vacones.data.repository

import android.content.Context
import com.example.vacones.Domain.CorralDomain
import com.example.vacones.Domain.MemberDomain
import com.example.vacones.Domain.RanchDomain
import com.example.vacones.data.local.AppPreferences
import com.example.vacones.data.remote.isMissingRoute
import com.example.vacones.data.remote.api.RanchApiService
import com.example.vacones.data.remote.api.VaconesApiClient
import com.example.vacones.data.remote.dto.AddMemberRequest
import com.example.vacones.data.remote.dto.CreateCorralRequest
import com.example.vacones.data.remote.dto.CreateRanchRequest
import com.example.vacones.data.remote.dto.JoinRanchRequest
import com.example.vacones.security.SecureSessionStore
import retrofit2.HttpException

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

    suspend fun join(code: String): RanchDomain {
        val dto = api.join(authorization(), JoinRanchRequest(normalizeInviteCode(code)))
        prefs.selectedRanchId = dto.id
        return RanchDomain(dto.id, dto.name, dto.timezone ?: "America/Mexico_City", dto.role ?: "worker")
    }

    /** null si el backend todavía no tiene códigos de invitación. */
    suspend fun inviteCode(ranchId: String): String? = try {
        api.inviteCode(authorization(), ranchId).inviteCode
    } catch (error: HttpException) {
        if (error.isMissingRoute()) null else throw error
    }

    suspend fun newInviteCode(ranchId: String): String =
        api.newInviteCode(authorization(), ranchId).inviteCode

    suspend fun members(ranchId: String): List<MemberDomain> =
        api.members(authorization(), ranchId).map {
            MemberDomain(it.id, it.fullName, it.email, it.role, it.status == "active")
        }

    suspend fun addMember(ranchId: String, email: String, role: String) {
        api.addMember(authorization(), ranchId, AddMemberRequest(email.trim(), role))
    }

    suspend fun corrals(ranchId: String): List<CorralDomain> =
        api.corrals(authorization(), ranchId).map { CorralDomain(it.id, it.name) }

    suspend fun createCorral(ranchId: String, name: String): CorralDomain =
        api.createCorral(authorization(), ranchId, CreateCorralRequest(name.trim()))
            .let { CorralDomain(it.id, it.name) }

    companion object {
        /** Mayúsculas, sin espacios ni guiones, para aceptar el código como lo dicten. */
        fun normalizeInviteCode(code: String): String =
            code.uppercase().filter { it.isLetterOrDigit() }
    }
}
