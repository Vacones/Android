package com.example.vacones.views.history.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.TrendingUp
import androidx.compose.material.icons.outlined.InsertChartOutlined
import androidx.compose.material.icons.outlined.Refresh
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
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
import com.example.vacones.ui.theme.OutlineSoft

@Composable
fun HistoryHeader(
    ranches: List<RanchDomain>,
    selectedRanch: RanchDomain?,
    monthlyCount: Int,
    onSelectRanch: (String) -> Unit,
    loading: Boolean,
    onRefresh: () -> Unit
) {
    var menuOpen by remember { mutableStateOf(false) }
    Column(Modifier.fillMaxWidth().padding(horizontal = 16.dp)) {
        Spacer(Modifier.height(18.dp))
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            Text("Historial de Análisis", color = Forest, fontSize = 24.sp,
                lineHeight = 29.sp, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
            IconButton(onClick = onRefresh, enabled = !loading,
                modifier = Modifier.size(38.dp).background(Color(0xFFEAF6ED), RoundedCornerShape(10.dp))) {
                Icon(Icons.Outlined.Refresh, contentDescription = "Actualizar historial de análisis",
                    tint = Forest, modifier = Modifier.size(20.dp))
            }
        }
        Text("VACONES AI • Diagnósticos de\nCondición Corporal", color = Color(0xFF454B47), fontSize = 13.sp, lineHeight = 17.sp, fontWeight = FontWeight.SemiBold)
        if (ranches.size > 1) {
            Text(selectedRanch?.name ?: "Elegir rancho", color = Forest, fontSize = 11.sp,
                modifier = Modifier.clickable { menuOpen = true }.padding(top = 5.dp))
            DropdownMenu(expanded = menuOpen, onDismissRequest = { menuOpen = false }) {
                ranches.forEach { ranch ->
                    DropdownMenuItem(text = { Text(ranch.name) }, onClick = {
                        menuOpen = false
                        onSelectRanch(ranch.id)
                    })
                }
            }
        }
        Spacer(Modifier.height(20.dp))
        Row(
            Modifier.fillMaxWidth().background(Color.White, RoundedCornerShape(12.dp))
                .border(1.dp, OutlineSoft, RoundedCornerShape(12.dp))
                .padding(horizontal = 16.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                Icons.Outlined.InsertChartOutlined, contentDescription = null, tint = Forest,
                modifier = Modifier.size(42.dp).background(Color(0xFFE5F4E5), RoundedCornerShape(10.dp)).padding(10.dp)
            )
            Spacer(Modifier.width(14.dp))
            Text("$monthlyCount análisis este mes", color = Ink, fontSize = 13.sp, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
            Icon(
                Icons.AutoMirrored.Outlined.TrendingUp, contentDescription = null, tint = Forest,
                modifier = Modifier.size(38.dp).background(Color(0xFFEAF9EC), RoundedCornerShape(19.dp)).padding(9.dp)
            )
        }
        Spacer(Modifier.height(14.dp))
    }
}
