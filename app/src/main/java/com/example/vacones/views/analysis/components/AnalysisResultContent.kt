package com.example.vacones.views.analysis.components

import android.graphics.BitmapFactory
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.CameraAlt
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.Save
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.vacones.presentation.viewmodel.AnalysisUiState
import com.example.vacones.ui.theme.Forest
import com.example.vacones.ui.theme.Ink
import com.example.vacones.ui.theme.Muted
import java.util.Locale

private val edge = Color(0xFFDDE6DF)
private val warning = Color(0xFFB66528)
private val danger = Color(0xFFB64242)

@Composable
fun AnalysisResultContent(state: AnalysisUiState, onSave: (String) -> Unit, onNewAnalysis: () -> Unit) {
    val prediction = state.prediction ?: return
    var notes by remember(prediction.analysisId) { mutableStateOf("") }
    val imageFile = state.photos.firstOrNull()
    val preview = remember(imageFile) {
        imageFile?.let { BitmapFactory.decodeFile(it.absolutePath,
            BitmapFactory.Options().apply { inSampleSize = 4 }) }
    }
    // Mismo criterio que la lista de vacas y el historial: 2.75 o menos es una vaca flaca.
    val thin = prediction.bcs != null && (prediction.alertThin == true || prediction.bcs <= 2.75)
    val conditionLabel = when {
        prediction.bcs == null -> "No evaluable"
        thin -> "Posible vaca flaca"
        prediction.bcs >= 3.75 -> "Condición alta"
        else -> "En rango"
    }
    val conditionColor = when {
        prediction.bcs == null -> Muted
        thin -> danger
        prediction.bcs >= 3.75 -> warning
        else -> Forest
    }

    Column(Modifier.fillMaxWidth().padding(horizontal = 13.dp)) {
        Text("Diagnóstico Corporal IA", color = Ink, fontWeight = FontWeight.Bold, fontSize = 18.sp)
        Text("Resultado del análisis · ${prediction.analysisId.take(8)}", color = Muted, fontSize = 11.sp)
        Spacer(Modifier.height(11.dp))

        Box(Modifier.fillMaxWidth().height(335.dp).clip(RoundedCornerShape(12.dp))
            .background(Color(0xFF26332B)), contentAlignment = Alignment.Center) {
            if (preview != null) {
                Image(preview.asImageBitmap(), "Fotografía analizada de la vaca",
                    Modifier.fillMaxSize(), contentScale = ContentScale.Crop)
            } else {
                Text("Fotografía del análisis", color = Color.White, fontSize = 13.sp)
            }
            CameraGuidesOverlay()
            Row(Modifier.align(Alignment.TopStart).padding(11.dp)
                .background(Color(0xCC174F30), RoundedCornerShape(20.dp))
                .padding(horizontal = 9.dp, vertical = 5.dp), verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Outlined.CameraAlt, null, tint = Color.White, modifier = Modifier.size(13.dp))
                Text(" Fotografía analizada", color = Color.White, fontSize = 10.sp)
            }
        }

        Spacer(Modifier.height(8.dp))
        Row(Modifier.fillMaxWidth().background(Color.White, RoundedCornerShape(11.dp))
            .border(1.dp, edge, RoundedCornerShape(11.dp)).padding(11.dp),
            verticalAlignment = Alignment.CenterVertically) {
            Icon(Icons.Outlined.CheckCircle, null, tint = Forest, modifier = Modifier.size(20.dp))
            Column(Modifier.weight(1f).padding(start = 7.dp)) {
                Text(if (prediction.bcs == null) "No se obtuvo una puntuación" else "Análisis completado",
                    color = if (prediction.bcs == null) warning else Forest,
                    fontWeight = FontWeight.Bold, fontSize = 11.sp)
                Text("DINOv2 + Ridge · ${prediction.usedPhotos} de 3 fotos utilizadas",
                    color = Muted, fontSize = 10.sp)
            }
            Text(if (prediction.bcs == null) "Revisar fotos" else if (prediction.rejectedPhotos == 0) "Procesado" else "${prediction.rejectedPhotos} omitidas",
                color = if (prediction.bcs == null) warning else Forest, fontSize = 10.sp,
                modifier = Modifier.background(if (prediction.bcs == null) Color(0xFFFFF0D8) else Color(0xFFDBF7E7), RoundedCornerShape(20.dp))
                    .padding(horizontal = 8.dp, vertical = 4.dp))
        }

        Spacer(Modifier.height(10.dp))
        Column(Modifier.fillMaxWidth().background(Color.White, RoundedCornerShape(12.dp))
            .border(1.dp, edge, RoundedCornerShape(12.dp)).padding(14.dp)) {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically) {
                Text("Puntuación de Condición\nCorporal (BCS)", color = Ink, fontSize = 11.sp)
                Text("● $conditionLabel", color = conditionColor, fontSize = 10.sp,
                    fontWeight = FontWeight.SemiBold,
                    modifier = Modifier.background(conditionColor.copy(alpha = 0.10f),
                        RoundedCornerShape(20.dp)).padding(horizontal = 8.dp, vertical = 5.dp))
            }
            Spacer(Modifier.height(5.dp))
            Row(verticalAlignment = Alignment.Bottom) {
                Text(prediction.bcs?.let { String.format(Locale.US, "%.2f", it) } ?: "Sin puntuación",
                    color = conditionColor, fontWeight = FontWeight.Bold,
                    fontSize = if (prediction.bcs == null) 21.sp else 34.sp)
                if (prediction.bcs != null) {
                    Text(" / 5.0", color = Muted, fontSize = 15.sp,
                        modifier = Modifier.padding(bottom = 5.dp))
                }
            }
            Text(
                if (prediction.bcs == null) prediction.message ?: "Las fotos no permitieron calcular el BCS."
                else "Valor probable entre ${String.format(Locale.US, "%.2f", prediction.bcs - 0.25)} y " +
                    "${String.format(Locale.US, "%.2f", prediction.bcs + 0.25)}. El modelo se equivoca en promedio 0.20 puntos.",
                color = Muted, fontSize = 11.sp
            )
            if (thin) {
                Spacer(Modifier.height(10.dp))
                Text("Esta vaca podría estar flaca. Revisa su alimentación y confirma con el veterinario.",
                    color = danger, fontSize = 11.sp, fontWeight = FontWeight.SemiBold,
                    modifier = Modifier.fillMaxWidth().background(danger.copy(alpha = 0.08f), RoundedCornerShape(9.dp))
                        .padding(10.dp))
            }
            Spacer(Modifier.height(15.dp))
            Text("Escala de condición corporal", color = Ink, fontSize = 10.sp)
            Spacer(Modifier.height(6.dp))
            BcsScale(prediction.bcs)
            Spacer(Modifier.height(7.dp))
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Text("1.0\nMuy baja", color = Muted, fontSize = 9.sp)
                Text("2.0\nBaja", color = Muted, fontSize = 9.sp)
                Text("3.0\nModerada", color = Forest, fontSize = 9.sp)
                Text("4.0\nAlta", color = Muted, fontSize = 9.sp)
                Text("5.0\nMuy alta", color = Muted, fontSize = 9.sp)
            }
        }

        Spacer(Modifier.height(10.dp))
        CowResultCard(state)
        if (prediction.bcs != null && !state.saved) {
            Spacer(Modifier.height(10.dp))
            OutlinedTextField(notes, { notes = it.take(2000) },
                label = { Text("Notas para la ficha (opcional)") },
                modifier = Modifier.fillMaxWidth(), maxLines = 3)
        }

        Spacer(Modifier.height(14.dp))
        if (prediction.bcs != null) {
            Button(onClick = { onSave(notes) }, enabled = !state.submitting && !state.saved,
                colors = ButtonDefaults.buttonColors(containerColor = Forest),
                modifier = Modifier.fillMaxWidth()) {
                Icon(Icons.Outlined.Save, null, modifier = Modifier.size(17.dp))
                Text(when {
                    state.saved -> " Guardado en Ficha de Ganado"
                    state.submitting -> " Guardando en la ficha…"
                    else -> " Guardar en Ficha de Ganado"
                })
            }
        }
        OutlinedButton(onClick = onNewAnalysis, enabled = !state.submitting,
            modifier = Modifier.fillMaxWidth()) {
            Icon(Icons.Outlined.CameraAlt, null, tint = Forest, modifier = Modifier.size(17.dp))
            Text(" Realizar Nuevo Análisis", color = Forest)
        }
    }
}

@Composable
private fun BcsScale(bcs: Double?) {
    BoxWithConstraints(Modifier.fillMaxWidth().height(20.dp)) {
        Row(Modifier.fillMaxWidth().height(11.dp).align(Alignment.Center),
            horizontalArrangement = Arrangement.spacedBy(3.dp)) {
            listOf(danger, Color(0xFFF1BC4D), Forest, Color(0xFFF1BC4D), danger).forEach { band ->
                Box(Modifier.weight(1f).height(11.dp).background(band, RoundedCornerShape(3.dp)))
            }
        }
        if (bcs != null) {
            val ratio = ((bcs - 1.0) / 4.0).coerceIn(0.0, 1.0).toFloat()
            Box(Modifier.offset(x = (maxWidth - 10.dp) * ratio).size(10.dp)
                .align(Alignment.CenterStart).background(Ink, CircleShape)
                .border(2.dp, Color.White, CircleShape))
        }
    }
}
