package com.example.vacones.views.cows

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.CloudDone
import androidx.compose.material.icons.outlined.MoreVert
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material.icons.outlined.Refresh
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.outlined.Tune
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedButton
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
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.vacones.Domain.CowDomain
import com.example.vacones.Domain.CowFormData
import com.example.vacones.R
import com.example.vacones.presentation.viewmodel.CowsFilter
import com.example.vacones.presentation.viewmodel.CowsSort
import com.example.vacones.presentation.viewmodel.CowsUiState
import com.example.vacones.ui.theme.Forest
import com.example.vacones.ui.theme.Ink
import com.example.vacones.ui.theme.Muted
import com.example.vacones.views.cows.components.CowFormSheet
import com.example.vacones.views.cows.components.CowListCard
import com.example.vacones.views.cows.components.CowProfileContent

private val ScreenBackground = Color(0xFFF7F8FF)
private val Hairline = Color(0xFFD7DED7)

@Composable
fun CowsScreen(
    state: CowsUiState,
    onHome: () -> Unit,
    onRefresh: () -> Unit,
    onSelectRanch: (String) -> Unit,
    onQuery: (String) -> Unit,
    onFilter: (CowsFilter) -> Unit,
    onSelectCorral: (String?) -> Unit,
    onSort: (CowsSort) -> Unit,
    onShowMore: () -> Unit,
    onSelectCow: (String) -> Unit,
    onCloseCow: () -> Unit,
    onCreateCow: (CowFormData) -> Unit,
    onUpdateCow: (CowFormData) -> Unit,
    onClearCowFormError: () -> Unit,
    onScanCow: (String, String) -> Unit,
    onCreateCorral: (String) -> Unit,
    openNewCowForm: Boolean = false,
    onNewCowFormShown: () -> Unit = {}
) {
    var formOpen by remember { mutableStateOf(false) }
    var editingCow by remember { mutableStateOf<CowDomain?>(null) }
    var ranchMenuOpen by remember { mutableStateOf(false) }
    var sortMenuOpen by remember { mutableStateOf(false) }
    var profileMenuOpen by remember { mutableStateOf(false) }
    val selectedCow = state.selectedCow
    BackHandler(enabled = selectedCow != null || formOpen || editingCow != null) {
        if ((formOpen || editingCow != null) && !state.savingCow) {
            formOpen = false; editingCow = null
        } else if (selectedCow != null) onCloseCow()
    }
    LaunchedEffect(state.createdCowId) {
        if (state.createdCowId != null) formOpen = false
    }
    // Llega desde Primeros pasos en el inicio: abre el registro en cuanto el rancho está cargado.
    LaunchedEffect(openNewCowForm, state.selectedRanchId) {
        if (openNewCowForm && state.selectedRanchId != null) {
            onClearCowFormError()
            formOpen = true
            onNewCowFormShown()
        }
    }
    LaunchedEffect(state.updatedCowId) {
        if (state.updatedCowId != null) editingCow = null
    }
    Column(Modifier.fillMaxSize().background(ScreenBackground).statusBarsPadding()) {
        if (selectedCow == null) {
            Row(Modifier.fillMaxWidth().height(55.dp).background(Color.White)
                .padding(horizontal = 17.dp), verticalAlignment = Alignment.CenterVertically) {
                Image(painterResource(R.drawable.caetec_tractor), "CAETEC", modifier = Modifier.size(24.dp))
                Text("CAETEC", color = Ink, fontWeight = FontWeight.Bold, fontSize = 17.sp,
                    modifier = Modifier.clickable(onClick = onHome).padding(start = 7.dp))
                Spacer(Modifier.weight(1f))
                if (!state.loading && state.error == null) {
                    Row(Modifier.background(Color(0xFFF1F7FF), RoundedCornerShape(18.dp))
                        .border(1.dp, Color(0xFFE0E7EF), RoundedCornerShape(18.dp))
                        .clickable(onClick = onRefresh)
                        .padding(horizontal = 9.dp, vertical = 5.dp),
                        verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Outlined.CloudDone, null, tint = Forest, modifier = Modifier.size(13.dp))
                        Text(if (state.assessmentsLoading) "Actualizando"
                            else if (state.assessmentFailedIds.isNotEmpty()) "Reintentar"
                            else "Sincronizado",
                            color = Forest, fontSize = 10.sp, fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(start = 4.dp))
                    }
                }
            }
            Box(Modifier.fillMaxWidth().height(1.dp).background(Hairline))
            LazyColumn(Modifier.fillMaxSize()) {
                item {
                    Column(Modifier.padding(horizontal = 17.dp)) {
                        Spacer(Modifier.height(17.dp))
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Column(Modifier.weight(1f)) {
                                Text("Mi Ganado", color = Ink, fontSize = 22.sp,
                                    fontWeight = FontWeight.Bold)
                                Text("${state.cows.size} animales registrados activos",
                                    color = Color(0xFF505950), fontSize = 11.sp)
                            }
                            Button(onClick = { onClearCowFormError(); formOpen = true },
                                enabled = state.selectedRanch != null,
                                colors = ButtonDefaults.buttonColors(containerColor = Forest),
                                shape = RoundedCornerShape(10.dp),
                                contentPadding = androidx.compose.foundation.layout.PaddingValues(
                                    horizontal = 11.dp, vertical = 0.dp),
                                modifier = Modifier.height(39.dp)) {
                                Icon(Icons.Outlined.Add, null, modifier = Modifier.size(17.dp))
                                Text("Registrar Vaca", fontWeight = FontWeight.Bold, fontSize = 11.sp,
                                    modifier = Modifier.padding(start = 3.dp))
                            }
                        }
                        if (state.ranches.size > 1) {
                            Box {
                                Text("Rancho: ${state.selectedRanch?.name ?: "Seleccionar"} ▾",
                                    color = Forest, fontSize = 11.sp,
                                    modifier = Modifier.clickable { ranchMenuOpen = true }
                                        .padding(vertical = 8.dp))
                                DropdownMenu(expanded = ranchMenuOpen,
                                    onDismissRequest = { ranchMenuOpen = false }) {
                                    state.ranches.forEach { ranch -> DropdownMenuItem(
                                        text = { Text(ranch.name) }, onClick = {
                                            ranchMenuOpen = false; onSelectRanch(ranch.id)
                                        }) }
                                }
                            }
                        }
                        Spacer(Modifier.height(16.dp))
                        CowSearchField(state.query, onQuery)
                        Spacer(Modifier.height(17.dp))
                    }
                }
                item {
                    Row(Modifier.fillMaxWidth().horizontalScroll(rememberScrollState())
                        .padding(start = 17.dp, end = 17.dp),
                        horizontalArrangement = Arrangement.spacedBy(7.dp)) {
                        CowFilterChip("Todos", state.cows.size, state.filter == CowsFilter.ALL &&
                            state.selectedCorralId == null) { onFilter(CowsFilter.ALL) }
                        CowFilterChip("Atención requerida", state.attentionCount,
                            state.filter == CowsFilter.ATTENTION,
                            enabled = !state.assessmentsLoading && state.assessmentFailedIds.isEmpty(),
                            warning = true) { onFilter(CowsFilter.ATTENTION) }
                        state.corrals.forEach { corral ->
                            CowFilterChip(corral.name, null, state.selectedCorralId == corral.id) {
                                onSelectCorral(corral.id)
                            }
                        }
                        CowFilterChip("Archivadas", state.archivedCows.size,
                            state.filter == CowsFilter.ARCHIVED) { onFilter(CowsFilter.ARCHIVED) }
                    }
                    Spacer(Modifier.height(19.dp))
                }
                item {
                    Row(Modifier.fillMaxWidth().padding(horizontal = 17.dp),
                        verticalAlignment = Alignment.CenterVertically) {
                        Text("Mostrando ${state.visibleCows.take(state.visibleCount).size} de ${if (state.filter == CowsFilter.ARCHIVED)
                            state.archivedCows.size else state.cows.size}",
                            color = Color(0xFF4D584F), fontSize = 10.sp, fontWeight = FontWeight.SemiBold,
                            modifier = Modifier.weight(1f))
                        Box {
                            Row(Modifier.background(Color.White, RoundedCornerShape(8.dp))
                                .border(1.dp, Hairline, RoundedCornerShape(8.dp))
                                .clickable { sortMenuOpen = true }
                                .padding(horizontal = 8.dp, vertical = 6.dp),
                                verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Outlined.Tune, null, tint = Ink, modifier = Modifier.size(13.dp))
                                Text(" Ordenar por: ${when (state.sort) {
                                    CowsSort.LATEST_ANALYSIS -> "Último análisis"
                                    CowsSort.NAME -> "Nombre"
                                    CowsSort.LOWEST_BCS -> "BCS menor"
                                }} ⌄", color = Ink, fontSize = 10.sp, fontWeight = FontWeight.SemiBold)
                            }
                            DropdownMenu(expanded = sortMenuOpen,
                                onDismissRequest = { sortMenuOpen = false }) {
                                listOf(CowsSort.LATEST_ANALYSIS to "Último análisis",
                                    CowsSort.NAME to "Nombre",
                                    CowsSort.LOWEST_BCS to "BCS menor").forEach { (sort, label) ->
                                    DropdownMenuItem(text = { Text(label) }, onClick = {
                                        sortMenuOpen = false; onSort(sort)
                                    })
                                }
                            }
                        }
                    }
                    Spacer(Modifier.height(9.dp))
                }
                when {
                    state.loading -> item { Message("Cargando tu ganado…") }
                    state.error != null -> item {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Message(state.error)
                            Button(onClick = onRefresh) { Text("Reintentar") }
                        }
                    }
                    state.selectedRanch == null -> item { Message("No tienes un rancho asignado todavía.") }
                    state.visibleCows.isEmpty() -> item {
                        Message(if (state.filter == CowsFilter.ATTENTION)
                            "No hay vacas con BCS fuera del rango de referencia."
                            else if (state.query.isNotBlank()) "No encontramos vacas con esa búsqueda."
                            else if (state.filter == CowsFilter.ARCHIVED) "No hay vacas archivadas."
                            else "Aún no hay vacas. Registra la primera para comenzar.")
                    }
                    else -> items(state.visibleCows.take(state.visibleCount), key = { it.id }) { cow ->
                        CowListCard(cow, state.selectedRanchId, state.photoRevision,
                            state.assessments[cow.id],
                            state.assessmentsLoading && !state.assessments.containsKey(cow.id),
                            cow.id in state.assessmentFailedIds) { onSelectCow(cow.id) }
                    }
                }
                if (state.visibleCows.size > state.visibleCount) item {
                    Button(onClick = onShowMore,
                        colors = ButtonDefaults.buttonColors(containerColor = Color.White,
                            contentColor = Forest),
                        modifier = Modifier.fillMaxWidth().padding(horizontal = 17.dp, vertical = 8.dp)) {
                        Text("Mostrar más vacas", fontWeight = FontWeight.SemiBold)
                    }
                }
                if (state.assessmentFailedIds.isNotEmpty()) item {
                    Text("No se cargaron todas las evaluaciones. Toca Reintentar para volver a consultar.",
                        color = Color(0xFFAB5B1D), fontSize = 11.sp,
                        modifier = Modifier.padding(18.dp))
                }
                item { Spacer(Modifier.height(16.dp)) }
            }
        } else {
            Row(Modifier.fillMaxWidth().height(55.dp).background(Color.White)
                .padding(horizontal = 17.dp), verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.AutoMirrored.Outlined.ArrowBack, "Volver a Mi Ganado", tint = Ink,
                    modifier = Modifier.clickable(onClick = onCloseCow).size(27.dp))
                Column(Modifier.weight(1f).padding(start = 10.dp)) {
                    Text("#${selectedCow.earTag} ${selectedCow.displayName}", color = Ink,
                        fontWeight = FontWeight.Bold, fontSize = 16.sp,
                        maxLines = 1, overflow = TextOverflow.Ellipsis)
                    Text("● BovinScan Diagnostic AI", color = Color(0xFF475548),
                        fontWeight = FontWeight.SemiBold, fontSize = 9.sp)
                }
                Box {
                    Icon(Icons.Outlined.MoreVert, "Opciones", tint = Ink,
                        modifier = Modifier.clickable { profileMenuOpen = true }.size(24.dp))
                    DropdownMenu(expanded = profileMenuOpen,
                        onDismissRequest = { profileMenuOpen = false }) {
                        DropdownMenuItem(text = { Text("Editar vaca") }, onClick = {
                            profileMenuOpen = false; onClearCowFormError(); editingCow = selectedCow
                        })
                    }
                }
            }
            Box(Modifier.fillMaxWidth().height(1.dp).background(Hairline))
            LazyColumn(Modifier.weight(1f)) {
                item { CowProfileContent(selectedCow, state.selectedRanchId, state.photoRevision,
                    state.assessments[selectedCow.id].orEmpty()) }
                if (state.detailLoading) item {
                    Text("Actualizando evaluaciones…", color = Muted, fontSize = 11.sp,
                        modifier = Modifier.padding(horizontal = 18.dp, vertical = 9.dp))
                }
            }
            OutlinedButton(onClick = { onClearCowFormError(); editingCow = selectedCow },
                modifier = Modifier.fillMaxWidth().padding(horizontal = 17.dp)) {
                Icon(Icons.Outlined.Edit, null, modifier = Modifier.size(17.dp))
                Text("Editar datos de esta vaca", modifier = Modifier.padding(start = 7.dp),
                    fontWeight = FontWeight.SemiBold)
            }
            Button(onClick = { state.selectedRanchId?.let { onScanCow(it, selectedCow.id) } },
                enabled = selectedCow.status == "active" && state.selectedRanchId != null,
                colors = ButtonDefaults.buttonColors(containerColor = Forest),
                shape = RoundedCornerShape(10.dp),
                modifier = Modifier.fillMaxWidth().padding(horizontal = 17.dp, vertical = 9.dp)
                    .height(48.dp)) {
                Text("◎ Realizar Nuevo Escaneo a esta Vaca", fontSize = 13.sp,
                    fontWeight = FontWeight.Bold)
            }
        }
    }
    if (formOpen) CowFormSheet(state.corrals, state.savingCow, state.cowFormError,
        onDismiss = { formOpen = false }, onSave = onCreateCow,
        onCreateCorral = onCreateCorral, creatingCorral = state.creatingCorral,
        corralError = state.corralError, newCorralId = state.newCorralId)
    editingCow?.let { cow ->
        CowFormSheet(state.corrals, state.savingCow, state.cowFormError,
            initialCow = cow, onDismiss = { editingCow = null }, onSave = onUpdateCow,
            onCreateCorral = onCreateCorral, creatingCorral = state.creatingCorral,
            corralError = state.corralError, newCorralId = state.newCorralId)
    }
}

