package com.example.vacones.views.history.components

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.vacones.Domain.HistoryEntryDomain
import com.example.vacones.R
import com.example.vacones.ui.theme.Forest
import com.example.vacones.ui.theme.Ink
import com.example.vacones.ui.theme.Muted
import com.example.vacones.ui.theme.OutlineSoft
import com.example.vacones.views.shared.components.CowPhoto
import java.time.Duration
import java.time.Instant
import java.util.Locale

private val Alert = Color(0xFFB53635)
private val AlertBackground = Color(0xFFFCEBEC)

@Composable
fun HistoryAnalysisCard(entry: HistoryEntryDomain, ranchId: String?, photoRevision: Int,
    now: Instant = Instant.now()) {
    val alert = entry.needsAttention
    val shape = RoundedCornerShape(11.dp)
    Box(Modifier.fillMaxWidth().padding(horizontal = 16.dp).heightIn(min = 80.dp).clip(shape).background(Color.White).border(1.dp, if (alert) Color(0xFFE8C2C2) else OutlineSoft, shape)) {
        if (alert) Box(Modifier.align(Alignment.CenterStart).width(3.dp).height(84.dp).background(Alert))
        Row(
            Modifier.fillMaxWidth().padding(start = 12.dp, end = 12.dp, top = 13.dp, bottom = 13.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            CowPhoto(ranchId, entry.cowId, photoRevision,
                modifier = Modifier.size(46.dp).clip(RoundedCornerShape(8.dp))
                    .background(Brush.verticalGradient(listOf(Color(0xFFE4F1E6), Color(0xFFBED9C5))))
                    .border(1.dp, OutlineSoft, RoundedCornerShape(8.dp)),
                fallback = {
                    Image(painterResource(R.drawable.vacones_nav_cow), null,
                        colorFilter = ColorFilter.tint(Forest),
                        modifier = Modifier.size(30.dp).align(Alignment.Center))
                })
            Spacer(Modifier.width(10.dp))
            Column(Modifier.weight(1f)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(entry.cowName, color = Ink, fontSize = 13.sp, fontWeight = FontWeight.Bold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    Spacer(Modifier.width(4.dp))
                    Text("#${entry.earTag.removePrefix("#")}", color = Muted, fontSize = 9.sp, maxLines = 1)
                }
                Text(
                    listOfNotNull(entry.corralName, relativeTime(entry.createdAt, now)).joinToString(" • "),
                    color = Muted, fontSize = 10.sp, maxLines = 1, overflow = TextOverflow.Ellipsis
                )
            }
            Spacer(Modifier.width(6.dp))
            Column(horizontalAlignment = Alignment.End) {
                Row(verticalAlignment = Alignment.Bottom) {
                    Text(
                        entry.bcs?.let { String.format(Locale.US, "%.1f", it) } ?: "—",
                        color = if (alert) Alert else Ink,
                        fontSize = 20.sp, fontWeight = FontWeight.Bold, lineHeight = 22.sp
                    )
                    Text(" BCS", color = Muted, fontSize = 8.sp, modifier = Modifier.padding(bottom = 3.dp))
                }
                Spacer(Modifier.height(3.dp))
                val badge = when {
                    alert -> "● Atención"
                    entry.status == "completed" && entry.bcs != null && entry.bcs >= 3.5 -> "● Ideal"
                    entry.status == "completed" -> "● Óptimo"
                    entry.status == "failed" -> "● Error"
                    entry.status == "not_evaluable" -> "● No evaluable"
                    else -> "● Pendiente"
                }
                val badgeColor = if (alert || entry.status == "failed") Alert else Forest
                Text(
                    badge,
                    color = badgeColor,
                    fontSize = 9.sp,
                    fontWeight = FontWeight.SemiBold,
                    modifier = Modifier.background(if (badgeColor == Alert) AlertBackground else Color(0xFFE8F6EB), RoundedCornerShape(50))
                        .padding(horizontal = 6.dp, vertical = 2.dp)
                )
            }
        }
    }
}

private fun relativeTime(createdAt: Instant, now: Instant): String {
    val duration = Duration.between(createdAt, now)
    if (duration.isNegative) return "Ahora"
    return when {
        duration.toMinutes() < 1 -> "Ahora"
        duration.toHours() < 1 -> "Hace ${duration.toMinutes()} min"
        duration.toHours() == 1L -> "Hace 1 hora"
        duration.toDays() < 1 -> "Hace ${duration.toHours()} horas"
        duration.toDays() == 1L -> "Hace 1 día"
        else -> "Hace ${duration.toDays()} días"
    }
}
