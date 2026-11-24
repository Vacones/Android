package com.example.vacones.views.cows.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.CalendarToday
import androidx.compose.material.icons.outlined.LocalOffer
import androidx.compose.material.icons.outlined.Timeline
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.res.painterResource
import com.example.vacones.Domain.CowAssessmentDomain
import com.example.vacones.Domain.CowDomain
import com.example.vacones.R
import com.example.vacones.ui.theme.Forest
import com.example.vacones.ui.theme.Ink
import com.example.vacones.ui.theme.Muted
import com.example.vacones.views.shared.components.CowPhoto
import java.time.OffsetDateTime
import java.time.format.DateTimeFormatter
import java.util.Locale

private val Border = Color(0xFFCCD8C9)
private val PaleBlue = Color(0xFFEEF3FF)

@Composable
fun CowProfileContent(
    cow: CowDomain,
    ranchId: String?,
    photoRevision: Int,
    assessments: List<CowAssessmentDomain>
) {
    Column(Modifier.fillMaxWidth().padding(horizontal = 16.dp)) {
        Spacer(Modifier.height(15.dp))
        Column(Modifier.fillMaxWidth().background(Color.White, RoundedCornerShape(13.dp))
            .border(1.dp, Border, RoundedCornerShape(13.dp)).padding(bottom = 14.dp)) {
            ProfileHero(cow, ranchId, photoRevision)
            Column(Modifier.padding(horizontal = 14.dp)) {
                Spacer(Modifier.height(13.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    MetricTile("Raza", cow.breed ?: "Holstein Friesian", "✿", Modifier.weight(1f))
                    MetricTile("Edad", cow.ageMonths?.let { "${it / 12}a, ${it % 12}m" }
                        ?: "Sin dato", "▦", Modifier.weight(1f))
                }
                Spacer(Modifier.height(8.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    MetricTile("Peso actual", cow.weightKg?.let { "${java.text.DecimalFormat("0.#").format(it)} kg" }
                        ?: "Sin dato", "⚖", Modifier.weight(1f))
                    MetricTile("Días en leche (DEL)", cow.daysInMilk?.let { "$it días" } ?: "Sin dato",
                        "◉", Modifier.weight(1f))
                }
                Spacer(Modifier.height(8.dp))
                Row(Modifier.fillMaxWidth().background(PaleBlue, RoundedCornerShape(8.dp))
                    .border(1.dp, Border, RoundedCornerShape(8.dp))
                    .padding(horizontal = 12.dp, vertical = 11.dp),
                    verticalAlignment = Alignment.CenterVertically) {
                    Text("▦  Asignación", color = Color(0xFF465146), fontSize = 10.sp,
                        fontWeight = FontWeight.SemiBold, modifier = Modifier.weight(1f))
                    Text(cow.corralName ?: "Sin corral", color = Ink, fontSize = 12.sp,
                        fontWeight = FontWeight.Bold)
                }
            }
        }
        Spacer(Modifier.height(15.dp))
        CurrentBcsCard(assessments)
        Spacer(Modifier.height(15.dp))
        TrendCard(assessments)
        if (!cow.notes.isNullOrBlank()) {
            Spacer(Modifier.height(15.dp))
            Column(Modifier.fillMaxWidth().background(Color.White, RoundedCornerShape(12.dp))
                .border(1.dp, Border, RoundedCornerShape(12.dp)).padding(15.dp)) {
                Text("Notas", color = Ink, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                Text(cow.notes, color = Muted, fontSize = 12.sp)
            }
        }
        Spacer(Modifier.height(18.dp))
    }
}

@Composable
private fun ProfileHero(cow: CowDomain, ranchId: String?, photoRevision: Int) {
    Box(Modifier.fillMaxWidth().height(216.dp).clip(RoundedCornerShape(topStart = 12.dp,
        topEnd = 12.dp)).background(Brush.verticalGradient(listOf(
        Color(0xFFECF5ED), Color(0xFFB9D9BE), Color(0xFF2C4F36))))) {
        CowPhoto(ranchId, cow.id, photoRevision, modifier = Modifier.fillMaxWidth().height(216.dp),
            fallback = {
                Image(painterResource(R.drawable.vacones_nav_cow), null,
                    colorFilter = ColorFilter.tint(Color(0xFF658F69)),
                    modifier = Modifier.size(140.dp).align(Alignment.Center))
            })
        Text("● ${if (cow.status == "archived") "Archivada" else "Activa"}",
            color = Forest, fontSize = 10.sp, fontWeight = FontWeight.Bold,
            modifier = Modifier.align(Alignment.TopStart).padding(12.dp)
                .background(Color.White.copy(alpha = 0.94f), RoundedCornerShape(20.dp))
                .padding(horizontal = 9.dp, vertical = 6.dp))
        Text("#${cow.earTag}", color = Color.White, fontSize = 10.sp,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.align(Alignment.TopEnd).padding(12.dp)
                .background(Ink.copy(alpha = 0.78f), RoundedCornerShape(8.dp))
                .padding(horizontal = 8.dp, vertical = 6.dp))
        Column(Modifier.align(Alignment.BottomStart).padding(13.dp)) {
            Text("ARETE OFICIAL", color = Color.White.copy(alpha = 0.88f),
                fontWeight = FontWeight.Bold, fontSize = 9.sp)
            Text(cow.displayName, color = Color.White, fontSize = 22.sp,
                fontWeight = FontWeight.Bold)
        }
    }
}

@Composable
private fun MetricTile(label: String, value: String, symbol: String, modifier: Modifier = Modifier) {
    Column(modifier.height(74.dp).background(PaleBlue, RoundedCornerShape(8.dp))
        .border(1.dp, Border, RoundedCornerShape(8.dp))
        .padding(horizontal = 10.dp, vertical = 9.dp), verticalArrangement = Arrangement.SpaceBetween) {
        Text("$symbol $label", color = Color(0xFF455248), fontWeight = FontWeight.SemiBold,
            fontSize = 10.sp, maxLines = 2, lineHeight = 11.sp)
        Text(value, color = Ink, fontWeight = FontWeight.Bold,
            fontSize = if (value == "Sin dato") 13.sp else 15.sp, maxLines = 2, lineHeight = 17.sp)
    }
}

@Composable
private fun CurrentBcsCard(records: List<CowAssessmentDomain>) {
    val latest = records.firstOrNull()
    val low = latest != null && latest.bcs <= 2.75
    val high = latest != null && latest.bcs > 3.75
    val statusColor = if (low || high) Color(0xFFB84A1A) else Color(0xFF007153)
    Column(Modifier.fillMaxWidth().background(Color.White, RoundedCornerShape(13.dp))
        .border(1.dp, Border, RoundedCornerShape(13.dp)).padding(15.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(Icons.Outlined.Timeline, null, tint = Forest, modifier = Modifier.size(18.dp))
            Text("Condición Corporal Actual", color = Ink, fontSize = 16.sp,
                fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f).padding(start = 6.dp),
                lineHeight = 18.sp)
            Text(latest?.let { "Último análisis: ${shortDate(it.assessedAt)}" } ?: "Sin análisis",
                color = Color(0xFF4B554B), fontSize = 9.sp,
                fontWeight = FontWeight.SemiBold)
        }
        Spacer(Modifier.height(10.dp))
        Box(Modifier.fillMaxWidth().height(1.dp).background(Color(0xFFDCE4DD)))
        Spacer(Modifier.height(12.dp))
        Text("PUNTAJE BCS (ESCALA 1–5)", color = Color(0xFF4E5B50),
            fontSize = 10.sp, fontWeight = FontWeight.Bold)
        Row(verticalAlignment = Alignment.Bottom) {
            Text(latest?.let { formatBcs(it.bcs) } ?: "—", color = Forest,
                fontSize = 36.sp, fontWeight = FontWeight.Bold)
            Text(" / 5.0", color = Color(0xFF455046), fontSize = 16.sp,
                modifier = Modifier.padding(bottom = 5.dp))
            Spacer(Modifier.weight(1f))
            if (latest != null) Text(if (low || high) "● Revisar" else "● En rango",
                color = statusColor, fontSize = 10.sp, fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(bottom = 7.dp)
                    .background(if (low || high) Color(0xFFFFF5E6) else Color(0xFFE8FFF3),
                        RoundedCornerShape(18.dp))
                    .border(1.dp, if (low || high) Color(0xFFFFD588) else Color(0xFF91E8BE),
                        RoundedCornerShape(18.dp)).padding(horizontal = 9.dp, vertical = 5.dp))
        }
        Spacer(Modifier.height(14.dp))
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Text("Delgada\n(1.0)", color = Color(0xFF4D584F), fontSize = 9.sp, lineHeight = 10.sp)
            Text("Rango de referencia\n(3.0–3.5)", color = Forest, fontSize = 9.sp,
                fontWeight = FontWeight.Bold, lineHeight = 10.sp)
            Text("BCS alto\n(5.0)", color = Color(0xFF4D584F), fontSize = 9.sp, lineHeight = 10.sp)
        }
        Spacer(Modifier.height(5.dp))
        BcsRangeBar(latest?.bcs)
        Spacer(Modifier.height(14.dp))
        Box(Modifier.fillMaxWidth().height(1.dp).background(Color(0xFFDCE4DD)))
        Spacer(Modifier.height(9.dp))
        Row {
            Column(Modifier.weight(1f)) {
                Text("Evaluaciones", color = Muted, fontSize = 10.sp)
                Text("${records.size}", color = Ink, fontSize = 17.sp, fontWeight = FontWeight.Bold)
            }
            Column(Modifier.weight(1f)) {
                Text("Cambio reciente", color = Muted, fontSize = 10.sp)
                val delta = if (records.size > 1) records[0].bcs - records[1].bcs else null
                Text(delta?.let { (if (it > 0) "+" else "") + formatBcs(it) } ?: "—",
                    color = Ink, fontSize = 17.sp, fontWeight = FontWeight.Bold)
            }
        }
    }
}

@Composable
private fun BcsRangeBar(score: Double?) {
    Canvas(Modifier.fillMaxWidth().height(13.dp)) {
        drawRoundRect(Color(0xFFE6EEFF), cornerRadius = androidx.compose.ui.geometry.CornerRadius(7.dp.toPx()))
        drawRect(Color(0xFFA9F1CE), topLeft = androidx.compose.ui.geometry.Offset(size.width * 0.49f, 0f),
            size = androidx.compose.ui.geometry.Size(size.width * 0.14f, size.height))
        score?.let {
            val x = (size.width * ((it - 1.0) / 4.0).toFloat()).coerceIn(5.dp.toPx(), size.width - 5.dp.toPx())
            drawCircle(Forest, 5.dp.toPx(), androidx.compose.ui.geometry.Offset(x, size.height / 2))
        }
    }
}

@Composable
private fun TrendCard(records: List<CowAssessmentDomain>) {
    Column(Modifier.fillMaxWidth().background(Color.White, RoundedCornerShape(13.dp))
        .border(1.dp, Border, RoundedCornerShape(13.dp)).padding(15.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text("Evolución BCS en el Tiempo", color = Ink, fontSize = 16.sp,
                fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
            Icon(Icons.Outlined.Timeline, null, tint = Muted, modifier = Modifier.size(19.dp))
        }
        Text("Trayectoria según evaluaciones guardadas", color = Muted, fontSize = 10.sp)
        Spacer(Modifier.height(13.dp))
        if (records.size < 2) {
            Box(Modifier.fillMaxWidth().height(135.dp).background(Color(0xFFF3F8F4),
                RoundedCornerShape(8.dp)), contentAlignment = Alignment.Center) {
                Text("La gráfica aparecerá después de dos evaluaciones.",
                    color = Muted, fontSize = 11.sp)
            }
        } else {
            val delta = records[0].bcs - records[1].bcs
            Text(if (delta > 0) "↗  El BCS subió ${formatBcs(delta)} desde el análisis anterior."
                else if (delta < 0) "↘  El BCS bajó ${formatBcs(-delta)} desde el análisis anterior."
                else "→  El BCS se mantiene estable.",
                color = Color(0xFF007153), fontSize = 10.sp, fontWeight = FontWeight.SemiBold,
                modifier = Modifier.fillMaxWidth().background(Color(0xFFE7FFF2),
                    RoundedCornerShape(8.dp)).padding(10.dp))
            Spacer(Modifier.height(16.dp))
            BcsTrendChart(records)
        }
    }
}

private fun shortDate(value: String): String = runCatching {
    OffsetDateTime.parse(value).format(DateTimeFormatter.ofPattern("d MMM", Locale.forLanguageTag("es-MX")))
}.getOrElse { value.take(10) }
