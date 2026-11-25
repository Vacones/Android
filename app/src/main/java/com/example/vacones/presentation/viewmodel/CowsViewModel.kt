package com.example.vacones.presentation.viewmodel

import android.app.Application
import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.vacones.Domain.CorralDomain
import com.example.vacones.Domain.CowAssessmentDomain
import com.example.vacones.Domain.CowDomain
import com.example.vacones.Domain.CowFormData
import com.example.vacones.Domain.LactationDomain
import com.example.vacones.Domain.RanchDomain
import com.example.vacones.data.local.AppPreferences
import com.example.vacones.data.repository.CowsRepository
import com.example.vacones.data.repository.RanchRepository
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Semaphore
import kotlinx.coroutines.sync.withPermit
import retrofit2.HttpException
import java.io.IOException

enum class CowsFilter { ALL, ATTENTION, ARCHIVED }
enum class CowsSort { LATEST_ANALYSIS, NAME, LOWEST_BCS }

data class CowsUiState(
    val loading: Boolean = true,
    val assessmentsLoading: Boolean = false,
    val ranches: List<RanchDomain> = emptyList(),
    val selectedRanchId: String? = null,
    val cows: List<CowDomain> = emptyList(),
    val archivedCows: List<CowDomain> = emptyList(),
    val corrals: List<CorralDomain> = emptyList(),
    val assessments: Map<String, List<CowAssessmentDomain>> = emptyMap(),
    val assessmentFailedIds: Set<String> = emptySet(),
    val selectedCowId: String? = null,
    val lactations: List<LactationDomain> = emptyList(),
    val detailLoading: Boolean = false,
    val query: String = "",
    val filter: CowsFilter = CowsFilter.ALL,
    val selectedCorralId: String? = null,
    val sort: CowsSort = CowsSort.LATEST_ANALYSIS,
    val visibleCount: Int = 5,
    val photoRevision: Int = 0,
    val savingCow: Boolean = false,
    val cowFormError: String? = null,
    val createdCowId: String? = null,
    val updatedCowId: String? = null,
    val creatingCorral: Boolean = false,
    val corralError: String? = null,
    val newCorralId: String? = null,
    val error: String? = null
) {
    val selectedRanch get() = ranches.firstOrNull { it.id == selectedRanchId }
    val selectedCow get() = (cows + archivedCows).firstOrNull { it.id == selectedCowId }
    val visibleCows get(): List<CowDomain> {
        val source = when (filter) {
            CowsFilter.ALL, CowsFilter.ATTENTION -> cows
            CowsFilter.ARCHIVED -> archivedCows
        }
        val matching = source.filter { cow ->
            (query.isBlank() || listOfNotNull(cow.name, cow.earTag, cow.corralName)
                .any { it.contains(query.trim(), ignoreCase = true) }) &&
                (selectedCorralId == null || cow.corralId == selectedCorralId) &&
                (filter != CowsFilter.ATTENTION ||
                    assessments[cow.id]?.firstOrNull()?.bcs?.let { it <= 2.75 || it > 3.75 } == true)
        }
        return when (sort) {
            CowsSort.LATEST_ANALYSIS -> matching.sortedWith(compareByDescending<CowDomain> {
                assessments[it.id]?.firstOrNull()?.assessedAt.orEmpty()
            }.thenBy(String.CASE_INSENSITIVE_ORDER) { it.name ?: it.earTag })
            CowsSort.NAME -> matching.sortedWith(compareBy(String.CASE_INSENSITIVE_ORDER) {
                it.name ?: it.earTag
            })
            CowsSort.LOWEST_BCS -> matching.sortedWith(compareBy<CowDomain> {
                assessments[it.id]?.firstOrNull()?.bcs ?: Double.MAX_VALUE
            }.thenBy { it.name ?: it.earTag })
        }
    }
    val attentionCount get() = cows.count { cow ->
        assessments[cow.id]?.firstOrNull()?.bcs?.let { it <= 2.75 || it > 3.75 } == true
    }
}

class CowsViewModel(application: Application) : AndroidViewModel(application) {
    private val repository = CowsRepository(application)
    private val ranchRepository = RanchRepository(application)
    private val prefs = AppPreferences(application)
    private var loadJob: Job? = null
    private var detailJob: Job? = null
    var state = mutableStateOf(CowsUiState())
        private set

    private var shownOnce = false

    init { refresh() }

