package com.example.vacones.presentation.viewmodel

import com.example.vacones.data.local.AppPreferences
import android.app.Application
import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.vacones.Domain.HistoryEntryDomain
import com.example.vacones.Domain.RanchDomain
import com.example.vacones.data.repository.HistoryRepository
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch
import retrofit2.HttpException
import java.io.IOException
import java.time.ZoneId
import java.time.ZonedDateTime
import java.time.format.DateTimeFormatter
import java.time.DayOfWeek
import java.time.temporal.TemporalAdjusters
import java.util.Locale

enum class HistoryFilter { ALL, THIS_WEEK, ATTENTION }

data class HistoryUiState(
    val loading: Boolean = true,
    val ranches: List<RanchDomain> = emptyList(),
    val selectedRanchId: String? = null,
    val entries: List<HistoryEntryDomain> = emptyList(),
    val photoRevision: Int = 0,
    val query: String = "",
    val filter: HistoryFilter = HistoryFilter.ALL,
    val error: String? = null
) {
    val selectedRanch: RanchDomain? get() = ranches.firstOrNull { it.id == selectedRanchId }
    val zone: ZoneId get() = runCatching { ZoneId.of(selectedRanch?.timezone ?: "UTC") }.getOrDefault(ZoneId.of("UTC"))
    val thisMonthCount: Int get() {
        val now = ZonedDateTime.now(zone)
        return entries.count {
            val date = it.createdAt.atZone(zone)
            date.year == now.year && date.month == now.month
        }
    }
    val visibleEntries: List<HistoryEntryDomain> get() {
        val search = query.trim()
        val today = ZonedDateTime.now(zone).toLocalDate()
        val weekStart = today.with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY))
        val dateFormat = DateTimeFormatter.ofPattern("d MMMM yyyy", Locale.forLanguageTag("es-MX"))
        return entries.filter { entry ->
            val date = entry.createdAt.atZone(zone).toLocalDate()
            val matchesFilter = when (filter) {
                HistoryFilter.ALL -> true
                HistoryFilter.THIS_WEEK -> !date.isBefore(weekStart) && !date.isAfter(today)
                HistoryFilter.ATTENTION -> entry.needsAttention
            }
            val matchesSearch = search.isBlank() || listOf(
                entry.cowName, entry.earTag, date.toString(), date.format(dateFormat), entry.corralName.orEmpty()
            ).any { it.contains(search, ignoreCase = true) }
            matchesFilter && matchesSearch
        }
    }
}

class HistoryViewModel(application: Application) : AndroidViewModel(application) {
    private val repository = HistoryRepository(application)
    private var loadJob: Job? = null
    var state = mutableStateOf(HistoryUiState())
        private set

    init { refresh() }

    fun refresh() {
        loadJob?.cancel()
        loadJob = viewModelScope.launch {
            state.value = state.value.copy(loading = true, error = null,
                photoRevision = state.value.photoRevision + 1)
            try {
                val ranches = repository.ranches()
                val selected = AppPreferences(getApplication()).pickRanch(state.value.selectedRanchId, ranches.map { it.id })
                state.value = state.value.copy(ranches = ranches, selectedRanchId = selected)
                val entries = selected?.let { repository.analyses(it) }.orEmpty()
                state.value = state.value.copy(loading = false, entries = entries)
            } catch (cancelled: CancellationException) {
                throw cancelled
            } catch (error: Exception) {
                state.value = state.value.copy(loading = false, error = error.messageForHistory())
            }
        }
    }

    fun selectRanch(ranchId: String) {
        if (ranchId == state.value.selectedRanchId || state.value.ranches.none { it.id == ranchId }) return
        AppPreferences(getApplication()).selectedRanchId = ranchId
        state.value = state.value.copy(selectedRanchId = ranchId, entries = emptyList())
        refresh()
    }

    fun setQuery(value: String) { state.value = state.value.copy(query = value) }
    fun setFilter(value: HistoryFilter) { state.value = state.value.copy(filter = value) }

    private fun Exception.messageForHistory(): String = when (this) {
        is HttpException -> if (code() == 401 || code() == 403) {
            "Tu sesión ya no está disponible. Vuelve a iniciar sesión."
        } else {
            "No se pudo cargar el historial del rancho (${code()})."
        }
        is IOException -> "No se pudo conectar con el servidor. Revisa tu conexión."
        else -> "No se pudo cargar el historial del rancho."
    }
}
