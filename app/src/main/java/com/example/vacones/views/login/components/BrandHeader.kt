package com.example.vacones.views.login.components

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.vacones.R
import com.example.vacones.ui.theme.Forest
import com.example.vacones.ui.theme.ForestDark
import com.example.vacones.ui.theme.Mint
import com.example.vacones.ui.theme.Muted

@Composable
fun BrandHeader(modifier: Modifier = Modifier) {
    Column(modifier = modifier, horizontalAlignment = Alignment.CenterHorizontally) {
        Image(
            painter = painterResource(R.drawable.vacones_figma_logo),
            contentDescription = "Logo de Vacones",
            modifier = Modifier.size(70.dp)
        )
        Spacer(Modifier.height(16.dp))
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Text("VACONES AI", color = ForestDark, fontSize = 27.sp, fontWeight = FontWeight.ExtraBold)
        }
        Spacer(Modifier.height(7.dp))
        Text("Plataforma Inteligente de Condición Corporal Bovina", color = Muted, fontSize = 13.sp, textAlign = TextAlign.Center)
    }
}
