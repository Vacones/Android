package com.example.vacones.views.profile.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.vacones.ui.theme.Forest
import com.example.vacones.ui.theme.Ink
import com.example.vacones.ui.theme.Muted
import com.example.vacones.ui.theme.OutlineSoft
import com.example.vacones.R

@Composable
fun ProfileMetricCard(value: String, label: String, cows: Boolean, modifier: Modifier = Modifier) {
    Column(modifier.height(106.dp).background(Color.White, RoundedCornerShape(10.dp))
        .border(1.dp, OutlineSoft, RoundedCornerShape(10.dp)).padding(13.dp)) {
        Image(painterResource(if (cows) R.drawable.profile_eye else R.drawable.profile_diagnostics),
            contentDescription = null, modifier = Modifier.height(18.dp))
        Text(value, color = if (cows) Ink else Color(0xFF00450D), fontWeight = FontWeight.Bold, fontSize = 23.sp,
            modifier = Modifier.padding(top = 3.dp))
        Text(label, color = Muted, fontSize = 10.sp, maxLines = 1)
    }
}
