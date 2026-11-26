package com.example.vacones.views.ranch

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
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.Fence
import androidx.compose.material.icons.outlined.Group
import androidx.compose.material.icons.outlined.PersonAdd
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedButton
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
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.vacones.Domain.roleLabel
import com.example.vacones.presentation.viewmodel.RanchUiState
import com.example.vacones.ui.theme.Forest
import com.example.vacones.ui.theme.Ink
import com.example.vacones.ui.theme.Mint
import com.example.vacones.ui.theme.Muted
import com.example.vacones.ui.theme.OutlineSoft
import com.example.vacones.views.settings.components.SettingsSectionCard
import com.example.vacones.views.shared.components.CreateCorralDialog

private val ScreenBackground = Color(0xFFF7F8FF)

@Composable
fun RanchScreen(
    state: RanchUiState,
    onBack: () -> Unit,
    onRefresh: () -> Unit,
    onSelectRanch: (String) -> Unit,
    onCreateCorral: (String) -> Unit,
    onClearCorralError: () -> Unit,
    onOpenInvitations: () -> Unit,
    onAddRanch: () -> Unit
) {
    var corralOpen by remember { mutableStateOf(false) }
    var ranchMenuOpen by remember { mutableStateOf(false) }
    LaunchedEffect(state.corralCreated) { corralOpen = false }

    Column(Modifier.fillMaxSize().background(ScreenBackground).statusBarsPadding()) {
        Row(Modifier.fillMaxWidth().height(58.dp).background(Color.White).padding(horizontal = 16.dp),
            verticalAlignment = Alignment.CenterVertically) {
            Icon(Icons.AutoMirrored.Outlined.ArrowBack, "Regresar", tint = Ink,
                modifier = Modifier.size(26.dp).clickable(onClick = onBack))
            Column(Modifier.weight(1f).padding(start = 11.dp)) {
                Text("Mi rancho", color = Ink, fontSize = 16.sp, fontWeight = FontWeight.Bold)
                Text("Corrales, equipo e invitaciones", color = Muted, fontSize = 10.sp)
            }
        }
        HorizontalDivider(color = OutlineSoft)

        if (state.loading) {
            Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) { CircularProgressIndicator(color = Forest) }
            return@Column
        }
        Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(horizontal = 17.dp, vertical = 18.dp)) {
            if (state.error != null) {
                Text(state.error, color = Ink, fontSize = 13.sp)
                TextButton(onClick = onRefresh) { Text("Reintentar", color = Forest) }
                Spacer(Modifier.height(8.dp))
            }
            val ranch = state.selectedRanch
            SettingsSectionCard {
                Text("RANCHO ACTIVO", color = Muted, fontSize = 9.sp, fontWeight = FontWeight.Bold)
                Box {
                    Row(Modifier.clickable(enabled = state.ranches.size > 1) { ranchMenuOpen = true }
                        .padding(vertical = 4.dp), verticalAlignment = Alignment.CenterVertically) {
                        Text(ranch?.name ?: "Sin rancho", color = Ink, fontSize = 17.sp, fontWeight = FontWeight.Bold)
                        if (state.ranches.size > 1) Text("  Cambiar ▾", color = Forest, fontSize = 11.sp)
                    }
                    DropdownMenu(expanded = ranchMenuOpen, onDismissRequest = { ranchMenuOpen = false }) {
                        state.ranches.forEach { item ->
                            DropdownMenuItem(text = { Text(item.name) }, onClick = {
                                ranchMenuOpen = false; onSelectRanch(item.id)
                            })
                        }
                    }
                }
                ranch?.let { Text("Tu rol: ${roleLabel(it.role)}", color = Muted, fontSize = 12.sp) }
                Spacer(Modifier.height(10.dp))
                OutlinedButton(onClick = onAddRanch, modifier = Modifier.fillMaxWidth()) {
                    Icon(Icons.Outlined.Add, null, tint = Forest, modifier = Modifier.size(18.dp))
                    Text("Crear o unirme a otro rancho", color = Forest, modifier = Modifier.padding(start = 6.dp))
                }
            }
            if (ranch == null) return@Column

            Spacer(Modifier.height(15.dp))
            SettingsSectionCard {
                SectionTitle(Icons.Outlined.Fence, "Corrales", "${state.corrals.size}")
                Spacer(Modifier.height(8.dp))
                if (state.corrals.isEmpty()) {
                    Text("Todavía no hay corrales. Crea uno para ubicar a tus vacas.", color = Muted, fontSize = 12.sp)
                } else {
                    state.corrals.forEach { corral ->
                        Text(corral.name, color = Ink, fontSize = 13.sp,
                            modifier = Modifier.fillMaxWidth().padding(vertical = 7.dp))
                        HorizontalDivider(color = OutlineSoft)
                    }
                }
                if (state.canEdit) {
                    Spacer(Modifier.height(10.dp))
                    TextButton(onClick = { onClearCorralError(); corralOpen = true }) {
                        Icon(Icons.Outlined.Add, null, tint = Forest, modifier = Modifier.size(18.dp))
                        Text("Nuevo corral", color = Forest, modifier = Modifier.padding(start = 4.dp))
                    }
                }
            }

            if (state.canInvite) {
                Spacer(Modifier.height(15.dp))
                SettingsSectionCard {
                    SectionTitle(Icons.Outlined.PersonAdd, "Invitar a tu equipo")
                    Text("Invita a una cuenta registrada. La persona podrá aceptar o rechazar desde su aplicación.",
                        color = Muted, fontSize = 12.sp, modifier = Modifier.padding(top = 7.dp))
                    Spacer(Modifier.height(9.dp))
                    OutlinedButton(onClick = onOpenInvitations, modifier = Modifier.fillMaxWidth()) {
                        Text("Gestionar invitaciones", color = Forest)
                    }
                }
            }

            Spacer(Modifier.height(15.dp))
            SettingsSectionCard {
                SectionTitle(Icons.Outlined.Group, "Equipo", "${state.members.size}")
                Spacer(Modifier.height(8.dp))
                state.members.forEach { member ->
                    Row(Modifier.fillMaxWidth().padding(vertical = 7.dp), verticalAlignment = Alignment.CenterVertically) {
                        Column(Modifier.weight(1f)) {
                            Text(member.fullName, color = Ink, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                            Text(member.email, color = Muted, fontSize = 11.sp)
                        }
                        Text(if (member.active) roleLabel(member.role) else "Desactivado", color = Forest,
                            fontSize = 11.sp, fontWeight = FontWeight.Bold,
                            modifier = Modifier.background(Mint, RoundedCornerShape(12.dp))
                                .padding(horizontal = 8.dp, vertical = 3.dp))
                    }
                    HorizontalDivider(color = OutlineSoft)
                }
            }
        }
    }

    if (corralOpen) CreateCorralDialog(state.working, state.corralError,
        onDismiss = { corralOpen = false }, onCreate = onCreateCorral)
}

@Composable
private fun SectionTitle(icon: ImageVector, title: String, count: String? = null) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Icon(icon, null, tint = Forest, modifier = Modifier.size(19.dp))
        Text(title, color = Ink, fontWeight = FontWeight.Bold, fontSize = 15.sp,
            modifier = Modifier.padding(start = 7.dp).weight(1f))
        if (count != null) Text(count, color = Muted, fontSize = 12.sp)
    }
}
