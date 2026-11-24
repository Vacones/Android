package com.example.vacones.views.history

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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.CalendarToday
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.vacones.Domain.HistoryEntryDomain
import com.example.vacones.presentation.viewmodel.HistoryUiState
import com.example.vacones.ui.theme.Forest
import com.example.vacones.ui.theme.Ink
import com.example.vacones.ui.theme.Muted
import com.example.vacones.views.history.components.HistoryAnalysisCard
import com.example.vacones.views.history.components.HistoryFilters
import com.example.vacones.views.history.components.HistoryHeader
import com.example.vacones.presentation.viewmodel.HistoryFilter
import com.example.vacones.Navigation.components.CaetecTopBar
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.Locale

@Composable
fun HistoryScreen(
    state: HistoryUiState,
    onRefresh: () -> Unit,
    onHome: () -> Unit,
    onSelectRanch: (String) -> Unit,
    onQuery: (String) -> Unit,
    onFilter: (HistoryFilter) -> Unit
) {
    val entries = state.visibleEntries
    val groups = entries.groupBy { it.createdAt.atZone(state.zone).toLocalDate() }
    val today = LocalDate.now(state.zone)
    Column(Modifier.fillMaxSize().background(Color(0xFFF8F9FF)).statusBarsPadding()) {
        CaetecTopBar(onBrandClick = onHome)
        LazyColumn(Modifier.fillMaxSize(), verticalArrangement = Arrangement.spacedBy(0.dp)) {
            item {
                HistoryHeader(state.ranches, state.selectedRanch, state.thisMonthCount,
                    onSelectRanch, state.loading, onRefresh)
                HistoryFilters(state.query, state.filter, state.entries.size, onQuery, onFilter)
            }
            when {
                state.loading -> item {
                    Column(
                        Modifier.fillMaxWidth().height(180.dp),
                        verticalArrangement = Arrangement.Center,
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        CircularProgressIndicator(color = Forest)
                        Text("Cargando historial…", color = Muted, fontSize = 12.sp, modifier = Modifier.padding(top = 12.dp))
                    }
                }
                state.error != null -> item {
                    Column(Modifier.fillMaxWidth().padding(24.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(state.error, color = Ink, fontSize = 13.sp)
                        Spacer(Modifier.height(10.dp))
                        Button(onClick = onRefresh) { Text("Reintentar") }
                    }
                }
                state.selectedRanch == null -> item {
                    Text("No tienes un rancho asignado todavía.", color = Muted, modifier = Modifier.padding(22.dp))
                }
                entries.isEmpty() -> item {
                    Text(
                        if (state.query.isNotBlank() || state.filter != HistoryFilter.ALL) "No hay análisis que coincidan con el filtro."
                        else "Todavía no hay análisis en este rancho.",
                        color = Muted, fontSize = 13.sp, modifier = Modifier.padding(horizontal = 22.dp, vertical = 30.dp)
                    )
                }
                else -> groups.forEach { (date, dayEntries) ->
                    item(key = "date-$date") { DateGroupHeader(date, today, dayEntries.size) }
                    items(dayEntries, key = HistoryEntryDomain::id) { entry ->
                        HistoryAnalysisCard(entry, state.selectedRanchId, state.photoRevision)
                        Spacer(Modifier.height(10.dp))
                    }
                }
            }
            item { Spacer(Modifier.height(20.dp)) }
        }
    }
}

@Composable
private fun DateGroupHeader(date: LocalDate, today: LocalDate, count: Int) {
    val locale = Locale.forLanguageTag("es-MX")
    val prefix = when (date) {
        today -> "HOY"
        today.minusDays(1) -> "AYER"
        else -> if (!date.isBefore(today.minusDays(7))) "ESTA SEMANA" else "SEMANA PASADA"
    }
    Row(
        Modifier.fillMaxWidth().padding(start = 16.dp, end = 16.dp, top = 3.dp, bottom = 9.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(Icons.Outlined.CalendarToday, contentDescription = null, tint = Muted, modifier = Modifier.height(12.dp))
        Text(
            " $prefix • ${date.format(DateTimeFormatter.ofPattern("d MMMM yyyy", locale)).uppercase(locale)}",
            color = Color(0xFF5B625D), fontSize = 10.sp, fontWeight = FontWeight.Bold,
            modifier = Modifier.weight(1f)
        )
        Text("$count ${if (count == 1) "registro" else "registros"}", color = Muted, fontSize = 10.sp)
    }
}
