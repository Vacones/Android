package com.example.vacones.views.home.components

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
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
import com.example.vacones.views.shared.components.CowPhoto
import java.time.Duration
import java.time.Instant
import java.util.Locale

@Composable
fun RecentActivityCard(entry: HistoryEntryDomain, ranchId: String?, photoRevision: Int) {
    val bcs = entry.bcs
    val attention = entry.needsAttention
    val border = if (attention) Color(0xFFEEB5B5) else Color(0xFFDDE6DF)
    val scoreColor = if (attention) Color(0xFFBD2727) else Ink
    Row(Modifier.fillMaxWidth().padding(bottom = 10.dp)
        .background(Color.White, RoundedCornerShape(14.dp))
        .border(1.dp, border, RoundedCornerShape(14.dp))
        .height(91.dp), verticalAlignment = Alignment.CenterVertically) {
        if (attention) Box(Modifier.width(4.dp).height(91.dp)
            .background(Color(0xFFBF2020), RoundedCornerShape(topStart = 14.dp, bottomStart = 14.dp)))
        CowPhoto(ranchId, entry.cowId, photoRevision,
            modifier = Modifier.padding(start = 13.dp).size(59.dp).clip(RoundedCornerShape(10.dp))
            .background(Brush.verticalGradient(listOf(Color(0xFFE4F1E6), Color(0xFFBED9C5)))),
            fallback = {
            Image(painterResource(R.drawable.vacones_nav_cow), null,
                colorFilter = ColorFilter.tint(Forest), modifier = Modifier.size(38.dp)
                    .align(Alignment.Center))
        })
        Column(Modifier.weight(1f).padding(start = 11.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(entry.cowName, color = Ink, fontSize = 15.sp,
                    fontWeight = FontWeight.Bold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                Text(" #${entry.earTag}", color = Muted, fontSize = 10.sp,
                    fontWeight = FontWeight.Bold, maxLines = 1)
            }
            Text("${entry.corralName ?: "Sin corral"} • ${relativeTime(entry.completedAt ?: entry.createdAt)}",
                color = Color(0xFF505B52), fontSize = 11.sp,
                maxLines = 1, overflow = TextOverflow.Ellipsis)
        }
        Column(Modifier.padding(end = 12.dp), horizontalAlignment = Alignment.End) {
            Row(verticalAlignment = Alignment.Bottom) {
                Text(bcs?.let { "%.2f".format(Locale.US, it) } ?: "—",
                    color = scoreColor, fontSize = 24.sp, fontWeight = FontWeight.Bold)
                Text(" BCS", color = Muted, fontSize = 10.sp,
                    modifier = Modifier.padding(bottom = 4.dp))
            }
            Text(if (attention) "● Atención" else "● En rango",
                color = if (attention) Color(0xFFB62626) else Color(0xFF007153),
                fontSize = 10.sp, fontWeight = FontWeight.Bold,
                modifier = Modifier.background(if (attention) Color(0xFFFFF0F0)
                    else Color(0xFFE9FFF2), RoundedCornerShape(13.dp))
                    .border(1.dp, if (attention) Color(0xFFF4B5B5)
                        else Color(0xFFA6ECCB), RoundedCornerShape(13.dp))
                    .padding(horizontal = 7.dp, vertical = 4.dp))
        }
    }
}

private fun relativeTime(date: Instant): String {
    val elapsed = Duration.between(date, Instant.now()).coerceAtLeast(Duration.ZERO)
    val minutes = elapsed.toMinutes()
    return when {
        minutes < 1 -> "Hace un momento"
        minutes < 60 -> "Hace $minutes ${if (minutes == 1L) "minuto" else "minutos"}"
        minutes < 1_440 -> {
            val hours = elapsed.toHours()
            "Hace $hours ${if (hours == 1L) "hora" else "horas"}"
        }
        else -> {
            val days = elapsed.toDays()
            "Hace $days ${if (days == 1L) "día" else "días"}"
        }
    }
}
