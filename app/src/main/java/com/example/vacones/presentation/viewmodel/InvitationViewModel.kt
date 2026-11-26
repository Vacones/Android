package com.example.vacones.presentation.viewmodel

import android.app.Application
import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.vacones.Domain.InvitationDomain
import com.example.vacones.Domain.RanchDomain
import com.example.vacones.Domain.SentInvitationDomain
import com.example.vacones.data.local.AppPreferences
import com.example.vacones.data.repository.HomeRepository
import com.example.vacones.data.repository.InvitationRepository
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch
import retrofit2.HttpException
import java.io.IOException

data class InvitationUiState(
    val loading: Boolean = true,
    val inbox: List<InvitationDomain> = emptyList(),
    val ranches: List<RanchDomain> = emptyList(),
    val selectedRanchId: String? = null,
    val sent: List<SentInvitationDomain> = emptyList(),
    val workingId: String? = null,
    val sending: Boolean = false,
    val error: String? = null,
    val sendError: String? = null,
    val sentNotice: String? = null
) {
    val selectedRanch: RanchDomain? get() = ranches.firstOrNull { it.id == selectedRanchId }
    val canInvite: Boolean get() = selectedRanch?.role in listOf("owner", "manager")
}

class InvitationViewModel(application: Application) : AndroidViewModel(application) {
    private val repository = InvitationRepository(application)
    private val homeRepository = HomeRepository(application)
    private val prefs = AppPreferences(application)
    private var refreshJob: Job? = null
    var state = mutableStateOf(InvitationUiState())
        private set

    init { refresh() }

    fun refresh() {
        refreshJob?.cancel()
        refreshJob = viewModelScope.launch {
            state.value = state.value.copy(loading = true, error = null)
            try {
                val inbox = repository.inbox()
                val ranches = homeRepository.ranches()
                val selected = prefs.pickRanch(state.value.selectedRanchId, ranches.map { it.id })
                val canInvite = ranches.firstOrNull { it.id == selected }?.role in listOf("owner", "manager")
                val sent = if (selected != null && canInvite) repository.sent(selected) else emptyList()
                state.value = state.value.copy(loading = false, inbox = inbox, ranches = ranches,
                    selectedRanchId = selected, sent = sent)
            } catch (cancelled: CancellationException) { throw cancelled }
            catch (error: Exception) {
                state.value = state.value.copy(loading = false, error = when (error) {
                    is HttpException -> "No se pudieron cargar las invitaciones (${error.code()})."
                    is IOException -> "No hay conexión con el servidor. Revisa tu red."
                    else -> "No se pudieron cargar las invitaciones."
                })
            }
        }
    }

    fun selectRanch(id: String) {
        if (state.value.ranches.none { it.id == id }) return
        prefs.selectedRanchId = id
        state.value = state.value.copy(selectedRanchId = id, sent = emptyList(), sentNotice = null)
        refresh()
    }

    fun send(email: String, role: String) {
        val ranch = state.value.selectedRanch ?: return
        val clean = email.trim()
        if (!state.value.canInvite || (ranch.role == "manager" && role == "manager")) {
            state.value = state.value.copy(sendError = "Tu rol no permite enviar esa invitación.")
            return
        }
        if (!android.util.Patterns.EMAIL_ADDRESS.matcher(clean).matches()) {
            state.value = state.value.copy(sendError = "Escribe un correo válido.")
            return
        }
        if (state.value.sending) return
        viewModelScope.launch {
            state.value = state.value.copy(sending = true, sendError = null, sentNotice = null)
            try {
                repository.create(ranch.id, clean, role)
                state.value = state.value.copy(sending = false,
                    sentNotice = "Invitación enviada. La persona la verá en su aplicación.")
                try {
                    val sent = repository.sent(ranch.id)
                    state.value = state.value.copy(sent = sent)
                } catch (cancelled: CancellationException) { throw cancelled }
                catch (_: Exception) { /* La invitación ya se envió; la lista se puede actualizar luego. */ }
            } catch (cancelled: CancellationException) { throw cancelled }
            catch (error: Exception) {
                state.value = state.value.copy(sending = false, sendError = when {
                    error is HttpException && error.code() == 404 -> "Esa persona debe registrarse primero."
                    error is HttpException && error.code() == 409 -> "Ya pertenece al rancho o tiene una invitación pendiente."
                    error is HttpException && error.code() == 403 -> "Tu rol no permite invitar a esa persona."
                    error is IOException -> "No hay conexión con el servidor."
                    else -> "No se pudo enviar la invitación."
                })
            }
        }
    }

    fun accept(id: String, onAccepted: () -> Unit) = respond(id, true, onAccepted)
    fun decline(id: String) = respond(id, false, {})

    private fun respond(id: String, accepting: Boolean, onAccepted: () -> Unit) {
        if (state.value.workingId != null) return
        viewModelScope.launch {
            state.value = state.value.copy(workingId = id, error = null)
            try {
                if (accepting) {
                    prefs.selectedRanchId = repository.accept(id)
                    state.value = state.value.copy(workingId = null,
                        inbox = state.value.inbox.filterNot { it.id == id })
                    onAccepted()
                } else {
                    repository.decline(id)
                    state.value = state.value.copy(workingId = null,
                        inbox = state.value.inbox.filterNot { it.id == id })
                }
            } catch (cancelled: CancellationException) { throw cancelled }
            catch (error: Exception) {
                state.value = state.value.copy(workingId = null, error = when {
                    error is HttpException && error.code() == 404 -> "La invitación ya no está disponible. Actualiza la lista."
                    error is HttpException && error.code() == 409 -> "Ya perteneces a ese rancho. Actualiza la lista."
                    error is IOException -> "No hay conexión con el servidor."
                    else -> "No se pudo responder a la invitación."
                })
            }
        }
    }
}
