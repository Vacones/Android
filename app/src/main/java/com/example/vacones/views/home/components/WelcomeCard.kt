package com.example.vacones.views.home.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.vacones.ui.theme.ForestDark
import com.example.vacones.ui.theme.Ink
import com.example.vacones.ui.theme.Muted
import com.example.vacones.ui.theme.OutlineSoft

@Composable
fun WelcomeCard(firstName: String, analysisCount: Int) {
    Column(
        Modifier.fillMaxWidth().background(Color.White, RoundedCornerShape(13.dp))
            .border(1.dp, OutlineSoft, RoundedCornerShape(13.dp)).padding(16.dp)
    ) {
        Text("PANEL VETERINARIO", color = ForestDark, fontWeight = FontWeight.Bold, fontSize = 10.sp, letterSpacing = 1.sp)
        Text("Hola, $firstName", color = Ink, fontWeight = FontWeight.Bold, fontSize = 21.sp, modifier = Modifier.padding(top = 7.dp))
        Text(
            "El rancho está listo para inspección. $analysisCount análisis completados registrados.",
            color = Muted, fontSize = 12.sp, lineHeight = 17.sp, modifier = Modifier.padding(top = 4.dp)
        )
    }
}
