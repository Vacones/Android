package com.example.vacones.data.repository

import android.content.Context
import com.example.vacones.Domain.UserDomain
import com.example.vacones.data.remote.api.ProfileApiService
import com.example.vacones.data.remote.api.VaconesApiClient
import com.example.vacones.data.remote.dto.UpdateProfileRequest
import com.example.vacones.data.remote.dto.ChangePasswordRequest
import com.example.vacones.data.remote.dto.UserDto
import com.example.vacones.security.SecureSessionStore

class ProfileRepository(
    context: Context,
    private val api: ProfileApiService = VaconesApiClient.create(ProfileApiService::class.java)
) {
    private val session = SecureSessionStore(context)
    private fun authorization(): String = session.load()?.let { "Bearer $it" }
        ?: throw IllegalStateException("Sesión no disponible")

    suspend fun profile(): UserDomain = api.profile(authorization()).toDomain()

    suspend fun update(name: String, email: String): UserDomain =
        api.updateProfile(authorization(), UpdateProfileRequest(name, email)).toDomain()

    suspend fun changePassword(currentPassword: String, newPassword: String): Boolean =
        api.changePassword(authorization(),
            ChangePasswordRequest(currentPassword, newPassword)).changed

    private fun UserDto.toDomain() = UserDomain(id, fullName, email)
}
