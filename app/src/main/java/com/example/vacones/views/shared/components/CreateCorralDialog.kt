package com.example.vacones.views.shared.components

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.vacones.ui.theme.Forest
import com.example.vacones.ui.theme.Muted

/** Diálogo para crear un corral desde el inicio, Mi rancho o el registro de una vaca. */
@Composable
fun CreateCorralDialog(
    saving: Boolean,
    error: String?,
    onDismiss: () -> Unit,
    onCreate: (String) -> Unit
) {
    var name by rememberSaveable { mutableStateOf("") }
    AlertDialog(
        onDismissRequest = { if (!saving) onDismiss() },
        title = { Text("Nuevo corral") },
        text = {
            Column {
                Text("Usa un nombre que tu equipo reconozca en el rancho.", color = Muted, fontSize = 12.sp)
                Spacer(Modifier.height(10.dp))
                OutlinedTextField(name, { name = it.take(120) }, label = { Text("Nombre del corral") },
                    placeholder = { Text("Ej. Corral 2") }, singleLine = true, enabled = !saving,
                    keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Sentences),
                    modifier = Modifier.fillMaxWidth())
                if (error != null) {
                    Spacer(Modifier.height(8.dp))
                    Text(error, color = Color(0xFFB33F3F), fontSize = 12.sp)
                }
            }
        },
        confirmButton = {
            TextButton(onClick = { onCreate(name) }, enabled = !saving && name.isNotBlank()) {
                Text(if (saving) "Guardando…" else "Crear", color = Forest)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss, enabled = !saving) { Text("Cancelar", color = Muted) }
        }
    )
}
