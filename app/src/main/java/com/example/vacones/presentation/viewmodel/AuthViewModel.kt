package com.example.vacones.presentation.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.vacones.data.local.AppPreferences
import com.example.vacones.data.repository.AuthRepository
import com.example.vacones.data.repository.RanchRepository
import com.example.vacones.Domain.UserDomain
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.launch
import java.io.IOException
import retrofit2.HttpException

data class AuthUiState(
    val checkingSession: Boolean = true,
    val loading: Boolean = false,
    val user: UserDomain? = null,
    /** null mientras se revisa; false lleva a configurar el rancho. */
    val hasRanch: Boolean? = null,
    val error: String? = null
)

class AuthViewModel(application: Application) : AndroidViewModel(application) {
    private val repository = AuthRepository(application)
    private val ranchRepository = RanchRepository(application)
    var state = androidx.compose.runtime.mutableStateOf(AuthUiState())
        private set

    init {
        viewModelScope.launch {
            try {
                val user = repository.restoreUser()
                state.value = AuthUiState(checkingSession = false, user = user)
                if (user != null) checkRanches()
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
                checkRanches()
            } catch (error: HttpException) {
                state.value = AuthUiState(checkingSession = false, error = when (error.code()) {
                    401 -> "Correo o contraseña incorrectos."
                    429 -> "Demasiados intentos. Espera unos minutos y vuelve a intentar."
                    else -> "No se pudo iniciar sesión (${error.code()})."
                })
            } catch (_: IOException) {
                state.value = AuthUiState(checkingSession = false, error = "No se pudo conectar con el servidor. Revisa que el backend esté encendido.")
            } catch (_: Exception) {
                state.value = AuthUiState(checkingSession = false, error = "Ocurrió un error al iniciar sesión.")
            }
        }
    }

    fun register(fullName: String, email: String, password: String, confirmation: String) {
        if (state.value.loading) return
        val cleanName = fullName.trim()
        val cleanEmail = email.trim()
        val problem = when {
            cleanName.isEmpty() -> "Escribe tu nombre."
            cleanName.length > 120 -> "El nombre es demasiado largo."
            !android.util.Patterns.EMAIL_ADDRESS.matcher(cleanEmail).matches() -> "Escribe un correo válido."
            password.length !in 12..128 -> "La contraseña debe tener entre 12 y 128 caracteres."
            password != confirmation -> "Las contraseñas no coinciden."
            else -> null
        }
        if (problem != null) {
            state.value = state.value.copy(error = problem)
            return
        }
        state.value = state.value.copy(loading = true, error = null)
        viewModelScope.launch {
            try {
                val user = repository.register(cleanName, cleanEmail, password)
                // Una cuenta nueva todavía no pertenece a ningún rancho.
                state.value = AuthUiState(checkingSession = false, user = user, hasRanch = false)
            } catch (error: HttpException) {
                state.value = state.value.copy(loading = false, error = when (error.code()) {
                    409 -> "Ya existe una cuenta con ese correo. Inicia sesión."
                    400 -> "Revisa los datos. La contraseña debe tener al menos 12 caracteres."
                    429 -> "Demasiados intentos. Espera unos minutos y vuelve a intentar."
                    else -> "No se pudo crear la cuenta (${error.code()})."
                })
            } catch (_: IOException) {
                state.value = state.value.copy(loading = false,
                    error = "No se pudo conectar con el servidor. Revisa tu conexión.")
            } catch (_: Exception) {
                state.value = state.value.copy(loading = false, error = "Ocurrió un error al crear la cuenta.")
            }
        }
    }

    fun clearError() {
        if (state.value.error != null) state.value = state.value.copy(error = null)
    }

    /** Si falla la red se deja pasar al inicio, que ya muestra el error y permite reintentar. */
    private suspend fun checkRanches() {
        val hasRanch = try {
            ranchRepository.ranches().isNotEmpty()
        } catch (cancelled: CancellationException) {
            throw cancelled
        } catch (_: Exception) {
            true
        }
        if (state.value.user != null) state.value = state.value.copy(hasRanch = hasRanch)
    }

    /** El usuario terminó de crear su rancho o se unió a uno. */
    fun ranchReady() {
        if (state.value.user != null) state.value = state.value.copy(hasRanch = true)
    }

    fun logout() {
        repository.logout()
        AppPreferences(getApplication()).selectedRanchId = null
        state.value = AuthUiState(checkingSession = false)
    }

    fun updateUser(user: UserDomain) {
        if (state.value.user?.id == user.id) state.value = state.value.copy(user = user)
    }
}
