package com.example.vacones.views.ranch

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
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
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.ContentCopy
import androidx.compose.material.icons.outlined.Fence
import androidx.compose.material.icons.outlined.Group
import androidx.compose.material.icons.outlined.PersonAdd
import androidx.compose.material.icons.outlined.Share
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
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
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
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
    onNewInviteCode: () -> Unit,
    onAddMember: (String, String) -> Unit,
    onClearMemberError: () -> Unit,
    onAddRanch: () -> Unit
) {
    var corralOpen by remember { mutableStateOf(false) }
    var memberOpen by remember { mutableStateOf(false) }
    var rotateOpen by remember { mutableStateOf(false) }
    var ranchMenuOpen by remember { mutableStateOf(false) }
    LaunchedEffect(state.corralCreated) { corralOpen = false }
    LaunchedEffect(state.memberAdded) { memberOpen = false }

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
                InviteCard(state, ranch.name, onNewInviteCode = { rotateOpen = true },
                    onAddMember = { onClearMemberError(); memberOpen = true })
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
    if (memberOpen) AddMemberDialog(state.working, state.memberError,
        onDismiss = { memberOpen = false }, onAdd = onAddMember)
    if (rotateOpen) AlertDialog(
        onDismissRequest = { rotateOpen = false },
        title = { Text("Generar código nuevo") },
        text = { Text("El código actual dejará de funcionar. Quienes ya están en el rancho no pierden su acceso.") },
        confirmButton = { TextButton(onClick = { rotateOpen = false; onNewInviteCode() }) {
            Text("Generar", color = Forest)
        } },
        dismissButton = { TextButton(onClick = { rotateOpen = false }) { Text("Cancelar", color = Muted) } }
    )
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

@Composable
private fun InviteCard(state: RanchUiState, ranchName: String, onNewInviteCode: () -> Unit, onAddMember: () -> Unit) {
    val context = LocalContext.current
    var copied by remember { mutableStateOf(false) }
    SettingsSectionCard {
        SectionTitle(Icons.Outlined.PersonAdd, "Invitar a tu equipo")
        Spacer(Modifier.height(8.dp))
        val code = state.inviteCode
        if (code != null) {
            Text("Comparte este código. Quien lo escriba al crear su cuenta entra al rancho como trabajador.",
                color = Muted, fontSize = 12.sp, lineHeight = 16.sp)
            Spacer(Modifier.height(10.dp))
            Text(code.chunked(4).joinToString(" "), color = Ink, fontSize = 26.sp, fontWeight = FontWeight.Bold,
                fontFamily = FontFamily.Monospace, letterSpacing = 3.sp,
                modifier = Modifier.fillMaxWidth().background(Mint, RoundedCornerShape(12.dp))
                    .border(1.dp, OutlineSoft, RoundedCornerShape(12.dp)).padding(vertical = 14.dp),
                textAlign = androidx.compose.ui.text.style.TextAlign.Center)
            Spacer(Modifier.height(10.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedButton(onClick = {
                    val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                    clipboard.setPrimaryClip(ClipData.newPlainText("Código del rancho", code))
                    copied = true
                },
                    modifier = Modifier.weight(1f)) {
                    Icon(Icons.Outlined.ContentCopy, null, tint = Forest, modifier = Modifier.size(16.dp))
                    Text(if (copied) "Copiado" else "Copiar", color = Forest, modifier = Modifier.padding(start = 5.dp))
                }
                Button(onClick = {
                    val text = "Únete a $ranchName en Vacones. Crea tu cuenta, elige Unirme a un rancho y escribe el código $code"
                    context.startActivity(Intent.createChooser(Intent(Intent.ACTION_SEND).apply {
                        type = "text/plain"
                        putExtra(Intent.EXTRA_TEXT, text)
                    }, "Compartir código"))
                }, colors = ButtonDefaults.buttonColors(containerColor = Forest), modifier = Modifier.weight(1f)) {
                    Icon(Icons.Outlined.Share, null, modifier = Modifier.size(16.dp))
                    Text("Compartir", modifier = Modifier.padding(start = 5.dp))
                }
            }
            if (state.isOwner) TextButton(onClick = onNewInviteCode, enabled = !state.working) {
                Text("Generar un código nuevo", color = Muted, fontSize = 12.sp)
            }
        } else if (state.inviteUnavailable) {
            Text("Tu servidor todavía no tiene códigos de invitación. Puedes agregar a las personas con su correo.",
                color = Muted, fontSize = 12.sp, lineHeight = 16.sp)
        }
        if (state.isOwner) {
            Spacer(Modifier.height(6.dp))
            OutlinedButton(onClick = onAddMember, modifier = Modifier.fillMaxWidth()) {
                Text("Agregar con su correo", color = Forest)
            }
            Text("La persona debe tener ya su cuenta en la app.", color = Muted, fontSize = 11.sp,
                modifier = Modifier.padding(top = 4.dp))
        }
    }
}

private val memberRoles = listOf("worker", "manager", "viewer")

@Composable
private fun AddMemberDialog(saving: Boolean, error: String?, onDismiss: () -> Unit, onAdd: (String, String) -> Unit) {
    var email by rememberSaveable { mutableStateOf("") }
    var role by rememberSaveable { mutableStateOf("worker") }
    var menuOpen by remember { mutableStateOf(false) }
    AlertDialog(
        onDismissRequest = { if (!saving) onDismiss() },
        title = { Text("Agregar con su correo") },
        text = {
            Column {
                OutlinedTextField(email, { email = it.take(254) }, label = { Text("Correo de su cuenta") },
                    singleLine = true, enabled = !saving,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                    modifier = Modifier.fillMaxWidth())
                Spacer(Modifier.height(10.dp))
                Text("Rol", color = Muted, fontSize = 11.sp)
                Box {
                    Text("${roleLabel(role)} ▾", color = Ink, fontSize = 14.sp,
                        modifier = Modifier.fillMaxWidth().border(1.dp, OutlineSoft, RoundedCornerShape(9.dp))
                            .clickable(enabled = !saving) { menuOpen = true }.padding(12.dp))
                    DropdownMenu(expanded = menuOpen, onDismissRequest = { menuOpen = false }) {
                        memberRoles.forEach { option ->
                            DropdownMenuItem(text = { Text(roleLabel(option)) }, onClick = {
                                role = option; menuOpen = false
                            })
                        }
                    }
                }
                Text(when (role) {
                    "manager" -> "Puede registrar vacas, analizar e invitar con el código."
                    "viewer" -> "Solo puede consultar vacas y análisis."
                    else -> "Puede registrar vacas, crear corrales y analizar."
                }, color = Muted, fontSize = 11.sp, modifier = Modifier.padding(top = 6.dp))
                if (error != null) {
                    Spacer(Modifier.height(8.dp))
                    Text(error, color = Color(0xFFB33F3F), fontSize = 12.sp)
                }
            }
        },
        confirmButton = {
            TextButton(onClick = { onAdd(email, role) }, enabled = !saving && email.isNotBlank()) {
                Text(if (saving) "Agregando…" else "Agregar", color = Forest)
            }
        },
        dismissButton = { TextButton(onClick = onDismiss, enabled = !saving) { Text("Cancelar", color = Muted) } }
    )
}
