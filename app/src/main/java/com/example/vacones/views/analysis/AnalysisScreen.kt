package com.example.vacones.views.analysis

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material.icons.outlined.LocalOffer
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.vacones.presentation.viewmodel.AnalysisSource
import com.example.vacones.presentation.viewmodel.AnalysisUiState
import com.example.vacones.Domain.CowFormData
import com.example.vacones.ui.theme.Forest
import com.example.vacones.ui.theme.Ink
import com.example.vacones.ui.theme.Muted
import com.example.vacones.views.analysis.components.AnalysisResultContent
import com.example.vacones.views.analysis.components.AnalysisProgressContent
import com.example.vacones.views.analysis.components.CameraCaptureCard
import com.example.vacones.views.analysis.components.PhotoReviewStrip
import com.example.vacones.views.cows.components.CowFormSheet
import com.example.vacones.views.settings.components.CaptureGuideDialog
import java.io.File
import android.net.Uri

@Composable
fun AnalysisScreen(
    state: AnalysisUiState,
    onHome: () -> Unit,
    onRefresh: () -> Unit,
    onSelectRanch: (String) -> Unit,
    onSelectCow: (String) -> Unit,
    onCreateCow: (CowFormData) -> Unit,
    onClearCowFormError: () -> Unit,
    onSourceChange: (AnalysisSource) -> Unit,
    newCameraFile: () -> File,
    onCaptured: (File) -> Unit,
    onGallerySelected: (List<Uri>) -> Unit,
    onRemovePhoto: (Int) -> Unit,
    onError: (String) -> Unit,
    onPredict: () -> Unit,
    onSave: (String) -> Unit,
    onDismissSaveConfirmation: () -> Unit,
    onNewAnalysis: () -> Unit,
    onCreateCorral: (String) -> Unit,
    captureGuideOpen: Boolean,
    onOpenCaptureGuide: () -> Unit,
    onCloseCaptureGuide: () -> Unit
) {
    var cowMenuOpen by remember { mutableStateOf(false) }
    var ranchMenuOpen by remember { mutableStateOf(false) }
    var createCowOpen by remember { mutableStateOf(false) }
    val scrollState = rememberLazyListState()
    LaunchedEffect(state.prediction?.analysisId) {
        if (state.prediction != null) scrollState.scrollToItem(0, 0)
    }
    LaunchedEffect(state.createdCowId) {
        if (state.createdCowId != null) createCowOpen = false
    }
    Column(Modifier.fillMaxSize().background(Color(0xFFF8F9FF)).statusBarsPadding()) {
        Row(Modifier.fillMaxWidth().height(57.dp).background(Color.White).padding(horizontal = 14.dp),
            verticalAlignment = Alignment.CenterVertically) {
            Icon(Icons.AutoMirrored.Outlined.ArrowBack, contentDescription = "Volver a Inicio",
                tint = Ink, modifier = Modifier.clickable(onClick = onHome).padding(end = 9.dp))
            Column {
                Text(if (state.prediction == null) "Escanear Vaca" else "Diagnóstico Corporal IA",
                    color = Ink, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                Text("CAETEC" + (state.selectedCow?.corralName?.let { " • $it" } ?: ""),
                    color = Muted, fontSize = 10.sp)
            }
        }
        if (state.submitting && state.prediction == null) {
            AnalysisProgressContent(state)
        } else LazyColumn(Modifier.fillMaxSize(), state = scrollState,
            contentPadding = androidx.compose.foundation.layout.PaddingValues(bottom = 20.dp)) {
            item {
                if (state.error != null && (state.prediction != null || state.ranches.isEmpty())) {
                    Text(state.error, color = Color(0xFFB33F3F), fontSize = 12.sp,
                        modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 8.dp))
                    if (state.ranches.isEmpty() && !state.loading) {
                        TextButton(onClick = onRefresh, modifier = Modifier.padding(horizontal = 8.dp)) {
                            Text("Reintentar conexión", color = Forest)
                        }
                    }
                }
                if (state.prediction != null) {
                    Spacer(Modifier.height(12.dp))
                    AnalysisResultContent(state, onSave, onNewAnalysis)
                } else {
                    Column(Modifier.fillMaxWidth().padding(horizontal = 12.dp)) {
                        Spacer(Modifier.height(12.dp))
                        if (state.loading && state.ranches.isEmpty()) {
                            Box(Modifier.fillMaxWidth().height(90.dp)
                                .background(Color(0xFFEAF6ED), RoundedCornerShape(12.dp)),
                                contentAlignment = Alignment.Center) {
                                Text("Preparando tus ranchos y vacas…", color = Forest,
                                    fontWeight = FontWeight.SemiBold, fontSize = 12.sp)
                            }
                        }
                        if (state.ranches.size > 1) {
                            Box {
                                Text("Rancho: ${state.selectedRanch?.name ?: "Seleccionar"} ▾", color = Forest,
                                    fontSize = 12.sp, modifier = Modifier.clickable { ranchMenuOpen = true }
                                        .padding(vertical = 7.dp))
                                DropdownMenu(expanded = ranchMenuOpen, onDismissRequest = { ranchMenuOpen = false }) {
                                    state.ranches.forEach { ranch ->
                                        DropdownMenuItem(text = { Text(ranch.name) }, onClick = {
                                            ranchMenuOpen = false
                                            onSelectRanch(ranch.id)
                                        })
                                    }
                                }
                            }
                        }
                        Row(Modifier.fillMaxWidth().background(Color.White, RoundedCornerShape(10.dp))
                            .border(1.dp, Color(0xFFDDE6DF), RoundedCornerShape(10.dp))
                            .padding(horizontal = 10.dp, vertical = 9.dp), verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Outlined.LocalOffer, null, tint = Forest)
                            Column(Modifier.weight(1f).clickable(enabled = state.cows.isNotEmpty() && !state.submitting) {
                                cowMenuOpen = true
                            }.padding(horizontal = 8.dp)) {
                                Text("Asignar a vaca:", color = Muted, fontSize = 10.sp)
                                Text(state.selectedCow?.let { "${it.displayName} #${it.earTag}" }
                                    ?: if (state.cows.isEmpty()) "No hay vacas activas" else "Seleccionar vaca ▾",
                                    color = Ink, fontSize = 12.sp, fontWeight = FontWeight.SemiBold,
                                    maxLines = 1)
                                DropdownMenu(expanded = cowMenuOpen, onDismissRequest = { cowMenuOpen = false }) {
                                    state.cows.forEach { cow ->
                                        DropdownMenuItem(text = { Text("${cow.displayName} · ${cow.earTag}") }, onClick = {
                                            cowMenuOpen = false
                                            onSelectCow(cow.id)
                                        })
                                    }
                                }
                            }
                            Text("+ Nuevo", color = Forest, fontSize = 11.sp, fontWeight = FontWeight.Bold,
                                modifier = Modifier.background(Color(0xFFEAF5EC), RoundedCornerShape(20.dp))
                                    .clickable(enabled = !state.submitting) {
                                        onClearCowFormError()
                                        createCowOpen = true
                                    }
                                    .padding(horizontal = 9.dp, vertical = 6.dp))
                        }
                        Spacer(Modifier.height(10.dp))
                        CameraCaptureCard(
                            source = state.source,
                            photoCount = state.photos.size,
                            previewPhoto = state.photos.lastOrNull(),
                            enabled = !state.submitting && !state.processingPhoto,
                            onSourceChange = onSourceChange,
                            newCameraFile = newCameraFile,
                            onCaptured = onCaptured,
                            onGallerySelected = onGallerySelected,
                            onCaptureError = onError
                        )
                        Spacer(Modifier.height(11.dp))
                        PhotoReviewStrip(state.photos, !state.submitting && !state.processingPhoto, onRemovePhoto)
                        Spacer(Modifier.height(9.dp))
                        if (state.error != null) {
                            Text(state.error, color = Color(0xFFB33F3F), fontSize = 12.sp,
                                modifier = Modifier.fillMaxWidth().padding(bottom = 8.dp))
                        }
                        Text(if (state.processingPhoto) "Preparando la foto…" else state.missingRequirement ?: "Todo listo para analizar.",
                            color = if (state.missingRequirement == null) Forest else Muted,
                            fontSize = 11.sp, modifier = Modifier.padding(bottom = 8.dp))
                        Button(onClick = onPredict, enabled = !state.submitting && !state.processingPhoto,
                            modifier = Modifier.fillMaxWidth(),
                            colors = ButtonDefaults.buttonColors(containerColor = Forest)) {
                            Text("Analizar condición corporal")
                        }
                        RecommendationsCard(onOpenCaptureGuide)
                    }
                }
            }
        }
    }
    if (createCowOpen) {
        CowFormSheet(state.corrals, state.creatingCow, state.cowFormError,
            onDismiss = { createCowOpen = false }, onSave = onCreateCow,
            onCreateCorral = onCreateCorral, creatingCorral = state.creatingCorral,
            corralError = state.corralError, newCorralId = state.newCorralId)
    }
    if (captureGuideOpen) CaptureGuideDialog(onDismiss = onCloseCaptureGuide)
    if (state.showSaveConfirmation) AlertDialog(
        onDismissRequest = onDismissSaveConfirmation,
        icon = { Icon(Icons.Outlined.CheckCircle, null, tint = Forest) },
        title = { Text("Análisis guardado", color = Ink, fontWeight = FontWeight.Bold) },
        text = { Text("El resultado se guardó correctamente en la ficha de ${state.selectedCow?.displayName ?: "la vaca"}. Puedes consultarlo en Mi Ganado o en Historial.", color = Muted) },
        confirmButton = {
            TextButton(onClick = onDismissSaveConfirmation) { Text("Entendido", color = Forest) }
        },
        containerColor = Color.White
    )
}

@Composable
private fun RecommendationsCard(onOpenGuide: () -> Unit) {
    Column(Modifier.fillMaxWidth().padding(top = 14.dp)
        .background(Color.White, RoundedCornerShape(11.dp))
        .border(1.dp, Color(0xFFDDE6DF), RoundedCornerShape(11.dp)).padding(14.dp)) {
        Text("Recomendaciones para máxima precisión", color = Ink,
            fontWeight = FontWeight.Bold, fontSize = 12.sp)
        Spacer(Modifier.height(8.dp))
        Text("1  Encuadra la grupa completa desde atrás. Evita cortar la columna, las ancas o los isquiones.",
            color = Ink, fontSize = 11.sp)
        Spacer(Modifier.height(5.dp))
        Text("2  Busca luz uniforme; evita sombras duras, lodo y objetos que tapen al animal.",
            color = Ink, fontSize = 11.sp)
        Spacer(Modifier.height(5.dp))
        Text("3  Toma tres fotos nítidas de la misma vaca antes de analizar.",
            color = Ink, fontSize = 11.sp)
        Text("Ver la guía completa", color = Forest, fontSize = 11.sp, fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(top = 8.dp).clickable(onClick = onOpenGuide))
    }
}
