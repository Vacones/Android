package com.example.vacones.views.home.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material.icons.outlined.Agriculture
import androidx.compose.material.icons.outlined.AccountCircle
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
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
import com.example.vacones.Domain.RanchDomain
import com.example.vacones.ui.theme.Forest
import com.example.vacones.ui.theme.Ink
import com.example.vacones.ui.theme.Muted

@Composable
fun HomeHeader(
    ranches: List<RanchDomain>,
    selectedRanch: RanchDomain?,
    onSelectRanch: (String) -> Unit,
    onOpenProfile: () -> Unit
) {
    var expanded by remember { mutableStateOf(false) }
    Row(verticalAlignment = Alignment.CenterVertically) {
        Box(Modifier.size(38.dp).background(Forest, RoundedCornerShape(10.dp)), contentAlignment = Alignment.Center) {
            Icon(Icons.Outlined.Agriculture, contentDescription = null, tint = Color.White, modifier = Modifier.size(24.dp))
        }
        Spacer(Modifier.width(9.dp))
        Column(Modifier.weight(1f).clickable(enabled = ranches.size > 1) { expanded = true }) {
            Text("VACONES AI", color = Ink, fontWeight = FontWeight.Black, fontSize = 15.sp)
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(selectedRanch?.name ?: "Sin rancho", color = Muted, fontSize = 11.sp, maxLines = 1)
                if (ranches.size > 1) Icon(
                    Icons.Filled.ArrowDropDown, contentDescription = "Cambiar rancho",
                    tint = Muted, modifier = Modifier.size(17.dp)
                )
            }
            DropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
                ranches.forEach { ranch ->
                    DropdownMenuItem(text = { Text(ranch.name) }, onClick = {
                        expanded = false
                        onSelectRanch(ranch.id)
                    })
                }
            }
        }
        Box(
            Modifier.size(38.dp).background(Color(0xFFE8EEE9), CircleShape).clickable(onClick = onOpenProfile),
            contentAlignment = Alignment.Center
        ) {
            Icon(Icons.Outlined.AccountCircle, contentDescription = "Perfil", tint = Forest, modifier = Modifier.size(32.dp))
        }
    }
}
