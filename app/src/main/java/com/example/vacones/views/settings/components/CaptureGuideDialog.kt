package com.example.vacones.views.settings.components

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.vacones.ui.theme.Forest
import com.example.vacones.ui.theme.Ink

@Composable
fun CaptureGuideDialog(onDismiss: () -> Unit) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Guía de captura") },
        text = {
            Column {
                Text("Para obtener un análisis claro:", color = Ink,
                    fontWeight = FontWeight.SemiBold, fontSize = 13.sp)
                Spacer(Modifier.height(12.dp))
                Text("1. Selecciona la vaca correcta antes de comenzar.", fontSize = 12.sp)
                Spacer(Modifier.height(8.dp))
                Text("2. Encuadra la grupa completa desde atrás, sin cortar la columna, las ancas ni los isquiones.",
                    fontSize = 12.sp)
                Spacer(Modifier.height(8.dp))
                Text("3. Busca luz uniforme y evita sombras, lodo u objetos que tapen al animal.",
                    fontSize = 12.sp)
                Spacer(Modifier.height(8.dp))
                Text("4. Toma tres fotos nítidas de la misma vaca y después pulsa Analizar.",
                    fontSize = 12.sp)
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) { Text("Entendido", color = Forest) }
        }
    )
}
