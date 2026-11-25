package com.example.vacones.presentation.viewmodel

import android.app.Application
import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.vacones.Domain.DashboardDomain
import com.example.vacones.Domain.HistoryEntryDomain
import com.example.vacones.Domain.RanchDomain
import com.example.vacones.data.local.AppPreferences
import com.example.vacones.data.repository.HistoryRepository
import com.example.vacones.data.repository.RanchRepository
import com.example.vacones.data.repository.HomeRepository
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch
import retrofit2.HttpException
import java.io.IOException

data class HomeUiState(
    val loading: Boolean = true,
    val ranches: List<RanchDomain> = emptyList(),
    val selectedRanchId: String? = null,
    val dashboard: DashboardDomain? = null,
    val recentAnalyses: List<HistoryEntryDomain> = emptyList(),
    val recentLoading: Boolean = false,
    val recentError: String? = null,
    val photoRevision: Int = 0,
    val error: String? = null,
    val savingCorral: Boolean = false,
    val corralError: String? = null,
    val corralCreated: Int = 0
) {
    val selectedRanch: RanchDomain? get() = ranches.firstOrNull { it.id == selectedRanchId }
    val canEdit: Boolean get() = selectedRanch?.role in setOf("owner", "manager", "worker")
}

class HomeViewModel(application: Application) : AndroidViewModel(application) {
    private val repository = HomeRepository(application)
    private val historyRepository = HistoryRepository(application)
    private val ranchRepository = RanchRepository(application)
    private val prefs = AppPreferences(application)
    private var loadJob: Job? = null
    var state = mutableStateOf(HomeUiState())
        private set

    private var shownOnce = false

    init { refresh() }

    /** Al volver al inicio desde otra pestaña se recargan los conteos de Primeros pasos. */
    fun onShown() {
        if (!shownOnce) { shownOnce = true; return }
        if (!state.value.loading) refresh()
    }

    fun refresh() {
        loadJob?.cancel()
        loadJob = viewModelScope.launch {
            state.value = state.value.copy(loading = true, error = null,
                recentAnalyses = emptyList(), recentLoading = false, recentError = null,
                photoRevision = state.value.photoRevision + 1)
            try {
                val ranches = repository.ranches()
                val selected = prefs.pickRanch(state.value.selectedRanchId, ranches.map { it.id })
                state.value = state.value.copy(
                    ranches = ranches,
                    selectedRanchId = selected,
                    dashboard = null
                )
                loadContent(selected)
            } catch (cancelled: CancellationException) {
                throw cancelled
            } catch (error: Exception) {
                state.value = state.value.copy(loading = false, error = error.messageForHome())
            }
        }
    }

    fun selectRanch(ranchId: String) {
        if (ranchId == state.value.selectedRanchId || state.value.ranches.none { it.id == ranchId }) return
        prefs.selectedRanchId = ranchId
        loadJob?.cancel()
        loadJob = viewModelScope.launch {
            state.value = state.value.copy(
                selectedRanchId = ranchId,
                dashboard = null,
                recentAnalyses = emptyList(),
                recentLoading = false,
                recentError = null,
                photoRevision = state.value.photoRevision + 1,
                loading = true,
                error = null
            )
            try {
                loadContent(ranchId)
            } catch (cancelled: CancellationException) {
                throw cancelled
            } catch (error: Exception) {
                state.value = state.value.copy(loading = false, error = error.messageForHome())
            }
        }
    }

    fun clearCorralError() { state.value = state.value.copy(corralError = null) }

    fun createCorral(name: String) {
        val ranchId = state.value.selectedRanchId ?: return
        val clean = name.trim()
        if (clean.isEmpty() || state.value.savingCorral) return
        viewModelScope.launch {
            state.value = state.value.copy(savingCorral = true, corralError = null)
            try {
                ranchRepository.createCorral(ranchId, clean)
                val dashboard = repository.dashboard(ranchId)
                state.value = state.value.copy(savingCorral = false, dashboard = dashboard,
                    corralCreated = state.value.corralCreated + 1)
            } catch (cancelled: CancellationException) {
                throw cancelled
            } catch (error: Exception) {
                state.value = state.value.copy(savingCorral = false, corralError = when {
                    error is HttpException && error.code() == 409 -> "Ya hay un corral con ese nombre."
                    error is IOException -> "No hay conexión con el servidor."
                    else -> "No se pudo crear el corral."
                })
            }
        }
    }

    private suspend fun loadContent(ranchId: String?) {
        val dashboard = ranchId?.let { repository.dashboard(it) }
        state.value = state.value.copy(loading = false, dashboard = dashboard,
            recentLoading = ranchId != null)
        if (ranchId == null) return
        try {
            val recent = historyRepository.analyses(ranchId)
                .filter { it.status == "completed" && it.bcs != null }
                .take(3)
            state.value = state.value.copy(recentAnalyses = recent, recentLoading = false)
        } catch (cancelled: CancellationException) {
            throw cancelled
        } catch (error: Exception) {
            state.value = state.value.copy(recentLoading = false,
                recentError = error.messageForRecent())
        }
    }

    private fun Exception.messageForRecent(): String = when (this) {
        is HttpException -> if (code() == 401 || code() == 403)
            "La sesión terminó. Inicia sesión de nuevo para ver los análisis."
            else "No se pudieron cargar los análisis recientes (${code()})."
        is IOException -> "No se pudieron cargar los análisis recientes. Revisa tu conexión."
        else -> "No se pudieron cargar los análisis recientes."
    }

    private fun Exception.messageForHome(): String = when (this) {
        is HttpException -> if (code() == 401 || code() == 403) {
            "Tu sesión ya no está disponible. Vuelve a iniciar sesión."
        } else {
            "No se pudo cargar el resumen del rancho (" + code() + ")."
        }
        is IOException -> "No se pudo conectar con el servidor. Revisa tu conexión."
        else -> "No se pudo cargar el resumen del rancho."
    }
}
