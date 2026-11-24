package com.example.vacones.views.cows.components

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.History
import androidx.compose.material3.Icon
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

private val Warning = Color(0xFFB84A1A)
private val SoftWarning = Color(0xFFFFF5E6)

@Composable
fun CowListCard(
    cow: CowDomain,
    ranchId: String?,
    photoRevision: Int,
    assessments: List<CowAssessmentDomain>?,
    assessmentPending: Boolean,
    assessmentFailed: Boolean,
    onClick: () -> Unit
) {
    val latest = assessments?.firstOrNull()
    val delta = if (assessments != null && assessments.size > 1)
        assessments[0].bcs - assessments[1].bcs else null
    val low = latest != null && latest.bcs <= 2.75
    val high = latest != null && latest.bcs > 3.75
    val accent = if (low || high) Warning else Color(0xFF007153)
    val cardBorder = if (low || high) Color(0xFFFFD796) else Color(0xFFC9D5D0)
    Column(Modifier.fillMaxWidth().padding(horizontal = 17.dp, vertical = 7.dp)
        .background(Color.White, RoundedCornerShape(16.dp))
        .border(1.dp, cardBorder, RoundedCornerShape(16.dp))
        .clickable(onClick = onClick).padding(horizontal = 14.dp, vertical = 14.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            CowPhoto(ranchId, cow.id, photoRevision,
                modifier = Modifier.size(77.dp).clip(RoundedCornerShape(11.dp))
                .background(Brush.verticalGradient(listOf(Color(0xFFE1F0E8), Color(0xFFBFDCC7)))),
                fallback = {
                Image(painterResource(R.drawable.vacones_nav_cow), null,
                    colorFilter = ColorFilter.tint(Forest),
                    modifier = Modifier.size(45.dp).align(Alignment.Center))
                Text("Sin foto", color = Forest, fontSize = 8.sp, fontWeight = FontWeight.Bold,
                    modifier = Modifier.align(Alignment.BottomEnd)
                        .background(Color.White.copy(alpha = 0.90f), RoundedCornerShape(topStart = 7.dp))
                        .padding(horizontal = 5.dp, vertical = 3.dp))
            })
            Column(Modifier.weight(1f).padding(start = 11.dp, end = 4.dp)) {
                Text(cow.displayName, color = Ink, fontSize = 16.sp,
                    fontWeight = FontWeight.Bold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text("#${cow.earTag}", color = Ink, fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.background(Color(0xFFEAF0FA), RoundedCornerShape(5.dp))
                            .padding(horizontal = 5.dp, vertical = 3.dp))
                    Text(" · ${if (cow.status == "archived") "Archivada" else "Activa"}",
                        color = Muted, fontSize = 10.sp, maxLines = 1)
                }
                Text(cow.corralName ?: "Sin corral", color = Color(0xFF505B52),
                    fontSize = 11.sp, maxLines = 1, overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.padding(top = 5.dp))
            }
            Column(horizontalAlignment = Alignment.End) {
                if (latest != null) {
                    Text("● BCS ${formatBcs(latest.bcs)}", color = accent,
                        fontSize = 11.sp, fontWeight = FontWeight.Bold,
                        modifier = Modifier.background(if (low || high) SoftWarning else Color(0xFFE8FFF3),
                            RoundedCornerShape(14.dp)).border(1.dp,
                            if (low || high) Color(0xFFFFD588) else Color(0xFF9CE8C4),
                            RoundedCornerShape(14.dp)).padding(horizontal = 8.dp, vertical = 5.dp))
                    Text(when {
                        low -> "Delgada · Revisar"
                        high -> "BCS alto · Revisar"
                        else -> "En rango"
                    }, color = accent, fontSize = 9.sp, fontWeight = FontWeight.SemiBold,
                        modifier = Modifier.padding(top = 3.dp))
                } else Text(if (assessmentPending) "Cargando BCS…" else if (assessmentFailed)
                    "BCS no disponible" else "Sin BCS", color = Muted, fontSize = 9.sp)
            }
        }
        Spacer(Modifier.height(11.dp))
        Box(Modifier.fillMaxWidth().height(1.dp).background(Color(0xFFDDE3E0)))
        Spacer(Modifier.height(8.dp))
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(Icons.Outlined.History, null, tint = Muted, modifier = Modifier.size(13.dp))
            Text(latest?.let { formatAssessmentDate(it.assessedAt) } ?: "Sin análisis guardado",
                color = Color(0xFF525C54), fontSize = 10.sp,
                modifier = Modifier.padding(start = 3.dp).weight(1f), maxLines = 1)
            if (delta != null) {
                val changeColor = if (delta < -0.01) Warning else if (delta > 0.01) Color(0xFF007153) else Muted
                Text(if (kotlin.math.abs(delta) < 0.01) "→ Estable"
                    else (if (delta > 0) "↗ +" else "↘ ") + formatBcs(delta) + " BCS",
                    color = changeColor, fontSize = 10.sp, fontWeight = FontWeight.SemiBold,
                    modifier = Modifier.background(if (delta < -0.01) SoftWarning else Color(0xFFE8FFF3),
                        RoundedCornerShape(5.dp)).padding(horizontal = 6.dp, vertical = 3.dp))
            }
        }
    }
}

internal fun formatBcs(value: Double) = "%.2f".format(Locale.US, value)

internal fun formatAssessmentDate(value: String): String = runCatching {
    OffsetDateTime.parse(value).format(DateTimeFormatter.ofPattern("d MMM yyyy, h:mm a",
        Locale.forLanguageTag("es-MX")))
}.getOrElse { value.take(10) }