@Composable
private fun CowSearchField(value: String, onValueChange: (String) -> Unit) {
    BasicTextField(value = value, onValueChange = onValueChange,
        singleLine = true, textStyle = TextStyle(color = Ink, fontSize = 12.sp),
        modifier = Modifier.fillMaxWidth().height(43.dp).background(Color.White,
            RoundedCornerShape(11.dp)).border(1.dp, Hairline, RoundedCornerShape(11.dp))
            .padding(horizontal = 12.dp),
        decorationBox = { inner -> Row(verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.fillMaxSize()) {
            Icon(Icons.Outlined.Search, null, tint = Muted, modifier = Modifier.size(17.dp))
            Box(Modifier.weight(1f).padding(start = 9.dp)) {
                if (value.isEmpty()) Text("Buscar por arete, nombre o corral…", color = Muted,
                    fontSize = 12.sp, maxLines = 1)
                inner()
            }
        } })
}

@Composable
private fun CowFilterChip(label: String, count: Int?, selected: Boolean,
    enabled: Boolean = true, warning: Boolean = false, onClick: () -> Unit) {
    val foreground = if (selected) Color.White else if (warning) Color(0xFFB32626) else Ink
    val outline = if (warning) Color(0xFFF1B4B4) else Hairline
    Row(Modifier.background(if (selected) Forest else Color.White, RoundedCornerShape(19.dp))
        .border(1.dp, if (selected) Forest else outline, RoundedCornerShape(19.dp))
        .clickable(enabled = enabled, onClick = onClick)
        .padding(horizontal = 11.dp, vertical = 7.dp), verticalAlignment = Alignment.CenterVertically) {
        if (warning) Text("● ", color = Color(0xFFC12929), fontSize = 9.sp)
        Text(label, color = if (!enabled) Muted else foreground,
            fontSize = 10.sp, fontWeight = if (selected) FontWeight.Bold else FontWeight.SemiBold,
            maxLines = 1)
        if (count != null) Text(" $count", color = if (selected) Color.White else foreground,
            fontSize = 9.sp, fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(start = 4.dp).background(
                if (selected) Color.White.copy(alpha = 0.20f)
                else if (warning) Color(0xFFFFEEEE) else Color(0xFFEAF0EA),
                RoundedCornerShape(10.dp)).padding(horizontal = 5.dp, vertical = 1.dp))
    }
}

@Composable
private fun Message(message: String) {
    Text(message, color = Muted, fontSize = 12.sp,
        modifier = Modifier.fillMaxWidth().padding(horizontal = 22.dp, vertical = 26.dp))
}
