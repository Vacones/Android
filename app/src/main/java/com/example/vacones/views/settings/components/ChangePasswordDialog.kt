package com.example.vacones.views.settings.components

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.vacones.ui.theme.Forest

@Composable
fun ChangePasswordDialog(
    saving: Boolean,
    error: String?,
    saved: Boolean,
    onDismiss: () -> Unit,
    onSave: (String, String, String) -> Unit
) {
    var current by remember { mutableStateOf("") }
    var next by remember { mutableStateOf("") }
    var confirmation by remember { mutableStateOf("") }
    LaunchedEffect(saved) { if (saved) onDismiss() }
    AlertDialog(
        onDismissRequest = { if (!saving) onDismiss() },
        title = { Text("Cambiar contraseña") },
        text = {
            Column {
                Text("Usa al menos 12 caracteres para tu nueva contraseña.", fontSize = 12.sp)
                Spacer(Modifier.height(10.dp))
                OutlinedTextField(current, { current = it },
                    label = { Text("Contraseña actual") }, singleLine = true,
                    visualTransformation = PasswordVisualTransformation(),
                    enabled = !saving, modifier = Modifier.fillMaxWidth())
                Spacer(Modifier.height(7.dp))
                OutlinedTextField(next, { next = it },
                    label = { Text("Nueva contraseña") }, singleLine = true,
                    visualTransformation = PasswordVisualTransformation(),
                    enabled = !saving, modifier = Modifier.fillMaxWidth())
                Spacer(Modifier.height(7.dp))
                OutlinedTextField(confirmation, { confirmation = it },
                    label = { Text("Confirmar nueva contraseña") }, singleLine = true,
                    visualTransformation = PasswordVisualTransformation(),
                    enabled = !saving, modifier = Modifier.fillMaxWidth())
                if (error != null) Text(error, color = Color(0xFFB44949), fontSize = 11.sp,
                    modifier = Modifier.fillMaxWidth())
            }
        },
        confirmButton = {
            TextButton(onClick = { onSave(current, next, confirmation) }, enabled = !saving) {
                Text(if (saving) "Guardando…" else "Cambiar contraseña", color = Forest)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss, enabled = !saving) { Text("Cancelar") }
        }
    )
}
