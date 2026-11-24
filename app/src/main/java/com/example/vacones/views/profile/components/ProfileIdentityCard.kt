package com.example.vacones.views.profile.components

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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Agriculture
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.vacones.Domain.RanchDomain
import com.example.vacones.Domain.UserDomain
import com.example.vacones.ui.theme.Forest
import com.example.vacones.ui.theme.Ink
import com.example.vacones.ui.theme.OutlineSoft

@Composable
fun ProfileIdentityCard(user: UserDomain, ranch: RanchDomain?) {
    Column(Modifier.fillMaxWidth().clip(RoundedCornerShape(12.dp))
        .background(Color.White).border(1.dp, OutlineSoft, RoundedCornerShape(12.dp))) {
        Box(Modifier.fillMaxWidth().height(5.dp).background(Forest))
        Row(Modifier.fillMaxWidth().padding(horizontal = 15.dp, vertical = 17.dp),
            verticalAlignment = Alignment.CenterVertically) {
            val initials = user.fullName.trim().split(Regex("\\s+")).take(2)
                .mapNotNull { it.firstOrNull()?.uppercaseChar()?.toString() }.joinToString("")
            Box(Modifier.size(64.dp).background(Color(0xFFE8F2EA), CircleShape), contentAlignment = Alignment.Center) {
                Text(initials.ifEmpty { "?" }, color = Forest, fontWeight = FontWeight.Bold, fontSize = 22.sp)
                Box(Modifier.align(Alignment.BottomEnd).size(13.dp)
                    .background(Color.White, CircleShape).padding(2.dp).background(Color(0xFF37B46B), CircleShape))
            }
            Spacer(Modifier.width(13.dp))
            Column(Modifier.weight(1f)) {
                Text(user.fullName, color = Ink, fontWeight = FontWeight.Bold, fontSize = 17.sp,
                    maxLines = 1, overflow = TextOverflow.Ellipsis)
                Text(user.email, color = Forest, fontSize = 11.sp, maxLines = 1,
                    overflow = TextOverflow.Ellipsis)
                if (ranch != null) {
                    Text(roleLabel(ranch.role), color = Forest, fontSize = 10.sp,
                        fontWeight = FontWeight.SemiBold, modifier = Modifier.padding(top = 6.dp)
                            .background(Color(0xFFEAF5EC), RoundedCornerShape(5.dp))
                            .padding(horizontal = 6.dp, vertical = 3.dp))
                }
            }
        }
        Box(Modifier.fillMaxWidth().padding(horizontal = 15.dp).height(1.dp).background(OutlineSoft))
        Row(Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically) {
            Icon(Icons.Outlined.Agriculture, null, tint = Forest, modifier = Modifier.size(17.dp))
            Text(ranch?.name ?: "Sin rancho asignado", color = Ink, fontWeight = FontWeight.SemiBold,
                fontSize = 12.sp, maxLines = 1, overflow = TextOverflow.Ellipsis,
                modifier = Modifier.padding(start = 7.dp).weight(1f))
        }
    }
}

private fun roleLabel(role: String): String = when (role.lowercase()) {
    "owner" -> "Propietario"
    "admin" -> "Administrador"
    "member" -> "Miembro"
    "viewer" -> "Consulta"
    else -> role.replaceFirstChar { it.uppercase() }
}
