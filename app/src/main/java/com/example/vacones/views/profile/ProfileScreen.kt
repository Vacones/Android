package com.example.vacones.views.profile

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
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.Logout
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedTextField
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.vacones.presentation.viewmodel.ProfileUiState
import com.example.vacones.ui.theme.Forest
import com.example.vacones.ui.theme.Ink
import com.example.vacones.ui.theme.Muted
import com.example.vacones.Navigation.components.CaetecTopBar
import com.example.vacones.views.profile.components.ProfileIdentityCard
import com.example.vacones.views.profile.components.ProfileMetricCard
import java.text.NumberFormat
import java.time.Year
import java.util.Locale

private val ProfilePage = Color(0xFFF4F6F4)
private val LogoutRed = Color(0xFFB44949)

@Composable
fun ProfileScreen(
    state: ProfileUiState,
    onRefresh: () -> Unit,
    onHome: () -> Unit,
    onBeginEdit: () -> Unit,
    onSave: (String, String) -> Unit,
    onLogout: () -> Unit
) {
    var editing by remember { mutableStateOf(false) }
    Column(Modifier.fillMaxSize().background(ProfilePage).statusBarsPadding()) {
        CaetecTopBar(
            onBrandClick = onHome,
            onEdit = {
                if (state.user != null) {
                    onBeginEdit()
                    editing = true
                }
            }
        )
        Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(horizontal = 16.dp)) {
            Spacer(Modifier.height(16.dp))
            when {
                state.loading && state.user == null -> {
                    Box(Modifier.fillMaxWidth().height(220.dp), contentAlignment = Alignment.Center) {
                        CircularProgressIndicator(color = Forest)
                    }
                }
                state.error != null && state.user == null -> {
                    Text(state.error, color = Ink, fontSize = 13.sp)
                    Text("Reintentar", color = Forest, fontWeight = FontWeight.Bold,
                        modifier = Modifier.clickable(onClick = onRefresh).padding(vertical = 12.dp))
                }
                else -> state.user?.let { user ->
                    ProfileIdentityCard(user, state.ranch)
                    Spacer(Modifier.height(20.dp))
                    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                        Text("Rendimiento VACONES AI", color = Ink, fontWeight = FontWeight.Bold,
                            fontSize = 14.sp, modifier = Modifier.weight(1f))
                        Text("Ciclo Actual ${Year.now().value}", color = Forest, fontSize = 10.sp,
                            fontWeight = FontWeight.Medium)
                    }
                    Spacer(Modifier.height(11.dp))
                    val format = NumberFormat.getIntegerInstance(Locale.forLanguageTag("es-MX"))
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        ProfileMetricCard(
                            state.dashboard?.let { format.format(it.activeCows) } ?: "—",
                            "Vacas Monitoreadas", true, Modifier.weight(1f)
                        )
                        ProfileMetricCard(
                            state.dashboard?.let { format.format(it.completedAnalyses) } ?: "—",
                            "Diagnósticos IA", false, Modifier.weight(1f)
                        )
                    }
                    if (state.error != null) Text(state.error, color = Muted, fontSize = 11.sp,
                        modifier = Modifier.padding(top = 8.dp))
                    Spacer(Modifier.height(20.dp))
                    Row(
                        Modifier.fillMaxWidth().height(48.dp)
                            .background(Color(0xFFFFF6F6), RoundedCornerShape(9.dp))
                            .border(1.dp, Color(0xFFF2CECE), RoundedCornerShape(9.dp))
                            .clickable(onClick = onLogout),
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(Icons.AutoMirrored.Outlined.Logout, null, tint = LogoutRed)
                        Text("Cerrar Sesión", color = LogoutRed, fontWeight = FontWeight.SemiBold,
                            fontSize = 12.sp, modifier = Modifier.padding(start = 8.dp))
                    }
                }
            }
        }
    }
    if (editing && state.user != null) {
        EditProfileDialog(
            initialName = state.user.fullName,
            initialEmail = state.user.email,
            saving = state.saving,
            error = state.saveError,
            saved = state.saveSucceeded,
            onDismiss = { editing = false },
            onSave = onSave
        )
    }
}

@Composable
private fun EditProfileDialog(
    initialName: String,
    initialEmail: String,
    saving: Boolean,
    error: String?,
    saved: Boolean,
    onDismiss: () -> Unit,
    onSave: (String, String) -> Unit
) {
    var name by remember(initialName) { mutableStateOf(initialName) }
    var email by remember(initialEmail) { mutableStateOf(initialEmail) }
    LaunchedEffect(saved) { if (saved) onDismiss() }
    AlertDialog(
        onDismissRequest = { if (!saving) onDismiss() },
        title = { Text("Editar perfil") },
        text = {
            Column {
                OutlinedTextField(name, { name = it }, label = { Text("Nombre completo") },
                    singleLine = true, modifier = Modifier.fillMaxWidth())
                Spacer(Modifier.height(10.dp))
                OutlinedTextField(email, { email = it }, label = { Text("Correo electrónico") },
                    singleLine = true, modifier = Modifier.fillMaxWidth())
                if (error != null) Text(error, color = LogoutRed, fontSize = 12.sp,
                    modifier = Modifier.padding(top = 8.dp))
            }
        },
        confirmButton = { TextButton(onClick = { onSave(name, email) }, enabled = !saving) {
            Text(if (saving) "Guardando…" else "Guardar", color = Forest)
        } },
        dismissButton = { TextButton(onClick = onDismiss, enabled = !saving) { Text("Cancelar") } }
    )
}
