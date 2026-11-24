package com.example.vacones.Navigation.components

import androidx.compose.foundation.background
import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.vacones.ui.theme.Ink
import com.example.vacones.ui.theme.OutlineSoft
import com.example.vacones.R

/** Encabezado CAETEC compartido por Perfil e Historial. */
@Composable
fun CaetecTopBar(onBrandClick: () -> Unit, onEdit: (() -> Unit)? = null) {
    Row(
        Modifier.fillMaxWidth().height(56.dp).background(Color.White).padding(horizontal = 16.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(Modifier.clickable(onClick = onBrandClick).padding(vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically) {
            Image(painterResource(R.drawable.caetec_tractor), contentDescription = "CAETEC",
                modifier = Modifier.size(25.dp))
            Text("CAETEC", color = Ink, fontWeight = FontWeight.Bold, fontSize = 17.sp,
                modifier = Modifier.padding(start = 8.dp))
        }
        Spacer(Modifier.weight(1f))
        if (onEdit != null) {
            Row(
                Modifier.background(Color(0xFFF4F7F4), RoundedCornerShape(8.dp))
                    .clickable(onClick = onEdit).padding(horizontal = 11.dp, vertical = 7.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(Icons.Outlined.Edit, null, tint = Ink, modifier = Modifier.size(14.dp))
                Text("Editar", color = Ink, fontSize = 11.sp, fontWeight = FontWeight.Medium,
                    modifier = Modifier.padding(start = 5.dp))
            }
        }
    }
    Box(Modifier.fillMaxWidth().height(1.dp).background(OutlineSoft))
}
