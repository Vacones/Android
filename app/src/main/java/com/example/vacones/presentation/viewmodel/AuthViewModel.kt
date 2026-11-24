package com.example.vacones.presentation.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.vacones.data.repository.AuthRepository
import com.example.vacones.Domain.UserDomain
import kotlinx.coroutines.launch
import java.io.IOException
import retrofit2.HttpException

data class AuthUiState(
    val checkingSession: Boolean = true,
    val loading: Boolean = false,
    val user: UserDomain? = null,
    val error: String? = null
)

class AuthViewModel(application: Application) : AndroidViewModel(application) {
    private val repository = AuthRepository(application)
    var state = androidx.compose.runtime.mutableStateOf(AuthUiState())
        private set

    init {
        viewModelScope.launch {
            try {
                state.value = AuthUiState(checkingSession = false, user = repository.restoreUser())
            } catch (_: IOException) {
                state.value = AuthUiState(checkingSession = false, error = "No se pudo conectar con el servidor.")
            } catch (_: Exception) {
                state.value = AuthUiState(checkingSession = false, error = "No se pudo recuperar la sesión.")
            }
        }
    }

    fun login(email: String, password: String, remember: Boolean) {
        if (state.value.loading) return
        val cleanEmail = email.trim()
        if (cleanEmail.isBlank() || password.isBlank()) {
            state.value = state.value.copy(error = "Ingresa tu correo y contraseña.")
            return
        }
        state.value = state.value.copy(loading = true, error = null)
        viewModelScope.launch {
            try {
                val user = repository.login(cleanEmail, password, remember)
                state.value = AuthUiState(checkingSession = false, user = user)
            } catch (error: HttpException) {
                state.value = AuthUiState(checkingSession = false, error = if (error.code() == 401) "Correo o contraseña incorrectos." else "No se pudo iniciar sesión (${error.code()}).")
            } catch (_: IOException) {
                state.value = AuthUiState(checkingSession = false, error = "No se pudo conectar con el servidor. Revisa que el backend esté encendido.")
            } catch (_: Exception) {
                state.value = AuthUiState(checkingSession = false, error = "Ocurrió un error al iniciar sesión.")
            }
        }
    }

    fun logout() {
        repository.logout()
        state.value = AuthUiState(checkingSession = false)
    }

    fun updateUser(user: UserDomain) {
        if (state.value.user?.id == user.id) state.value = state.value.copy(user = user)
    }
}
