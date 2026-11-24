package com.example.vacones.views.analysis.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

@Composable
fun CameraGuidesOverlay() {
    Canvas(Modifier.fillMaxSize().padding(12.dp)) {
        val arm = 18.dp.toPx()
        val width = 2.dp.toPx()
        val w = size.width
        val h = size.height
        val mint = Color(0xFF9AF4B9)
        listOf(
            Offset(0f, 0f) to Offset(arm, 0f), Offset(0f, 0f) to Offset(0f, arm),
            Offset(w, 0f) to Offset(w - arm, 0f), Offset(w, 0f) to Offset(w, arm),
            Offset(0f, h) to Offset(arm, h), Offset(0f, h) to Offset(0f, h - arm),
            Offset(w, h) to Offset(w - arm, h), Offset(w, h) to Offset(w, h - arm)
        ).forEach { (from, to) -> drawLine(mint, from, to, width) }
    }
}
