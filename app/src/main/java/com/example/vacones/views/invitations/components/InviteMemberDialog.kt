package com.example.vacones.views.invitations.components

import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.vacones.Domain.roleLabel
import com.example.vacones.ui.theme.Forest
import com.example.vacones.ui.theme.Muted
import com.example.vacones.ui.theme.OutlineSoft

@Composable
fun InviteMemberDialog(
    isOwner: Boolean,
    saving: Boolean,
    error: String?,
    onDismiss: () -> Unit,
    onSend: (String, String) -> Unit
) {
    var email by rememberSaveable { mutableStateOf("") }
    var role by rememberSaveable { mutableStateOf("worker") }
    var roleMenuOpen by remember { mutableStateOf(false) }
    val roles = if (isOwner) listOf("worker", "manager", "viewer") else listOf("worker", "viewer")
    AlertDialog(
        onDismissRequest = { if (!saving) onDismiss() },
        title = { Text("Invitar a tu equipo") },
        text = {
            Column {
                Text("La persona verá la invitación al iniciar sesión. Debe tener una cuenta registrada.",
                    color = Muted, fontSize = 12.sp)
                Spacer(Modifier.height(12.dp))
                OutlinedTextField(email, { email = it.take(254) }, label = { Text("Correo de su cuenta") },
                    enabled = !saving, singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                    modifier = Modifier.fillMaxWidth())
                Spacer(Modifier.height(11.dp))
                Text("Rol", color = Muted, fontSize = 11.sp)
                Box {
                    Text("${roleLabel(role)} ▾", modifier = Modifier.fillMaxWidth()
                        .border(1.dp, OutlineSoft, RoundedCornerShape(10.dp))
                        .clickable(enabled = !saving) { roleMenuOpen = true }.padding(12.dp))
                    DropdownMenu(expanded = roleMenuOpen, onDismissRequest = { roleMenuOpen = false }) {
                        roles.forEach { option ->
                            DropdownMenuItem(text = { Text(roleLabel(option)) }, onClick = {
                                role = option
                                roleMenuOpen = false
                            })
                        }
                    }
                }
                if (error != null) Text(error, color = Color(0xFFB33F3F), fontSize = 12.sp,
                    modifier = Modifier.padding(top = 10.dp))
            }
        },
        confirmButton = { TextButton(onClick = { onSend(email, role) }, enabled = !saving && email.isNotBlank()) {
            Text(if (saving) "Enviando…" else "Enviar invitación", color = Forest)
        } },
        dismissButton = { TextButton(onClick = onDismiss, enabled = !saving) { Text("Cancelar", color = Muted) } }
    )
}
