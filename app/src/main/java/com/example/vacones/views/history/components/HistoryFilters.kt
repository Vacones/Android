package com.example.vacones.views.history.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.vacones.presentation.viewmodel.HistoryFilter
import com.example.vacones.ui.theme.Forest
import com.example.vacones.ui.theme.Ink
import com.example.vacones.ui.theme.Muted
import com.example.vacones.ui.theme.OutlineSoft

private val Alert = Color(0xFFB53635)

@Composable
fun HistoryFilters(
    query: String,
    selected: HistoryFilter,
    total: Int,
    onQuery: (String) -> Unit,
    onFilter: (HistoryFilter) -> Unit
) {
    OutlinedTextField(
        value = query,
        onValueChange = onQuery,
        modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp).height(52.dp),
        singleLine = true,
        leadingIcon = { Icon(Icons.Outlined.Search, contentDescription = null, tint = Muted) },
        placeholder = { Text("Buscar (#MX-...), nombre o fecha...", color = Muted, fontSize = 12.sp) },
        shape = RoundedCornerShape(12.dp),
        colors = TextFieldDefaults.colors(
            focusedContainerColor = Color.White, unfocusedContainerColor = Color.White,
            focusedIndicatorColor = Forest, unfocusedIndicatorColor = OutlineSoft
        )
    )
    Spacer(Modifier.height(14.dp))
    Row(
        Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()).padding(horizontal = 16.dp),
        horizontalArrangement = Arrangement.spacedBy(7.dp), verticalAlignment = Alignment.CenterVertically
    ) {
        FilterChip("Todos ($total)", selected == HistoryFilter.ALL, Forest) { onFilter(HistoryFilter.ALL) }
        FilterChip("Esta semana", selected == HistoryFilter.THIS_WEEK, Forest) { onFilter(HistoryFilter.THIS_WEEK) }
        FilterChip("● Atención requerida", selected == HistoryFilter.ATTENTION, Alert) { onFilter(HistoryFilter.ATTENTION) }
    }
    Spacer(Modifier.height(18.dp))
}

@Composable
private fun FilterChip(label: String, selected: Boolean, accent: Color, onClick: () -> Unit) {
    val shape = RoundedCornerShape(50)
    Text(
        label,
        modifier = Modifier.background(if (selected) accent else Color.White, shape)
            .border(1.dp, if (selected) accent else if (accent == Alert) Color(0xFFE7B7B7) else OutlineSoft, shape)
            .clickable(onClick = onClick).padding(horizontal = 13.dp, vertical = 7.dp),
        color = if (selected) Color.White else if (accent == Alert) Alert else Ink,
        fontSize = 11.sp,
        fontWeight = FontWeight.SemiBold,
        maxLines = 1
    )
}
