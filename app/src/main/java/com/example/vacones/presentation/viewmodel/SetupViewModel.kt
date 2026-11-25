package com.example.vacones.presentation.viewmodel

import android.app.Application
import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.vacones.Domain.CorralDomain
import com.example.vacones.Domain.CowDomain
import com.example.vacones.Domain.CowFormData
import com.example.vacones.Domain.RanchDomain
import com.example.vacones.data.local.AppPreferences
import com.example.vacones.data.remote.serverMessage
import com.example.vacones.data.repository.CowsRepository
import com.example.vacones.data.repository.RanchRepository
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.launch
import retrofit2.HttpException
import java.io.IOException

/** Pasos para dejar listo el primer rancho: rancho, corral, vaca y primer análisis. */
enum class SetupStep { CHOOSE, CREATE_RANCH, JOIN, CORRAL, COW, DONE }

data class SetupUiState(
    val step: SetupStep = SetupStep.CHOOSE,
    val working: Boolean = false,
    val error: String? = null,
    val ranch: RanchDomain? = null,
    val corral: CorralDomain? = null,
    val cow: CowDomain? = null,
    val joined: Boolean = false,
    /** El backend aún no acepta códigos; solo queda que el dueño agregue al usuario por correo. */
    val codesUnavailable: Boolean = false,
    val noInvitationYet: Boolean = false
)

class SetupViewModel(application: Application) : AndroidViewModel(application) {
    private val ranches = RanchRepository(application)
    private val cows = CowsRepository(application)
    private val prefs = AppPreferences(application)
    var state = mutableStateOf(SetupUiState())
        private set

    fun goTo(step: SetupStep) {
        if (state.value.working) return
        state.value = state.value.copy(step = step, error = null, noInvitationYet = false)
    }

    /** Atrás solo regresa a la elección mientras no se haya creado nada. */
    fun back(): Boolean {
        val current = state.value
        if (current.working) return true
        return when (current.step) {
            SetupStep.CREATE_RANCH, SetupStep.JOIN -> { goTo(SetupStep.CHOOSE); true }
            else -> false
        }
    }

    fun createRanch(name: String) {
        val clean = name.trim()
        if (clean.isEmpty() || clean.length > 120) {
            state.value = state.value.copy(error = "Escribe el nombre del rancho.")
            return
        }
        run({ "No se pudo crear el rancho." }) {
            val ranch = ranches.createRanch(clean)
            state.value = state.value.copy(ranch = ranch, step = SetupStep.CORRAL)
        }
    }

    fun joinRanch(code: String) {
        val clean = RanchRepository.normalizeInviteCode(code)
        if (clean.length != 8) {
            state.value = state.value.copy(error = "El código tiene 8 letras y números.")
            return
        }
        run({ error ->
            if (error is HttpException && error.code() == 404) {
                if (error.serverMessage() == "Ruta no encontrada") {
                    state.value = state.value.copy(codesUnavailable = true)
                    "Tu servidor todavía no acepta códigos. Pide al dueño que te agregue con tu correo."
                } else "Ese código no existe. Revisa que esté bien escrito o pide uno nuevo."
            } else if (error is HttpException && error.code() == 403) {
                "Tu acceso a ese rancho está desactivado. Habla con el dueño."
            } else "No se pudo unir al rancho."
        }) {
            val ranch = ranches.join(clean)
            state.value = state.value.copy(ranch = ranch, joined = true, step = SetupStep.DONE)
        }
    }

    /** Para quien fue agregado por correo: revisa si ya tiene un rancho. */
    fun checkInvitations() {
        run({ "No se pudo revisar tus ranchos." }) {
            val list = ranches.ranches()
            val ranch = list.firstOrNull { it.id == prefs.selectedRanchId } ?: list.firstOrNull()
            if (ranch == null) {
                state.value = state.value.copy(noInvitationYet = true)
            } else {
                prefs.selectedRanchId = ranch.id
                state.value = state.value.copy(ranch = ranch, joined = true, step = SetupStep.DONE)
            }
        }
    }

    fun createCorral(name: String) {
        val ranchId = state.value.ranch?.id ?: return
        val clean = name.trim()
        if (clean.isEmpty() || clean.length > 120) {
            state.value = state.value.copy(error = "Escribe el nombre del corral.")
            return
        }
        run({ error ->
            if (error is HttpException && error.code() == 409) "Ya hay un corral con ese nombre."
            else "No se pudo crear el corral."
        }) {
            val corral = ranches.createCorral(ranchId, clean)
            state.value = state.value.copy(corral = corral, step = SetupStep.COW)
        }
    }

    fun createCow(earTag: String, name: String) {
        val ranchId = state.value.ranch?.id ?: return
        val tag = earTag.trim()
        if (tag.isEmpty() || tag.length > 100) {
            state.value = state.value.copy(error = "Escribe el número de arete.")
            return
        }
        run({ error ->
            if (error is HttpException && error.code() == 409) "Ese arete ya está registrado en el rancho."
            else "No se pudo registrar la vaca."
        }) {
            val cow = cows.createCow(ranchId, CowFormData(
                name = name.trim().takeIf(String::isNotEmpty)?.take(120), earTag = tag,
                corralId = state.value.corral?.id, notes = null))
            state.value = state.value.copy(cow = cow.copy(corralName = state.value.corral?.name),
                step = SetupStep.DONE)
        }
    }

    private fun run(message: (Exception) -> String, block: suspend () -> Unit) {
        if (state.value.working) return
        viewModelScope.launch {
            state.value = state.value.copy(working = true, error = null, noInvitationYet = false)
            try {
                block()
                state.value = state.value.copy(working = false)
            } catch (cancelled: CancellationException) {
                throw cancelled
            } catch (error: Exception) {
                val text = when {
                    error is IOException -> "No hay conexión con el servidor. Revisa tu red."
                    error is HttpException && error.code() == 401 -> "Tu sesión terminó. Inicia sesión de nuevo."
                    error is HttpException && error.code() == 429 -> "Demasiados intentos. Espera unos minutos."
                    else -> message(error)
                }
                state.value = state.value.copy(working = false, error = text)
            }
        }
    }
}