    /** Recarga al volver a la pestaña, salvo que haya una ficha abierta. */
    fun onShown() {
        if (!shownOnce) { shownOnce = true; return }
        val current = state.value
        if (!current.loading && !current.savingCow && current.selectedCowId == null) refresh()
    }

    fun refresh() {
        loadJob?.cancel()
        loadJob = viewModelScope.launch {
            state.value = state.value.copy(loading = true, error = null,
                photoRevision = state.value.photoRevision + 1)
            try {
                val ranches = repository.ranches()
                val ranchId = prefs.pickRanch(state.value.selectedRanchId, ranches.map { it.id })
                val cows = ranchId?.let { repository.cows(it, "active") }.orEmpty()
                val archived = ranchId?.let { repository.cows(it, "archived") }.orEmpty()
                val corrals = ranchId?.let { repository.corrals(it) }.orEmpty()
                state.value = state.value.copy(loading = false, ranches = ranches,
                    selectedRanchId = ranchId, cows = cows, archivedCows = archived,
                    corrals = corrals, assessments = emptyMap(), assessmentFailedIds = emptySet(),
                    assessmentsLoading = cows.isNotEmpty(),
                    selectedCowId = null, selectedCorralId = null, lactations = emptyList())
                if (ranchId != null) {
                    // Limitar las solicitudes evita saturar el backend si el rancho tiene muchas vacas.
                    val gate = Semaphore(4)
                    coroutineScope {
                        cows.map { cow -> async {
                            gate.withPermit {
                                val records = try { repository.assessments(ranchId, cow.id) }
                                catch (cancelled: CancellationException) { throw cancelled }
                                catch (_: Exception) {
                                    state.value = state.value.copy(
                                        assessmentFailedIds = state.value.assessmentFailedIds + cow.id)
                                    null
                                }
                                if (records != null) state.value = state.value.copy(
                                    assessments = state.value.assessments + (cow.id to records))
                            }
                        } }.awaitAll()
                    }
                }
                state.value = state.value.copy(assessmentsLoading = false)
            } catch (cancelled: CancellationException) {
                throw cancelled
            } catch (error: Exception) {
                state.value = state.value.copy(loading = false, assessmentsLoading = false,
                    error = error.messageForCows())
            }
        }
    }

    fun selectRanch(id: String) {
        if (id == state.value.selectedRanchId) return
        prefs.selectedRanchId = id
        state.value = state.value.copy(selectedRanchId = id, selectedCowId = null,
            cows = emptyList(), archivedCows = emptyList(), assessments = emptyMap())
        refresh()
    }

    fun setQuery(query: String) { state.value = state.value.copy(query = query, visibleCount = 5) }
    fun setFilter(filter: CowsFilter) {
        state.value = state.value.copy(filter = filter, selectedCorralId = null, visibleCount = 5)
    }
    fun selectCorral(id: String?) {
        state.value = state.value.copy(selectedCorralId = id, filter = CowsFilter.ALL, visibleCount = 5)
    }
    fun setSort(sort: CowsSort) { state.value = state.value.copy(sort = sort, visibleCount = 5) }
    fun showMore() { state.value = state.value.copy(visibleCount = state.value.visibleCount + 5) }
    fun clearCowFormError() { state.value = state.value.copy(cowFormError = null,
        createdCowId = null, updatedCowId = null, corralError = null, newCorralId = null) }

    fun selectCow(id: String) {
        val ranchId = state.value.selectedRanchId ?: return
        if ((state.value.cows + state.value.archivedCows).none { it.id == id }) return
        detailJob?.cancel()
        detailJob = viewModelScope.launch {
            state.value = state.value.copy(selectedCowId = id, detailLoading = true, lactations = emptyList())
            try {
                val assessments = repository.assessments(ranchId, id)
                val lactations = repository.lactations(ranchId, id)
                if (state.value.selectedCowId == id) {
                    state.value = state.value.copy(detailLoading = false, lactations = lactations,
                        assessments = state.value.assessments + (id to assessments))
                }
            } catch (cancelled: CancellationException) { throw cancelled }
            catch (_: Exception) { state.value = state.value.copy(detailLoading = false) }
        }
    }

    fun closeCow() {
        detailJob?.cancel()
        state.value = state.value.copy(selectedCowId = null, detailLoading = false)
    }

