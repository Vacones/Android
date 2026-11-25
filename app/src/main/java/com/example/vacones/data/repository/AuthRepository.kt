package com.example.vacones.data.repository

import android.content.Context
import com.example.vacones.data.remote.api.AuthApiClient
import com.example.vacones.data.remote.api.AuthApiService
import com.example.vacones.data.remote.dto.LoginRequest
import com.example.vacones.data.remote.dto.RegisterRequest
import com.example.vacones.data.remote.dto.UserDto
import com.example.vacones.Domain.UserDomain
import com.example.vacones.security.SecureSessionStore
import retrofit2.HttpException

class AuthRepository(context: Context, private val api: AuthApiService = AuthApiClient.service) {
    private val sessionStore = SecureSessionStore(context)

    suspend fun restoreUser(): UserDomain? {
        val token = sessionStore.load() ?: return null
        return try {
            api.currentUser("Bearer $token").toDomain()
        } catch (error: HttpException) {
            if (error.code() == 401 || error.code() == 403) sessionStore.clear()
            null
        }
    }

    suspend fun login(email: String, password: String, remember: Boolean): UserDomain {
        val session = api.login(LoginRequest(email, password))
        sessionStore.save(session.token, remember)
        return session.user.toDomain()
    }

    /** Crea la cuenta y deja la sesión abierta en este dispositivo. */
    suspend fun register(fullName: String, email: String, password: String): UserDomain {
        val session = api.register(RegisterRequest(fullName, email, password))
        sessionStore.save(session.token, true)
        return session.user.toDomain()
    }

    fun logout() = sessionStore.clear()

    private fun UserDto.toDomain() = UserDomain(id = id, fullName = fullName, email = email)
}
