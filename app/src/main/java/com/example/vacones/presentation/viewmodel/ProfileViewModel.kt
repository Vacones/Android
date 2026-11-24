package com.example.vacones.presentation.viewmodel

import android.app.Application
import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.vacones.Domain.DashboardDomain
import com.example.vacones.Domain.RanchDomain
import com.example.vacones.Domain.UserDomain
import com.example.vacones.data.repository.HomeRepository
import com.example.vacones.data.repository.ProfileRepository
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.launch
import retrofit2.HttpException
import java.io.IOException

data class ProfileUiState(
    val loading: Boolean = true,
    val saving: Boolean = false,
    val user: UserDomain? = null,
    val ranch: RanchDomain? = null,
    val dashboard: DashboardDomain? = null,
    val error: String? = null,
    val saveError: String? = null,
    val saveSucceeded: Boolean = false
)

class ProfileViewModel(application: Application) : AndroidViewModel(application) {
    private val profileRepository = ProfileRepository(application)
    private val homeRepository = HomeRepository(application)
    var state = mutableStateOf(ProfileUiState())
        private set

    init { refresh() }

    fun clearSaveStatus() {
        state.value = state.value.copy(saveError = null, saveSucceeded = false)
    }

    fun refresh() {
        viewModelScope.launch {
            state.value = state.value.copy(loading = true, error = null)
            try {
                val user = profileRepository.profile()
                val ranch = homeRepository.ranches().firstOrNull()
                val dashboard = ranch?.let { homeRepository.dashboard(it.id) }
                state.value = state.value.copy(loading = false, user = user, ranch = ranch, dashboard = dashboard)
            } catch (cancelled: CancellationException) {
                throw cancelled
            } catch (error: Exception) {
                state.value = state.value.copy(loading = false, error = error.messageForProfile())
            }
        }
    }

    fun save(name: String, email: String, onUpdated: (UserDomain) -> Unit) {
        if (state.value.saving) return
        val cleanName = name.trim()
        val cleanEmail = email.trim()
        if (cleanName.isEmpty() || cleanName.length > 120 ||
            !android.util.Patterns.EMAIL_ADDRESS.matcher(cleanEmail).matches()) {
            state.value = state.value.copy(saveError = "Ingresa un nombre y correo válidos.", saveSucceeded = false)
            return
        }
        viewModelScope.launch {
            state.value = state.value.copy(saving = true, saveError = null, saveSucceeded = false)
            try {
                val user = profileRepository.update(cleanName, cleanEmail)
                state.value = state.value.copy(saving = false, user = user, saveSucceeded = true)
                onUpdated(user)
            } catch (cancelled: CancellationException) {
                throw cancelled
            } catch (error: Exception) {
                state.value = state.value.copy(saving = false, saveError = error.messageForProfile())
            }
        }
    }

    private fun Exception.messageForProfile(): String = when (this) {
        is HttpException -> when (code()) {
            401, 403 -> "Tu sesión ya no está disponible. Vuelve a iniciar sesión."
            409 -> "Ese correo ya está registrado."
            else -> "No se pudo completar la operación (${code()})."
        }
        is IOException -> "No se pudo conectar con el servidor. Revisa tu conexión."
        else -> "No se pudo cargar el perfil."
    }
}
