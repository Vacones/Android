package com.example.vacones.presentation.viewmodel

import android.app.Application
import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.vacones.Domain.CorralDomain
import com.example.vacones.Domain.MemberDomain
import com.example.vacones.Domain.RanchDomain
import com.example.vacones.data.local.AppPreferences
import com.example.vacones.data.repository.RanchRepository
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.launch
import retrofit2.HttpException
import java.io.IOException

data class RanchUiState(
    val loading: Boolean = true,
    val ranches: List<RanchDomain> = emptyList(),
    val selectedRanchId: String? = null,
    val corrals: List<CorralDomain> = emptyList(),
    val members: List<MemberDomain> = emptyList(),
    val inviteCode: String? = null,
    /** El backend todavía no tiene códigos de invitación. */
    val inviteUnavailable: Boolean = false,
    val working: Boolean = false,
    val corralError: String? = null,
    val corralCreated: Int = 0,
    val memberError: String? = null,
    val memberAdded: Int = 0,
    val error: String? = null
) {
    val selectedRanch: RanchDomain? get() = ranches.firstOrNull { it.id == selectedRanchId }
    val role: String? get() = selectedRanch?.role
    val canInvite: Boolean get() = role == "owner" || role == "manager"
    val isOwner: Boolean get() = role == "owner"
    val canEdit: Boolean get() = role == "owner" || role == "manager" || role == "worker"
}

class RanchViewModel(application: Application) : AndroidViewModel(application) {
    private val repository = RanchRepository(application)
    private val prefs = AppPreferences(application)
    var state = mutableStateOf(RanchUiState())
        private set

    init { refresh() }

    fun refresh() {
        viewModelScope.launch {
            state.value = state.value.copy(loading = true, error = null)
            try {
                val ranches = repository.ranches()
                val ranchId = prefs.pickRanch(state.value.selectedRanchId, ranches.map { it.id })
                state.value = state.value.copy(ranches = ranches, selectedRanchId = ranchId)
                if (ranchId == null) {
                    state.value = state.value.copy(loading = false)
                    return@launch
                }
                val role = ranches.first { it.id == ranchId }.role
                val corrals = repository.corrals(ranchId)
                val members = repository.members(ranchId)
                val code = if (role == "owner" || role == "manager") repository.inviteCode(ranchId) else null
                state.value = state.value.copy(loading = false, corrals = corrals, members = members,
                    inviteCode = code, inviteUnavailable = (role == "owner" || role == "manager") && code == null)
            } catch (cancelled: CancellationException) {
                throw cancelled
            } catch (error: Exception) {
                state.value = state.value.copy(loading = false, error = when (error) {
                    is IOException -> "No hay conexión con el servidor. Revisa tu red."
                    is HttpException -> "No se pudo cargar el rancho (${error.code()})."
                    else -> "No se pudo cargar el rancho."
                })
            }
        }
    }

    fun selectRanch(id: String) {
        if (id == state.value.selectedRanchId) return
        prefs.selectedRanchId = id
        state.value = state.value.copy(selectedRanchId = id, corrals = emptyList(), members = emptyList(),
            inviteCode = null, inviteUnavailable = false)
        refresh()
    }

    fun createCorral(name: String) {
        val ranchId = state.value.selectedRanchId ?: return
        val clean = name.trim()
        if (clean.isEmpty() || clean.length > 120) {
            state.value = state.value.copy(corralError = "Escribe el nombre del corral.")
            return
        }
        if (state.value.working) return
        viewModelScope.launch {
            state.value = state.value.copy(working = true, corralError = null)
            try {
                val corral = repository.createCorral(ranchId, clean)
                state.value = state.value.copy(working = false,
                    corrals = (state.value.corrals + corral).sortedBy { it.name.lowercase() },
                    corralCreated = state.value.corralCreated + 1)
            } catch (cancelled: CancellationException) { throw cancelled }
            catch (error: Exception) {
                state.value = state.value.copy(working = false, corralError = when {
                    error is HttpException && error.code() == 409 -> "Ya hay un corral con ese nombre."
                    error is HttpException && error.code() == 403 -> "Tu rol no permite crear corrales."
                    error is IOException -> "No hay conexión con el servidor."
                    else -> "No se pudo crear el corral."
                })
            }
        }
    }

    fun newInviteCode() {
        val ranchId = state.value.selectedRanchId ?: return
        if (state.value.working || !state.value.isOwner) return
        viewModelScope.launch {
            state.value = state.value.copy(working = true, error = null)
            try {
                state.value = state.value.copy(working = false, inviteCode = repository.newInviteCode(ranchId))
            } catch (cancelled: CancellationException) { throw cancelled }
            catch (_: Exception) {
                state.value = state.value.copy(working = false, error = "No se pudo generar un código nuevo.")
            }
        }
    }

    fun clearMemberError() { state.value = state.value.copy(memberError = null) }
    fun clearCorralError() { state.value = state.value.copy(corralError = null) }

    fun addMember(email: String, role: String) {
        val ranchId = state.value.selectedRanchId ?: return
        val clean = email.trim()
        if (!android.util.Patterns.EMAIL_ADDRESS.matcher(clean).matches()) {
            state.value = state.value.copy(memberError = "Escribe un correo válido.")
            return
        }
        if (state.value.working) return
        viewModelScope.launch {
            state.value = state.value.copy(working = true, memberError = null)
            try {
                repository.addMember(ranchId, clean, role)
                state.value = state.value.copy(working = false, members = repository.members(ranchId),
                    memberAdded = state.value.memberAdded + 1)
            } catch (cancelled: CancellationException) { throw cancelled }
            catch (error: Exception) {
                state.value = state.value.copy(working = false, memberError = when {
                    error is HttpException && error.code() == 404 ->
                        "Ese correo no tiene cuenta. Pídele que se registre en la app y vuelve a intentar."
                    error is HttpException && error.code() == 409 -> "Esa persona ya es parte del rancho."
                    error is HttpException && error.code() == 403 -> "Solo el dueño puede agregar personas."
                    error is IOException -> "No hay conexión con el servidor."
                    else -> "No se pudo agregar a la persona."
                })
            }
        }
    }
}
