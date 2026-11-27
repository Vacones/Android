package com.example.vacones.presentation.viewmodel

import android.app.Application
import android.net.Uri
import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.vacones.Domain.CowDomain
import com.example.vacones.Domain.CowFormData
import com.example.vacones.Domain.CorralDomain
import com.example.vacones.Domain.PredictionDomain
import com.example.vacones.Domain.RanchDomain
import com.example.vacones.data.local.AppPreferences
import com.example.vacones.data.repository.AnalysisRepository
import com.example.vacones.data.repository.RanchRepository
import com.example.vacones.data.repository.CowPhotoRepository
import com.example.vacones.service.AnalysisPhotoStore
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import retrofit2.HttpException
import java.io.File
import java.io.IOException
import java.util.UUID
import java.util.Calendar
import java.util.GregorianCalendar
import java.util.TimeZone

enum class AnalysisSource { CAMERA, GALLERY }
enum class AnalysisStage { PREPARING, UPLOADING, PREDICTING, SAVING }

data class AnalysisUiState(
    val loading: Boolean = true,
    val ranches: List<RanchDomain> = emptyList(),
    val selectedRanchId: String? = null,
    val cows: List<CowDomain> = emptyList(),
    val corrals: List<CorralDomain> = emptyList(),
    val selectedCowId: String? = null,
    val creatingCow: Boolean = false,
    val cowFormError: String? = null,
    val createdCowId: String? = null,
    val source: AnalysisSource = AnalysisSource.CAMERA,
    val photos: List<File> = emptyList(),
    val processingPhoto: Boolean = false,
    val submitting: Boolean = false,
    val stage: AnalysisStage? = null,
    val prediction: PredictionDomain? = null,
    val lactationDays: Int? = null,
    val lactationLoading: Boolean = false,
    val lactationMessage: String? = null,
    val saved: Boolean = false,
    val showSaveConfirmation: Boolean = false,
    val creatingCorral: Boolean = false,
    val corralError: String? = null,
    val newCorralId: String? = null,
    val error: String? = null
) {
    val selectedRanch: RanchDomain? get() = ranches.firstOrNull { it.id == selectedRanchId }
    val selectedCow: CowDomain? get() = cows.firstOrNull { it.id == selectedCowId }
    val canPredict: Boolean get() = selectedRanch != null && selectedCow != null && photos.size == 3 && !submitting
    val missingRequirement: String? get() = when {
        selectedRanch == null -> "Selecciona un rancho para continuar."
        selectedCow == null -> "Selecciona la vaca que aparece en las fotos."
        photos.size < 3 -> "Faltan ${3 - photos.size} ${if (photos.size == 2) "foto" else "fotos"} de la misma vaca."
        else -> null
    }
}

class AnalysisViewModel(application: Application) : AndroidViewModel(application) {
    private val repository = AnalysisRepository(application)
    private val photoStore = AnalysisPhotoStore(application)
    private val ranchRepository = RanchRepository(application)
    private val prefs = AppPreferences(application)
    private var loadJob: Job? = null
    private var pendingCowId: String? = null
    var state = mutableStateOf(AnalysisUiState())
        private set

    private var shownOnce = false

    init { refresh() }

    /** Recarga vacas y corrales al volver a la pestaña, sin tocar fotos ni un análisis en curso. */
    fun onShown() {
        if (!shownOnce) { shownOnce = true; return }
        val current = state.value
        if (!current.loading && !current.submitting && current.prediction == null && pendingCowId == null) refresh()
    }