    fun createCorral(name: String) {
        val ranchId = state.value.selectedRanchId ?: return
        val clean = name.trim()
        if (clean.isEmpty() || state.value.creatingCorral) return
        viewModelScope.launch {
            state.value = state.value.copy(creatingCorral = true, corralError = null)
            try {
                val corral = ranchRepository.createCorral(ranchId, clean)
                state.value = state.value.copy(creatingCorral = false, newCorralId = corral.id,
                    corrals = (state.value.corrals + corral).sortedBy { it.name.lowercase() })
            } catch (cancelled: CancellationException) { throw cancelled }
            catch (error: Exception) {
                state.value = state.value.copy(creatingCorral = false, corralError =
                    if (error is HttpException && error.code() == 409) "Ya hay un corral con ese nombre."
                    else error.messageForCows())
            }
        }
    }

    fun createCow(data: CowFormData) {
        val ranchId = state.value.selectedRanchId ?: return
        if (state.value.savingCow) return
        val clean = data.copy(name = data.name?.trim()?.takeIf(String::isNotEmpty),
            earTag = data.earTag.trim(), notes = data.notes?.trim()?.takeIf(String::isNotEmpty))
        if (clean.earTag.isBlank() || clean.earTag.length > 100 ||
            (clean.name?.length ?: 0) > 120 || (clean.notes?.length ?: 0) > 2000 ||
            clean.weightKg?.let { !it.isFinite() || it <= 0.0 } == true ||
            (clean.weightMeasuredOn != null && clean.weightKg == null)) {
            state.value = state.value.copy(cowFormError = "Revisa el arete, peso y fechas.")
            return
        }
        viewModelScope.launch {
            state.value = state.value.copy(savingCow = true, cowFormError = null)
            try {
                val cow = repository.createCow(ranchId, clean)
                if (state.value.selectedRanchId == ranchId) {
                    val corralName = state.value.corrals.firstOrNull { it.id == cow.corralId }?.name
                    state.value = state.value.copy(savingCow = false,
                        cows = state.value.cows + cow.copy(corralName = corralName),
                        createdCowId = cow.id, filter = CowsFilter.ALL)
                }
            } catch (cancelled: CancellationException) { throw cancelled }
            catch (error: Exception) {
                state.value = state.value.copy(savingCow = false, cowFormError = error.messageForCows())
            }
        }
    }

    fun updateCow(data: CowFormData) {
        val ranchId = state.value.selectedRanchId ?: return
        val original = state.value.selectedCow ?: return
        if (state.value.savingCow) return
        val clean = data.copy(name = data.name?.trim()?.takeIf(String::isNotEmpty),
            earTag = data.earTag.trim(), notes = data.notes?.trim()?.takeIf(String::isNotEmpty))
        if (clean.earTag.isBlank() || clean.earTag.length > 100 ||
            (clean.name?.length ?: 0) > 120 || (clean.notes?.length ?: 0) > 2000 ||
            clean.weightKg?.let { !it.isFinite() || it <= 0.0 } == true ||
            (clean.weightMeasuredOn != null && clean.weightKg == null)) {
            state.value = state.value.copy(cowFormError = "Revisa el arete, peso y fechas.")
            return
        }
        viewModelScope.launch {
            state.value = state.value.copy(savingCow = true, cowFormError = null)
            try {
                val updated = repository.updateCow(ranchId, original, clean)
                if (state.value.selectedRanchId == ranchId) state.value = state.value.copy(
                    savingCow = false, updatedCowId = updated.id,
                    cows = state.value.cows.map { if (it.id == updated.id) updated else it },
                    archivedCows = state.value.archivedCows.map {
                        if (it.id == updated.id) updated else it
                    })
            } catch (cancelled: CancellationException) { throw cancelled }
            catch (error: Exception) {
                state.value = state.value.copy(savingCow = false,
                    cowFormError = error.messageForCows())
            }
        }
    }

    private fun Exception.messageForCows(): String = when (this) {
        is HttpException -> when (code()) {
            409 -> "Este arete ya existe en el rancho. Usa otro número."
            400 -> "Revisa el peso y las fechas. No pueden ser futuros."
            401, 403 -> "Tu sesión no está disponible. Inicia sesión de nuevo."
            else -> "No se pudo completar la solicitud (${code()})."
        }
        is IOException -> "No hay conexión con el servidor. Revisa tu red."
        else -> "No se pudo completar la solicitud. Intenta de nuevo."
    }
}
