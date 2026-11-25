package com.example.vacones.views.home.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.KeyboardArrowRight
import androidx.compose.material.icons.outlined.Check
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.vacones.Domain.DashboardDomain
import com.example.vacones.ui.theme.Forest
import com.example.vacones.ui.theme.Ink
import com.example.vacones.ui.theme.Mint
import com.example.vacones.ui.theme.Muted
import com.example.vacones.ui.theme.OutlineSoft

/** Se muestra mientras al rancho le falte un corral, una vaca o su primer análisis. */
fun DashboardDomain.needsFirstSteps(): Boolean = corrals == 0 || activeCows == 0 || completedAnalyses == 0

@Composable
fun FirstStepsCard(
    dashboard: DashboardDomain,
    canEdit: Boolean,
    onCreateCorral: () -> Unit,
    onRegisterCow: () -> Unit,
    onAnalyze: () -> Unit
) {
    val steps = listOf(
        Triple("Crea un corral", "Para ubicar a cada vaca dentro del rancho.", dashboard.corrals > 0) to onCreateCorral,
        Triple("Registra una vaca", "Con su número de arete.", dashboard.activeCows > 0) to onRegisterCow,
        Triple("Analiza una vaca", "Toma tres fotos traseras y guarda el resultado.",
            dashboard.completedAnalyses > 0) to onAnalyze
    )
    val done = steps.count { it.first.third }
    Column(Modifier.fillMaxWidth().background(Color.White, RoundedCornerShape(16.dp))
        .border(1.dp, OutlineSoft, RoundedCornerShape(16.dp)).padding(16.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text("Primeros pasos", color = Ink, fontSize = 17.sp, fontWeight = FontWeight.Bold,
                modifier = Modifier.weight(1f))
            Text("$done de 3", color = Forest, fontSize = 12.sp, fontWeight = FontWeight.Bold)
        }
        Spacer(Modifier.height(8.dp))
        LinearProgressIndicator(progress = { done / 3f }, color = Forest, trackColor = Mint,
            modifier = Modifier.fillMaxWidth().height(6.dp))
        Spacer(Modifier.height(6.dp))
        steps.forEachIndexed { index, (step, action) ->
            val (title, subtitle, complete) = step
            val enabled = !complete && canEdit
            Row(Modifier.fillMaxWidth().clickable(enabled = enabled, onClick = action).padding(vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically) {
                Box(Modifier.size(26.dp).background(if (complete) Forest else Mint, CircleShape),
                    contentAlignment = Alignment.Center) {
                    if (complete) Icon(Icons.Outlined.Check, null, tint = Color.White, modifier = Modifier.size(16.dp))
                    else Text("${index + 1}", color = Forest, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                }
                Column(Modifier.weight(1f).padding(start = 12.dp)) {
                    Text(title, color = if (complete) Muted else Ink, fontSize = 14.sp, fontWeight = FontWeight.SemiBold,
                        textDecoration = if (complete) TextDecoration.LineThrough else null)
                    Text(subtitle, color = Muted, fontSize = 11.sp)
                }
                if (enabled) Icon(Icons.AutoMirrored.Outlined.KeyboardArrowRight, null, tint = Forest)
            }
        }
    }
}
