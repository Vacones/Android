package com.example.vacones.views.invitations

import androidx.compose.foundation.background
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material.icons.outlined.GroupAdd
import androidx.compose.material.icons.outlined.Refresh
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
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
import com.example.vacones.Domain.roleLabel
import com.example.vacones.presentation.viewmodel.InvitationUiState
import com.example.vacones.ui.theme.Forest
import com.example.vacones.ui.theme.Ink
import com.example.vacones.ui.theme.Muted
import com.example.vacones.views.invitations.components.InvitationCard
import com.example.vacones.views.invitations.components.InviteMemberDialog
import com.example.vacones.views.settings.components.SettingsSectionCard

@Composable
fun InvitationsScreen(
    state: InvitationUiState,
    onBack: () -> Unit,
    onRefresh: () -> Unit,
    onSelectRanch: (String) -> Unit,
    onSend: (String, String) -> Unit,
    onAccept: (String) -> Unit,
    onDecline: (String) -> Unit
) {
    var inviteOpen by remember { mutableStateOf(false) }
    var ranchMenuOpen by remember { mutableStateOf(false) }
    LaunchedEffect(state.sentNotice) { if (state.sentNotice != null) inviteOpen = false }

    Column(Modifier.fillMaxSize().background(Color(0xFFF7F8FF)).statusBarsPadding()) {
        Row(Modifier.fillMaxWidth().height(58.dp).background(Color.White).padding(horizontal = 16.dp),
            verticalAlignment = Alignment.CenterVertically) {
            Icon(Icons.AutoMirrored.Outlined.ArrowBack, "Volver", tint = Ink,
                modifier = Modifier.clickable(onClick = onBack))
            Text("Invitaciones", color = Ink, fontSize = 17.sp, fontWeight = FontWeight.Bold,
                modifier = Modifier.weight(1f).padding(start = 14.dp))
            Icon(Icons.Outlined.Refresh, "Actualizar invitaciones", tint = Forest,
                modifier = Modifier.clickable(onClick = onRefresh))
        }
        HorizontalDivider()
        Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState())
            .padding(horizontal = 17.dp, vertical = 18.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
            Text("Únete a tu equipo", color = Ink, fontSize = 22.sp, fontWeight = FontWeight.Bold)
            Text("Las invitaciones de tu cuenta aparecen aquí. Puedes aceptarlas o rechazarlas sin usar códigos.",
                color = Muted, fontSize = 13.sp)
            if (state.loading) {
                Box(Modifier.fillMaxWidth().height(85.dp), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator(color = Forest)
                }
            }
            if (state.error != null) Text(state.error, color = Color(0xFFB33F3F), fontSize = 12.sp)
            if (!state.loading && state.inbox.isEmpty()) {
                SettingsSectionCard {
                    Icon(Icons.Outlined.GroupAdd, null, tint = Forest)
                    Spacer(Modifier.height(8.dp))
                    Text("No tienes invitaciones pendientes", color = Ink, fontWeight = FontWeight.Bold)
                    Text("Pide al propietario o encargado que te invite con el correo de tu cuenta y pulsa actualizar.",
                        color = Muted, fontSize = 12.sp, modifier = Modifier.padding(top = 5.dp))
                }
            }
            state.inbox.forEach { invitation ->
                InvitationCard(invitation, state.workingId != null,
                    onAccept = { onAccept(invitation.id) }, onDecline = { onDecline(invitation.id) })
            }
            if (state.ranches.any { it.role in listOf("owner", "manager") }) {
                SettingsSectionCard {
                    Text("Invitar a tu equipo", color = Ink, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                    Text("Selecciona el rancho y envía una invitación a una cuenta registrada.",
                        color = Muted, fontSize = 12.sp, modifier = Modifier.padding(top = 5.dp))
                    Spacer(Modifier.height(9.dp))
                    Box {
                        Text("${state.selectedRanch?.name ?: "Elegir rancho"} ▾", color = Forest,
                            modifier = Modifier.fillMaxWidth().clickable { ranchMenuOpen = true }.padding(vertical = 9.dp))
                        DropdownMenu(expanded = ranchMenuOpen, onDismissRequest = { ranchMenuOpen = false }) {
                            state.ranches.filter { it.role in listOf("owner", "manager") }.forEach { ranch ->
                                DropdownMenuItem(text = { Text(ranch.name) }, onClick = {
                                    ranchMenuOpen = false
                                    onSelectRanch(ranch.id)
                                })
                            }
                        }
                    }
                    Button(onClick = { inviteOpen = true }, enabled = state.canInvite,
                        colors = ButtonDefaults.buttonColors(containerColor = Forest),
                        modifier = Modifier.fillMaxWidth()) { Text("Nueva invitación") }
                    if (state.sentNotice != null) Text(state.sentNotice, color = Forest,
                        fontSize = 12.sp, modifier = Modifier.padding(top = 6.dp))
                    if (state.sent.isNotEmpty()) {
                        Spacer(Modifier.height(9.dp))
                        Text("Pendientes de respuesta", color = Ink, fontWeight = FontWeight.SemiBold, fontSize = 13.sp)
                        state.sent.forEach { sent ->
                            Text("${sent.fullName} · ${sent.email} · ${roleLabel(sent.role)}",
                                color = Muted, fontSize = 12.sp, modifier = Modifier.padding(top = 6.dp))
                        }
                    }
                }
            }
        }
    }
    if (inviteOpen) InviteMemberDialog(
        isOwner = state.selectedRanch?.role == "owner", saving = state.sending,
        error = state.sendError, onDismiss = { inviteOpen = false }, onSend = onSend
    )
}
