package com.example.vacones.views.settings

import androidx.compose.foundation.Image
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
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material.icons.automirrored.outlined.Logout
import androidx.compose.material.icons.automirrored.outlined.HelpOutline
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.Groups
import androidx.compose.material.icons.outlined.GroupAdd
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material.icons.outlined.School
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.vacones.R
import com.example.vacones.presentation.viewmodel.SettingsUiState
import com.example.vacones.ui.theme.Forest
import com.example.vacones.ui.theme.Ink
import com.example.vacones.ui.theme.Muted
import com.example.vacones.views.settings.components.CaptureGuideDialog
import com.example.vacones.views.settings.components.ChangePasswordDialog
import com.example.vacones.views.settings.components.SettingsActionRow
import com.example.vacones.views.settings.components.SettingsSectionCard

private val SettingsPage = Color(0xFFF7F8FF)
private val CardBorder = Color(0xFFDCE5DF)
private val LogoutRed = Color(0xFFAD3939)

@Composable
fun SettingsScreen(
    state: SettingsUiState,
    onHome: () -> Unit,
    onRefresh: () -> Unit,
    onBeginPasswordChange: () -> Unit,
    onChangePassword: (String, String, String) -> Unit,
    onLogout: () -> Unit,
    onOpenRanch: () -> Unit,
    onOpenInvitations: () -> Unit,
    onOpenTutorial: () -> Unit
) {
    var passwordOpen by remember { mutableStateOf(false) }
    var guideOpen by remember { mutableStateOf(false) }
    var logoutOpen by remember { mutableStateOf(false) }

    Column(Modifier.fillMaxSize().background(SettingsPage).statusBarsPadding()) {
        Row(Modifier.fillMaxWidth().height(58.dp).background(Color.White)
            .padding(horizontal = 16.dp), verticalAlignment = Alignment.CenterVertically) {
            Icon(Icons.AutoMirrored.Outlined.ArrowBack, "Volver a Inicio", tint = Ink,
                modifier = Modifier.size(26.dp).clickable(onClick = onHome))
            Column(Modifier.weight(1f).padding(start = 11.dp)) {
                Text("Configuración del Sistema", color = Ink,
                    fontSize = 16.sp, fontWeight = FontWeight.Bold, maxLines = 1)
                Text("VACONES AI · CAETEC", color = Muted, fontSize = 9.sp,
                    fontWeight = FontWeight.SemiBold)
            }
            Icon(Icons.Outlined.Close, "Cerrar Ajustes", tint = Ink,
                modifier = Modifier.size(24.dp).clickable(onClick = onHome))
        }
        Box(Modifier.fillMaxWidth().height(1.dp).background(CardBorder))

        Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState())
            .padding(horizontal = 17.dp, vertical = 18.dp)) {
            SettingsSectionCard {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(Modifier.size(39.dp).background(Color(0xFFE9F4EC),
                        RoundedCornerShape(8.dp)), contentAlignment = Alignment.Center) {
                        Image(painterResource(R.drawable.caetec_tractor), null,
                            modifier = Modifier.size(24.dp))
                    }
                    Column(Modifier.weight(1f).padding(start = 10.dp)) {
                        Text("ESTABLO ACTIVO", color = Muted, fontSize = 9.sp,
                            fontWeight = FontWeight.Bold)
                        Text(when {
                            state.loadingRanch -> "Cargando establo…"
                            state.ranchError -> "No se pudo cargar"
                            else -> state.ranchName ?: "Sin rancho asignado"
                        }, color = Ink, fontSize = 14.sp, fontWeight = FontWeight.Bold)
                    }
                    if (state.ranchError) Text("Reintentar", color = Forest, fontSize = 10.sp,
                        modifier = Modifier.clickable(onClick = onRefresh))
                }
                Spacer(Modifier.height(12.dp))
                SettingsActionRow(Icons.Outlined.Groups, "Mi rancho",
                    "Corrales y miembros de tu equipo", onClick = onOpenRanch)
            }

            Spacer(Modifier.height(15.dp))
            SettingsSectionCard {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Outlined.Lock, null, tint = Forest, modifier = Modifier.size(19.dp))
                    Text("Seguridad y Cuenta", color = Ink, fontWeight = FontWeight.Bold,
                        fontSize = 15.sp, modifier = Modifier.padding(start = 7.dp))
                }
                Spacer(Modifier.height(13.dp))
                SettingsActionRow(Icons.Outlined.Lock, "Cambiar contraseña del sistema",
                    "Actualiza tu clave de acceso") {
                    onBeginPasswordChange()
                    passwordOpen = true
                }
                if (state.passwordChanged) Text("Contraseña actualizada correctamente.",
                    color = Forest, fontSize = 11.sp,
                    modifier = Modifier.padding(top = 9.dp))
            }

            Spacer(Modifier.height(15.dp))
            SettingsSectionCard {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Outlined.GroupAdd, null, tint = Forest, modifier = Modifier.size(19.dp))
                    Text("Invitaciones", color = Ink, fontWeight = FontWeight.Bold,
                        fontSize = 15.sp, modifier = Modifier.padding(start = 7.dp))
                }
                Spacer(Modifier.height(11.dp))
                SettingsActionRow(Icons.Outlined.GroupAdd, "Ver invitaciones",
                    "Acepta o rechaza invitaciones; invita a tu equipo") { onOpenInvitations() }
            }

            Spacer(Modifier.height(15.dp))
            SettingsSectionCard {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.AutoMirrored.Outlined.HelpOutline, null, tint = Forest,
                        modifier = Modifier.size(19.dp))
                    Text("Ayuda", color = Ink, fontWeight = FontWeight.Bold,
                        fontSize = 15.sp, modifier = Modifier.padding(start = 7.dp))
                }
                Spacer(Modifier.height(13.dp))
                SettingsActionRow(Icons.AutoMirrored.Outlined.HelpOutline, "Guía de captura",
                    "Paso a paso para tomar las fotos de las vacas") { guideOpen = true }
                Spacer(Modifier.height(10.dp))
                SettingsActionRow(Icons.Outlined.School, "Ver tutorial",
                    "Repasa cómo funciona la app", onClick = onOpenTutorial)
                Spacer(Modifier.height(12.dp))
                Row(Modifier.fillMaxWidth().height(43.dp)
                    .background(Color(0xFFFFF5F5), RoundedCornerShape(9.dp))
                    .border(1.dp, Color(0xFFF1D4D4), RoundedCornerShape(9.dp))
                    .clickable { logoutOpen = true },
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.AutoMirrored.Outlined.Logout, null, tint = LogoutRed,
                        modifier = Modifier.size(18.dp))
                    Text("Cerrar Sesión", color = LogoutRed,
                        fontWeight = FontWeight.SemiBold, fontSize = 12.sp,
                        modifier = Modifier.padding(start = 7.dp))
                }
            }
        }
    }

    if (passwordOpen) ChangePasswordDialog(
        saving = state.changingPassword, error = state.passwordError,
        saved = state.passwordChanged, onDismiss = { passwordOpen = false },
        onSave = onChangePassword)
    if (guideOpen) CaptureGuideDialog(onDismiss = { guideOpen = false })
    if (logoutOpen) AlertDialog(
        onDismissRequest = { logoutOpen = false },
        title = { Text("Cerrar sesión") },
        text = { Text("¿Quieres salir de tu cuenta en este dispositivo?") },
        confirmButton = { TextButton(onClick = { logoutOpen = false; onLogout() }) {
            Text("Cerrar sesión", color = LogoutRed)
        } },
        dismissButton = { TextButton(onClick = { logoutOpen = false }) { Text("Cancelar") } }
    )
}
