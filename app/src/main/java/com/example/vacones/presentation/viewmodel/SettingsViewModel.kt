package com.example.vacones.presentation.viewmodel

import com.example.vacones.data.local.AppPreferences
import android.app.Application
import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.vacones.data.repository.HomeRepository
import com.example.vacones.data.repository.ProfileRepository
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.launch
import retrofit2.HttpException
import java.io.IOException

data class SettingsUiState(
    val ranchName: String? = null,
    val loadingRanch: Boolean = true,
    val ranchError: Boolean = false,
    val changingPassword: Boolean = false,
    val passwordError: String? = null,
    val passwordChanged: Boolean = false
)

class SettingsViewModel(application: Application) : AndroidViewModel(application) {
    private val homeRepository = HomeRepository(application)
    private val profileRepository = ProfileRepository(application)
    var state = mutableStateOf(SettingsUiState())
        private set

    init { refresh() }

    fun refresh() {
        viewModelScope.launch {
            state.value = state.value.copy(loadingRanch = true, ranchError = false)
            try {
                val ranches = homeRepository.ranches()
                val ranchId = AppPreferences(getApplication()).pickRanch(null, ranches.map { it.id })
                val ranch = ranches.firstOrNull { it.id == ranchId }
                state.value = state.value.copy(ranchName = ranch?.name,
                    loadingRanch = false)
            } catch (cancelled: CancellationException) { throw cancelled }
            catch (_: Exception) {
                state.value = state.value.copy(loadingRanch = false, ranchError = true)
            }
        }
    }

    fun clearPasswordStatus() {
        state.value = state.value.copy(passwordError = null, passwordChanged = false)
    }

    fun changePassword(current: String, next: String, confirmation: String) {
        if (state.value.changingPassword) return
        val error = when {
            current.isBlank() -> "Escribe tu contraseña actual."
            next.length !in 12..128 -> "La nueva contraseña debe tener entre 12 y 128 caracteres."
            next != confirmation -> "Las contraseñas nuevas no coinciden."
            next == current -> "Elige una contraseña diferente a la actual."
            else -> null
        }
        if (error != null) {
            state.value = state.value.copy(passwordError = error)
            return
        }
        viewModelScope.launch {
            state.value = state.value.copy(changingPassword = true, passwordError = null,
                passwordChanged = false)
            try {
                if (!profileRepository.changePassword(current, next)) {
                    throw IllegalStateException("El servidor no confirmó el cambio")
                }
                state.value = state.value.copy(changingPassword = false,
                    passwordChanged = true)
            } catch (cancelled: CancellationException) { throw cancelled }
            catch (error: Exception) {
                val message = when (error) {
                    is HttpException -> when (error.code()) {
                        401 -> "La contraseña actual es incorrecta o tu sesión expiró."
                        400 -> "Revisa la nueva contraseña. Debe tener al menos 12 caracteres."
                        else -> "No se pudo cambiar la contraseña (${error.code()})."
                    }
                    is IOException -> "No hay conexión. Inténtalo de nuevo."
                    else -> "No se pudo cambiar la contraseña."
                }
                state.value = state.value.copy(changingPassword = false,
                    passwordError = message)
            }
        }
    }
}
