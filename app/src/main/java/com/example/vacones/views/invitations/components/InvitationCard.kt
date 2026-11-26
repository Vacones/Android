package com.example.vacones.views.invitations.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.vacones.Domain.InvitationDomain
import com.example.vacones.Domain.roleLabel
import com.example.vacones.ui.theme.Forest
import com.example.vacones.ui.theme.Ink
import com.example.vacones.ui.theme.Muted
import com.example.vacones.ui.theme.OutlineSoft

@Composable
fun InvitationCard(
    invitation: InvitationDomain,
    busy: Boolean,
    onAccept: () -> Unit,
    onDecline: () -> Unit
) {
    Column(Modifier.fillMaxWidth().background(Color.White, RoundedCornerShape(16.dp))
        .border(1.dp, OutlineSoft, RoundedCornerShape(16.dp)).padding(16.dp)) {
        Text(invitation.ranchName, color = Ink, fontSize = 16.sp, fontWeight = FontWeight.Bold)
        Text("Te invitó ${invitation.invitedByName} · Rol: ${roleLabel(invitation.role)}",
            color = Muted, fontSize = 12.sp, modifier = Modifier.padding(top = 4.dp))
        Spacer(Modifier.height(14.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(9.dp)) {
            OutlinedButton(onClick = onDecline, enabled = !busy, modifier = Modifier.weight(1f)) {
                Text("Rechazar", color = Forest)
            }
            Button(onClick = onAccept, enabled = !busy, modifier = Modifier.weight(1f),
                colors = ButtonDefaults.buttonColors(containerColor = Forest)) {
                Text(if (busy) "Espera…" else "Aceptar")
            }
        }
    }
}
