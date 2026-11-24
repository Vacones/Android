package com.example.vacones.views.analysis.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Pets
import androidx.compose.material.icons.outlined.Verified
import androidx.compose.material.icons.outlined.WaterDrop
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.vacones.presentation.viewmodel.AnalysisUiState
import com.example.vacones.ui.theme.Forest
import com.example.vacones.ui.theme.Ink
import com.example.vacones.ui.theme.Muted

@Composable
fun CowResultCard(state: AnalysisUiState) {
    val cow = state.selectedCow
    val breed = cow?.breed?.takeIf(String::isNotBlank) ?: "Holstein Friesian"
    val days = state.lactationDays
    val lactationText = when {
        state.lactationLoading -> "Consultando lactancia…"
        days == null -> state.lactationMessage ?: "Sin lactancia activa registrada"
        days <= 101 -> "Primer tercio de lactancia (Días en leche: $days)"
        days <= 203 -> "Segundo tercio de lactancia (Días en leche: $days)"
        days <= 305 -> "Tercer tercio de lactancia (Días en leche: $days)"
        else -> "Lactancia prolongada (Días en leche: $days)"
    }
    val title = cow?.let { "#${it.earTag} - ${it.name?.takeIf(String::isNotBlank) ?: "Vaca"}" }
        ?: "Ficha de la vaca"

    Column(Modifier.fillMaxWidth().background(Color.White, RoundedCornerShape(16.dp))
        .border(1.dp, Color(0xFFD9E2D8), RoundedCornerShape(16.dp))
        .padding(16.dp)) {
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            Box(Modifier.size(48.dp).background(Color(0xFF17612D), RoundedCornerShape(12.dp)),
                contentAlignment = Alignment.Center) {
                Icon(Icons.Filled.Pets, null, tint = Color.White, modifier = Modifier.size(27.dp))
            }
            Column(Modifier.weight(1f).padding(start = 12.dp, end = 7.dp)) {
                Text(title, color = Ink, fontWeight = FontWeight.Bold, fontSize = 18.sp,
                    lineHeight = 21.sp)
                Text("Identificación / arete: ${cow?.earTag.orEmpty()}", color = Color(0xFF485448),
                    fontWeight = FontWeight.SemiBold, fontSize = 11.sp, lineHeight = 14.sp)
            }
            Text("Activa", color = Ink, fontWeight = FontWeight.SemiBold, fontSize = 12.sp,
                modifier = Modifier.background(Color(0xFFE7EEFD), RoundedCornerShape(11.dp))
                    .padding(horizontal = 10.dp, vertical = 5.dp))
        }
        Spacer(Modifier.height(16.dp))
        HorizontalDivider(thickness = 1.dp, color = Color(0xFFE6ECE5))
        Spacer(Modifier.height(17.dp))
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            Column(Modifier.weight(1f)) {
                Text("Raza", color = Muted, fontSize = 12.sp)
                Spacer(Modifier.height(4.dp))
                Row(verticalAlignment = Alignment.Top) {
                    Icon(Icons.Outlined.Verified, null, tint = Forest, modifier = Modifier.size(18.dp))
                    Text(breed, color = Ink, fontWeight = FontWeight.SemiBold, fontSize = 14.sp,
                        lineHeight = 18.sp, modifier = Modifier.padding(start = 4.dp))
                }
            }
            Column(Modifier.weight(1f)) {
                Text("Corral Asignado", color = Muted, fontSize = 12.sp)
                Spacer(Modifier.height(4.dp))
                Text(cow?.corralName ?: "Sin corral asignado", color = Ink,
                    fontWeight = FontWeight.SemiBold, fontSize = 14.sp, lineHeight = 18.sp)
            }
        }
        Spacer(Modifier.height(23.dp))
        Text("Estado Reproductivo y Productivo", color = Muted, fontSize = 12.sp)
        Spacer(Modifier.height(6.dp))
        Row(verticalAlignment = Alignment.Top) {
            Icon(Icons.Outlined.WaterDrop, null, tint = Color(0xFF008457),
                modifier = Modifier.size(19.dp))
            Text(lactationText, color = Ink, fontSize = 14.sp, lineHeight = 20.sp,
                modifier = Modifier.padding(start = 6.dp))
        }
    }
}
