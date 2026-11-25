package com.example.vacones.views.home

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material.icons.outlined.History
import androidx.compose.material.icons.outlined.Pets
import androidx.compose.material.icons.outlined.Refresh
import androidx.compose.material.icons.outlined.Warning
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.TextButton
import androidx.compose.material3.Text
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
import com.example.vacones.presentation.viewmodel.HomeUiState
import com.example.vacones.ui.theme.Forest
import com.example.vacones.ui.theme.Ink
import com.example.vacones.ui.theme.Muted
import com.example.vacones.ui.theme.Page
import com.example.vacones.views.home.components.HomeHeader
import com.example.vacones.views.home.components.MetricCard
import com.example.vacones.views.home.components.RecentActivityCard
import com.example.vacones.views.home.components.WelcomeCard
import com.example.vacones.views.home.components.FirstStepsCard
import com.example.vacones.views.home.components.needsFirstSteps
import com.example.vacones.views.shared.components.CreateCorralDialog
import java.util.Locale

@Composable
fun HomeScreen(
    userName: String,
    state: HomeUiState,
    onRefresh: () -> Unit,
    onSelectRanch: (String) -> Unit,
    onOpenProfile: () -> Unit,
    onOpenHistory: () -> Unit,
    onSetupRanch: () -> Unit,
    onCreateCorral: (String) -> Unit,
    onClearCorralError: () -> Unit,
    onRegisterCow: () -> Unit,
    onAnalyze: () -> Unit
) {
    var corralOpen by remember { mutableStateOf(false) }
    LaunchedEffect(state.corralCreated) { corralOpen = false }
    if (corralOpen) CreateCorralDialog(state.savingCorral, state.corralError,
        onDismiss = { corralOpen = false }, onCreate = onCreateCorral)
    val firstName = userName.trim().substringBefore(' ').ifBlank { "bienvenido" }
    Column(
        modifier = Modifier.fillMaxSize().background(Page).statusBarsPadding()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp, vertical = 16.dp)
    ) {
        HomeHeader(state.ranches, state.selectedRanch, onSelectRanch, onOpenProfile)
        Spacer(Modifier.height(18.dp))

        when {
            state.loading -> {
                Column(
                    Modifier.fillMaxWidth().height(250.dp),
                    verticalArrangement = Arrangement.Center,
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    CircularProgressIndicator(color = Forest)
                    Text("Cargando el resumen del rancho…", color = Muted, modifier = Modifier.padding(top = 12.dp))
                }
            }
            state.error != null -> {
                Text(state.error, color = Ink, modifier = Modifier.padding(vertical = 16.dp))
                Button(onClick = onRefresh) { Text("Reintentar") }
            }
            state.selectedRanch == null -> {
                Text("No tienes un rancho asignado todavía.", color = Ink, modifier = Modifier.padding(vertical = 16.dp))
                Button(onClick = onSetupRanch) { Text("Crear o unirme a un rancho") }
            }
            state.dashboard != null -> {
                val dashboard = state.dashboard
                WelcomeCard(firstName, dashboard.completedAnalyses)
                Spacer(Modifier.height(12.dp))
                if (dashboard.needsFirstSteps()) {
                    FirstStepsCard(dashboard, state.canEdit,
                        onCreateCorral = { onClearCorralError(); corralOpen = true },
                        onRegisterCow = onRegisterCow, onAnalyze = onAnalyze)
                    Spacer(Modifier.height(12.dp))
                }
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    MetricCard(
                        "Total ganado", dashboard.activeCows.toString(),
                        "vacas activas · " + dashboard.corrals + " corrales",
                        Icons.Outlined.Pets, Modifier.weight(1f)
                    )
                    MetricCard(
                        "Análisis", dashboard.completedAnalyses.toString(),
                        "completados", Icons.Outlined.History, Modifier.weight(1f)
                    )
                }
                Spacer(Modifier.height(10.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    MetricCard(
                        "Promedio BCS",
                        dashboard.averageSavedBcs?.let { String.format(Locale.US, "%.2f", it) } ?: "—",
                        "evaluaciones guardadas", Icons.Outlined.FavoriteBorder, Modifier.weight(1f)
                    )
                    MetricCard(
                        "Atención", dashboard.lowBcsAssessments.toString(),
                        "evaluaciones bajas", Icons.Outlined.Warning, Modifier.weight(1f),
                        attention = dashboard.lowBcsAssessments > 0
                    )
                }
                Spacer(Modifier.height(18.dp))
                Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        "Últimos análisis", color = Ink, fontSize = 17.sp, fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(end = 8.dp)
                    )
                    Text("Recientes", color = Forest, fontSize = 10.sp, fontWeight = FontWeight.Bold,
                        modifier = Modifier.background(Color(0xFFEAF2FF), RoundedCornerShape(16.dp))
                            .padding(horizontal = 8.dp, vertical = 4.dp))
                    Spacer(Modifier.weight(1f))
                    IconButton(onClick = onRefresh) {
                        Icon(Icons.Outlined.Refresh, contentDescription = "Actualizar análisis recientes", tint = Forest)
                    }
                }
                when {
                    state.recentLoading -> Text("Cargando análisis recientes…", color = Muted,
                        fontSize = 12.sp, modifier = Modifier.padding(vertical = 18.dp))
                    state.recentError != null -> {
                        Text(state.recentError, color = Muted, fontSize = 12.sp,
                            modifier = Modifier.padding(vertical = 12.dp))
                        TextButton(onClick = onRefresh) { Text("Reintentar", color = Forest) }
                    }
                    state.recentAnalyses.isEmpty() -> Text("Todavía no hay análisis completados en este rancho.",
                        color = Muted, fontSize = 12.sp, modifier = Modifier.padding(vertical = 18.dp))
                    else -> {
                        state.recentAnalyses.forEach {
                            RecentActivityCard(it, state.selectedRanchId, state.photoRevision)
                        }
                        TextButton(onClick = onOpenHistory, modifier = Modifier.align(Alignment.End)) {
                            Text("Ver todo el historial →", color = Forest, fontSize = 11.sp)
                        }
                    }
                }
            }
        }
    }
}