    fun refresh() {
        loadJob?.cancel()
        loadJob = viewModelScope.launch {
            state.value = state.value.copy(loading = true, error = null)
            try {
                val ranches = repository.ranches()
                val ranchId = prefs.pickRanch(state.value.selectedRanchId, ranches.map { it.id })
                val cows = ranchId?.let { repository.cows(it) }.orEmpty()
                val corrals = ranchId?.let { repository.corrals(it) }.orEmpty()
                val cowId = (pendingCowId ?: state.value.selectedCowId)
                    ?.takeIf { id -> cows.any { it.id == id } }
                pendingCowId = null
                state.value = state.value.copy(
                    loading = false, ranches = ranches, selectedRanchId = ranchId,
                    cows = cows, corrals = corrals, selectedCowId = cowId
                )
            } catch (cancelled: CancellationException) {
                throw cancelled
            } catch (error: Exception) {
                state.value = state.value.copy(loading = false, error = error.messageForAnalysis())
            }
        }
    }

    fun selectRanch(id: String) {
        if (state.value.submitting || id == state.value.selectedRanchId) return
        prefs.selectedRanchId = id
        pendingCowId = null
        discardPhotos()
        state.value = state.value.copy(selectedRanchId = id, selectedCowId = null,
            cows = emptyList(), corrals = emptyList(), prediction = null, saved = false,
            lactationDays = null, lactationLoading = false, lactationMessage = null)
        refresh()
    }

    fun prepareForCow(ranchId: String, cowId: String) {
        if (state.value.submitting) return
        discardPhotos()
        pendingCowId = cowId
        state.value = state.value.copy(selectedRanchId = ranchId, selectedCowId = null,
            prediction = null, saved = false, error = null, lactationDays = null,
            lactationMessage = null)
        refresh()
    }

    fun selectCow(id: String) {
        if (!state.value.submitting && state.value.cows.any { it.id == id }) {
            state.value = state.value.copy(selectedCowId = id, error = null,
                lactationDays = null, lactationLoading = false, lactationMessage = null)
        }
    }

