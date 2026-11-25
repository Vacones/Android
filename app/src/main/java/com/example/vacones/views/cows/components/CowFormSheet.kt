package com.example.vacones.views.cows.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Pets
import androidx.compose.material.icons.outlined.KeyboardArrowDown
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.vacones.Domain.CorralDomain
import com.example.vacones.Domain.CowFormData
import com.example.vacones.Domain.CowDomain
import com.example.vacones.ui.theme.Forest
import com.example.vacones.ui.theme.Ink
import com.example.vacones.ui.theme.Muted
import com.example.vacones.views.shared.components.CreateCorralDialog
import java.time.LocalDate

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CowFormSheet(
    corrals: List<CorralDomain>,
    saving: Boolean,
    error: String?,
    initialCow: CowDomain? = null,
    onDismiss: () -> Unit,
    onSave: (CowFormData) -> Unit,
    onCreateCorral: ((String) -> Unit)? = null,
    creatingCorral: Boolean = false,
    corralError: String? = null,
    newCorralId: String? = null
) {
    var earTag by rememberSaveable(initialCow?.id) { mutableStateOf(initialCow?.earTag.orEmpty()) }
    var name by rememberSaveable(initialCow?.id) { mutableStateOf(initialCow?.name.orEmpty()) }
    var notes by rememberSaveable(initialCow?.id) { mutableStateOf(initialCow?.notes.orEmpty()) }
    var corralId by rememberSaveable(initialCow?.id) { mutableStateOf(initialCow?.corralId) }
    var birthDate by rememberSaveable(initialCow?.id) { mutableStateOf(initialCow?.birthDate.orEmpty()) }
    var weight by rememberSaveable(initialCow?.id) { mutableStateOf(initialCow?.weightKg?.toString().orEmpty()) }
    var weightMeasuredOn by rememberSaveable(initialCow?.id) {
        mutableStateOf(initialCow?.weightMeasuredOn.orEmpty())
    }
    var formError by remember(initialCow?.id) { mutableStateOf<String?>(null) }
    var corralMenuOpen by remember { mutableStateOf(false) }
    var corralDialogOpen by remember { mutableStateOf(false) }
    val selectedCorral = corrals.firstOrNull { it.id == corralId }
    // Al crear un corral desde aquí, queda elegido para esta vaca.
    LaunchedEffect(newCorralId) {
        if (newCorralId != null && corralDialogOpen) {
            corralId = newCorralId
            corralDialogOpen = false
        }
    }
    if (corralDialogOpen && onCreateCorral != null) CreateCorralDialog(creatingCorral, corralError,
        onDismiss = { corralDialogOpen = false }, onCreate = onCreateCorral)

    ModalBottomSheet(
        onDismissRequest = { if (!saving) onDismiss() },
        sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
        containerColor = Color(0xFFF8FAF8)
    ) {
        Column(Modifier.fillMaxWidth().imePadding().verticalScroll(rememberScrollState())
            .padding(start = 20.dp, end = 20.dp, bottom = 28.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(Modifier.size(47.dp).background(Forest, RoundedCornerShape(12.dp)),
                    contentAlignment = Alignment.Center) {
                    Icon(Icons.Filled.Pets, null, tint = Color.White, modifier = Modifier.size(27.dp))
                }
                Column(Modifier.padding(start = 12.dp)) {
                    Text(if (initialCow == null) "Registrar vaca" else "Editar vaca",
                        color = Ink, fontWeight = FontWeight.Bold, fontSize = 21.sp)
                    Text(if (initialCow == null) "Agrégala a tu ganado para darle seguimiento"
                        else "Actualiza la ficha de ${initialCow.displayName}",
                        color = Muted, fontSize = 12.sp)
                }
            }
            Spacer(Modifier.height(20.dp))
            Column(Modifier.fillMaxWidth().background(Color.White, RoundedCornerShape(16.dp))
                .border(1.dp, Color(0xFFDDE7DD), RoundedCornerShape(16.dp)).padding(15.dp)) {
                Text("Identificación", color = Forest, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                Spacer(Modifier.height(10.dp))
                OutlinedTextField(value = earTag, onValueChange = { earTag = it.take(100) },
                    label = { Text("Arete o número *") }, placeholder = { Text("Ej. MX-104") },
                    singleLine = true, enabled = !saving, modifier = Modifier.fillMaxWidth())
                Spacer(Modifier.height(10.dp))
                OutlinedTextField(value = name, onValueChange = { name = it.take(120) },
                    label = { Text("Nombre (opcional)") }, placeholder = { Text("Ej. Margarita") },
                    singleLine = true, enabled = !saving, modifier = Modifier.fillMaxWidth())
                Spacer(Modifier.height(13.dp))
                Text("Raza", color = Muted, fontSize = 11.sp)
                Text("Holstein Friesian", color = Ink, fontWeight = FontWeight.SemiBold,
                    fontSize = 14.sp, modifier = Modifier.fillMaxWidth().padding(top = 5.dp)
                        .background(Color(0xFFEAF5ED), RoundedCornerShape(9.dp))
                        .padding(horizontal = 12.dp, vertical = 11.dp))
            }
            Spacer(Modifier.height(13.dp))
            Column(Modifier.fillMaxWidth().background(Color.White, RoundedCornerShape(16.dp))
                .border(1.dp, Color(0xFFDDE7DD), RoundedCornerShape(16.dp)).padding(15.dp)) {
                Text("Datos físicos", color = Forest, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                Spacer(Modifier.height(5.dp))
                Text("La edad se calcula con la fecha de nacimiento.", color = Muted, fontSize = 11.sp)
                Spacer(Modifier.height(10.dp))
                OutlinedTextField(value = birthDate, onValueChange = { birthDate = it.take(10) },
                    label = { Text("Fecha de nacimiento (opcional)") },
                    placeholder = { Text("AAAA-MM-DD") }, singleLine = true,
                    enabled = !saving, modifier = Modifier.fillMaxWidth())
                Spacer(Modifier.height(10.dp))
                OutlinedTextField(value = weight, onValueChange = { weight = it.take(12) },
                    label = { Text("Peso actual en kg (opcional)") },
                    placeholder = { Text("Ej. 480.5") }, singleLine = true,
                    enabled = !saving, modifier = Modifier.fillMaxWidth())
                Spacer(Modifier.height(10.dp))
                OutlinedTextField(value = weightMeasuredOn,
                    onValueChange = { weightMeasuredOn = it.take(10) },
                    label = { Text("Fecha del pesaje (opcional)") },
                    placeholder = { Text("AAAA-MM-DD") }, singleLine = true,
                    enabled = !saving, modifier = Modifier.fillMaxWidth())
            }
            Spacer(Modifier.height(13.dp))
            Column(Modifier.fillMaxWidth().background(Color.White, RoundedCornerShape(16.dp))
                .border(1.dp, Color(0xFFDDE7DD), RoundedCornerShape(16.dp)).padding(15.dp)) {
                Text("Ubicación y notas", color = Forest, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                Spacer(Modifier.height(10.dp))
                Text("Corral (opcional)", color = Muted, fontSize = 11.sp)
                Box {
                    Row(Modifier.fillMaxWidth().padding(top = 6.dp)
                        .border(1.dp, Color(0xFFD5DED6), RoundedCornerShape(9.dp))
                        .clickable(enabled = !saving) { corralMenuOpen = true }
                        .padding(horizontal = 12.dp, vertical = 13.dp),
                        verticalAlignment = Alignment.CenterVertically) {
                        Text(selectedCorral?.name ?: "Sin corral asignado", color = Ink,
                            fontSize = 13.sp, modifier = Modifier.weight(1f))
                        Icon(Icons.Outlined.KeyboardArrowDown, null, tint = Forest)
                    }
                    DropdownMenu(expanded = corralMenuOpen, onDismissRequest = { corralMenuOpen = false }) {
                        DropdownMenuItem(text = { Text("Sin corral asignado") }, onClick = {
                            corralId = null; corralMenuOpen = false
                        })
                        corrals.forEach { corral ->
                            DropdownMenuItem(text = { Text(corral.name) }, onClick = {
                                corralId = corral.id; corralMenuOpen = false
                            })
                        }
                        if (onCreateCorral != null) DropdownMenuItem(
                            text = { Text("+ Crear corral nuevo", color = Forest, fontWeight = FontWeight.Bold) },
                            onClick = { corralMenuOpen = false; corralDialogOpen = true })
                    }
                }
                Spacer(Modifier.height(10.dp))
                OutlinedTextField(value = notes, onValueChange = { notes = it.take(2000) },
                    label = { Text("Notas (opcional)") },
                    placeholder = { Text("Información útil para el seguimiento") },
                    minLines = 2, maxLines = 3, enabled = !saving, modifier = Modifier.fillMaxWidth())
            }
            if (formError != null || error != null) {
                Spacer(Modifier.height(12.dp))
                Text(formError ?: error.orEmpty(), color = Color(0xFFB33F3F), fontSize = 12.sp)
            }
            Spacer(Modifier.height(19.dp))
            Button(onClick = {
                val parsedWeight = weight.trim().replace(',', '.').takeIf { it.isNotEmpty() }
                    ?.toDoubleOrNull()
                val dates = listOf(birthDate.trim(), weightMeasuredOn.trim()).filter { it.isNotEmpty() }
                formError = when {
                    weight.isNotBlank() && (parsedWeight == null || !parsedWeight.isFinite() ||
                        parsedWeight <= 0.0) -> "Escribe un peso válido mayor que cero."
                    dates.any { runCatching { LocalDate.parse(it) }.isFailure } ->
                        "Usa fechas válidas con formato AAAA-MM-DD."
                    weightMeasuredOn.isNotBlank() && parsedWeight == null ->
                        "Agrega el peso antes de indicar la fecha del pesaje."
                    else -> null
                }
                if (formError == null) onSave(CowFormData(
                    name = name.trim().takeIf(String::isNotEmpty), earTag = earTag.trim(),
                    corralId = corralId, notes = notes.trim().takeIf(String::isNotEmpty),
                    birthDate = birthDate.trim().takeIf(String::isNotEmpty),
                    weightKg = parsedWeight,
                    weightMeasuredOn = weightMeasuredOn.trim().takeIf(String::isNotEmpty)))
            }, enabled = !saving && earTag.isNotBlank(),
                colors = ButtonDefaults.buttonColors(containerColor = Forest),
                modifier = Modifier.fillMaxWidth().height(51.dp)) {
                Text(if (saving) "Guardando…" else if (initialCow == null) "Registrar vaca"
                    else "Guardar cambios", fontWeight = FontWeight.Bold)
            }
            Spacer(Modifier.height(7.dp))
            OutlinedButton(onClick = onDismiss, enabled = !saving, modifier = Modifier.fillMaxWidth()) {
                Text("Cancelar", color = Forest)
            }
        }
    }
}
