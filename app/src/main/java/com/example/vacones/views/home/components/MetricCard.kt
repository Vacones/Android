package com.example.vacones.views.home.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.vacones.ui.theme.Forest
import com.example.vacones.ui.theme.Ink
import com.example.vacones.ui.theme.Muted
import com.example.vacones.ui.theme.OutlineSoft

@Composable
fun MetricCard(label: String, value: String, caption: String, icon: ImageVector, modifier: Modifier = Modifier, attention: Boolean = false) {
    val accent = if (attention) Color(0xFFB04744) else Forest
    Column(
        modifier.height(123.dp).background(Color.White, RoundedCornerShape(13.dp))
            .border(1.dp, OutlineSoft, RoundedCornerShape(13.dp)).padding(12.dp),
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
            Text(label, color = Ink, fontSize = 11.sp, fontWeight = FontWeight.Medium, maxLines = 1)
            Icon(icon, contentDescription = null, tint = accent, modifier = Modifier.size(18.dp))
        }
        Column {
            Text(value, color = accent, fontWeight = FontWeight.Bold, fontSize = 25.sp, lineHeight = 27.sp)
            Text(caption, color = Muted, fontSize = 10.sp, lineHeight = 12.sp, maxLines = 2)
        }
    }
}