    fun clearCowFormError() {
        state.value = state.value.copy(cowFormError = null, corralError = null, newCorralId = null)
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
                state.value = state.value.copy(creatingCorral = false, corralError = when {
                    error is HttpException && error.code() == 409 -> "Ya hay un corral con ese nombre."
                    error is IOException -> "No hay conexión con el servidor."
                    else -> "No se pudo crear el corral."
                })
            }
        }
    }

    fun createCow(data: CowFormData) {
        val ranchId = state.value.selectedRanchId ?: return
        val cleanTag = data.earTag.trim()
        if (cleanTag.isEmpty() || cleanTag.length > 100 || (data.name?.length ?: 0) > 120 ||
            (data.notes?.length ?: 0) > 2000 ||
            data.weightKg?.let { !it.isFinite() || it <= 0.0 } == true ||
            (data.weightMeasuredOn != null && data.weightKg == null)) {
            state.value = state.value.copy(cowFormError = "Revisa el arete, peso y fechas.")
            return
        }
        if (state.value.creatingCow) return
        viewModelScope.launch {
            state.value = state.value.copy(creatingCow = true, cowFormError = null)
            try {
                val cow = repository.createCow(ranchId, data.copy(
                    name = data.name?.trim()?.takeIf(String::isNotEmpty), earTag = cleanTag,
                    notes = data.notes?.trim()?.takeIf(String::isNotEmpty)))
                val corralName = state.value.corrals.firstOrNull { it.id == cow.corralId }?.name
                state.value = state.value.copy(creatingCow = false,
                    cows = state.value.cows + cow.copy(corralName = corralName),
                    selectedCowId = cow.id, createdCowId = cow.id,
                    lactationDays = null, lactationMessage = null)
            } catch (cancelled: CancellationException) {
                throw cancelled
            } catch (error: Exception) {
                state.value = state.value.copy(creatingCow = false, cowFormError = error.messageForAnalysis())
            }
        }
    }

    fun selectSource(source: AnalysisSource) {
        if (state.value.submitting || state.value.processingPhoto || state.value.source == source) return
        discardPhotos()
        state.value = state.value.copy(source = source, prediction = null, saved = false, error = null)
    }

    fun newCameraFile(): File = photoStore.newCameraFile()

    fun addCameraPhoto(file: File) {
        if (state.value.source != AnalysisSource.CAMERA || state.value.photos.size >= 3 ||
            state.value.processingPhoto || file.length() == 0L) {
            file.delete()
            state.value = state.value.copy(error = "La captura no se guardó. Intenta de nuevo.")
            return
        }
        state.value = state.value.copy(processingPhoto = true, error = null)
        viewModelScope.launch {
            try {
                val upright = withContext(Dispatchers.IO) { photoStore.normalizeCameraPhoto(file) }
                if (state.value.source != AnalysisSource.CAMERA || state.value.photos.size >= 3) {
                    upright.delete()
                    state.value = state.value.copy(processingPhoto = false)
                } else {
                    state.value = state.value.copy(photos = state.value.photos + upright,
                        processingPhoto = false, error = null)
                }
            } catch (cancelled: CancellationException) {
                file.delete()
                throw cancelled
            } catch (_: Exception) {
                file.delete()
                state.value = state.value.copy(processingPhoto = false,
                    error = "No se pudo preparar la foto. Intenta capturarla de nuevo.")
            }
        }
    }

    fun addGalleryPhotos(uris: List<Uri>) {
        if (state.value.source != AnalysisSource.GALLERY || state.value.submitting) return
        viewModelScope.launch {
            try {
                val remaining = 3 - state.value.photos.size
                if (remaining == 0) return@launch
                val files = withContext(Dispatchers.IO) {
                    val converted = mutableListOf<File>()
                    try {
                        uris.take(remaining).forEach { converted += photoStore.fromGallery(it) }
                        converted.toList()
                    } catch (error: Exception) {
                        converted.forEach(File::delete)
                        throw error
                    }
                }
                if (state.value.source == AnalysisSource.GALLERY &&
                    state.value.photos.size + files.size <= 3) {
                    state.value = state.value.copy(photos = state.value.photos + files, error = null)
                } else {
                    files.forEach(File::delete)
                }
            } catch (cancelled: CancellationException) {
                throw cancelled
            } catch (_: Exception) {
                state.value = state.value.copy(error = "No se pudo convertir una foto a JPEG. Elige otra imagen.")
            }
        }
    }

    fun removePhoto(index: Int) {
        if (state.value.submitting || state.value.processingPhoto || index !in state.value.photos.indices) return
        state.value.photos[index].delete()
        state.value = state.value.copy(photos = state.value.photos.filterIndexed { i, _ -> i != index })
    }

    fun showError(message: String) { state.value = state.value.copy(error = message) }

    fun predict() {
        val snapshot = state.value
        if (snapshot.submitting) return
        if (!snapshot.canPredict) {
            state.value = snapshot.copy(error = snapshot.missingRequirement ?: "Revisa las fotos antes de analizar.")
            return
        }
        val ranchId = snapshot.selectedRanchId ?: return
        val cowId = snapshot.selectedCowId ?: return
        viewModelScope.launch {
            state.value = state.value.copy(submitting = true, stage = AnalysisStage.PREPARING, error = null)
            try {
                val analysisId = repository.create(ranchId, cowId,
                    if (snapshot.source == AnalysisSource.CAMERA) "camera" else "gallery", UUID.randomUUID().toString())
                state.value = state.value.copy(stage = AnalysisStage.UPLOADING)
                repository.upload(ranchId, analysisId, snapshot.photos)
                CowPhotoRepository.invalidateCow(ranchId, cowId)
                state.value = state.value.copy(stage = AnalysisStage.PREDICTING)
                val prediction = repository.predict(ranchId, analysisId)
                state.value = state.value.copy(submitting = false, stage = null, prediction = prediction,
                    lactationDays = null, lactationLoading = true, lactationMessage = null)
                loadLactation(ranchId, cowId)
            } catch (cancelled: CancellationException) {
                throw cancelled
            } catch (error: Exception) {
                state.value = state.value.copy(submitting = false, stage = null, error = error.messageForAnalysis())
            }
        }
    }

    fun save(notes: String) {
        val snapshot = state.value
        val ranchId = snapshot.selectedRanchId ?: return
        val result = snapshot.prediction ?: return
        if (result.bcs == null || snapshot.submitting || snapshot.saved) return
        viewModelScope.launch {
            state.value = state.value.copy(submitting = true, stage = AnalysisStage.SAVING, error = null)
            try {
                repository.confirm(ranchId, result.analysisId, notes.trim().takeIf { it.isNotEmpty() })
                state.value = state.value.copy(submitting = false, stage = null, saved = true,
                    showSaveConfirmation = true)
            } catch (cancelled: CancellationException) {
                throw cancelled
            } catch (error: Exception) {
                state.value = state.value.copy(submitting = false, stage = null, error = error.messageForAnalysis())
            }
        }
    }

    fun dismissSaveConfirmation() {
        state.value = state.value.copy(showSaveConfirmation = false)
    }

    fun newAnalysis() {
        if (state.value.submitting) return
        discardPhotos()
        state.value = state.value.copy(prediction = null, saved = false,
            showSaveConfirmation = false, error = null,
            lactationDays = null, lactationLoading = false, lactationMessage = null)
        refresh()
    }

    private fun loadLactation(ranchId: String, cowId: String) {
        viewModelScope.launch {
            try {
                val active = repository.lactations(ranchId, cowId).firstOrNull { it.endedOn == null }
                if (state.value.selectedRanchId != ranchId || state.value.selectedCowId != cowId) return@launch
                val days = active?.calvingDate?.let { daysSinceCalving(it, state.value.selectedRanch?.timezone) }
                state.value = state.value.copy(lactationDays = days, lactationLoading = false,
                    lactationMessage = when {
                        active == null -> "Sin lactancia activa registrada"
                        days == null -> "Fecha de parto no disponible"
                        else -> null
                    })
            } catch (cancelled: CancellationException) {
                throw cancelled
            } catch (_: Exception) {
                if (state.value.selectedRanchId == ranchId && state.value.selectedCowId == cowId) {
                    state.value = state.value.copy(lactationLoading = false,
                        lactationMessage = "No se pudo consultar la lactancia")
                }
            }
        }
    }

    private fun daysSinceCalving(calvingDate: String, ranchTimezone: String?): Int? = runCatching {
        val parts = calvingDate.take(10).split('-').map(String::toInt)
        require(parts.size == 3)
        val start = GregorianCalendar(TimeZone.getTimeZone("UTC")).apply {
            isLenient = false
            clear()
            set(parts[0], parts[1] - 1, parts[2])
        }
        val today = Calendar.getInstance(TimeZone.getTimeZone(ranchTimezone ?: "UTC"))
        val end = GregorianCalendar(TimeZone.getTimeZone("UTC")).apply {
            clear()
            set(today.get(Calendar.YEAR), today.get(Calendar.MONTH), today.get(Calendar.DAY_OF_MONTH))
        }
        ((end.timeInMillis - start.timeInMillis) / 86_400_000L).toInt().takeIf { it >= 0 }
    }.getOrNull()

    private fun discardPhotos() {
        state.value.photos.forEach(File::delete)
        state.value = state.value.copy(photos = emptyList())
    }

    override fun onCleared() {
        discardPhotos()
        super.onCleared()
    }

    private fun Exception.messageForAnalysis(): String = when (this) {
        is HttpException -> when (code()) {
            401, 403 -> "Tu sesión ya no está disponible. Vuelve a iniciar sesión."
            502, 503, 504 -> "El servicio de predicción no respondió. Conservamos las fotos; puedes reintentar."
            else -> "El servidor rechazó la solicitud (${code()}). Revisa la vaca y las fotos."
        }
        is IOException -> "No se pudo conectar con el servidor. Conservamos las fotos para reintentar."
        else -> message ?: "No se pudo completar el análisis."
    }
}
