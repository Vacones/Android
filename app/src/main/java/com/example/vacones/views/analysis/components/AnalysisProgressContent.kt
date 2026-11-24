package com.example.vacones.views.analysis.components

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.vacones.presentation.viewmodel.AnalysisUiState
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive

private val waitingMessages = listOf(
    "Preparando todo para tu análisis…",
    "Revisando las fotografías…",
    "Analizando la condición corporal…",
    "Afinando el resultado…",
    "Casi todo listo…",
    "Gracias por esperar…",
    "Seguimos trabajando en tu análisis…"
)

@Composable
fun AnalysisProgressContent(state: AnalysisUiState) {
    var messageIndex by remember { mutableIntStateOf(0) }
    var visible by remember { mutableStateOf(true) }
    val messageAlpha by animateFloatAsState(
        targetValue = if (visible) 1f else 0f,
        animationSpec = tween(durationMillis = 250),
        label = "transición del mensaje de análisis"
    )

    // A complete pass takes about ten seconds; messages continue until the request finishes.
    LaunchedEffect(Unit) {
        while (isActive) {
            delay(1_200)
            visible = false
            delay(300)
            messageIndex = when {
                messageIndex < waitingMessages.lastIndex -> messageIndex + 1
                else -> waitingMessages.lastIndex - 1
            }
            visible = true
        }
    }

    Column(
        Modifier.fillMaxSize().background(Color(0xFFF0F8F1)).padding(19.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Column(
            Modifier.fillMaxWidth()
                .background(
                    Brush.verticalGradient(listOf(Color(0xFF0B3C24), Color(0xFF17623B))),
                    RoundedCornerShape(24.dp)
                )
                .padding(horizontal = 25.dp, vertical = 41.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Box(Modifier.size(82.dp).background(Color(0xFFDBF7E5), CircleShape),
                contentAlignment = Alignment.Center) {
                Icon(Icons.Outlined.AutoAwesome, null, tint = Color(0xFF0D512D),
                    modifier = Modifier.size(37.dp))
            }
            Spacer(Modifier.height(24.dp))
            Text("Analizando vaca", color = Color.White, fontWeight = FontWeight.Bold,
                fontSize = 23.sp, textAlign = TextAlign.Center)
            Spacer(Modifier.height(7.dp))
            Text(state.selectedCow?.displayName ?: "Tu vaca", color = Color(0xFFB8F4CC),
                fontWeight = FontWeight.SemiBold, fontSize = 15.sp, textAlign = TextAlign.Center)
            Spacer(Modifier.height(29.dp))
            Box(Modifier.fillMaxWidth().heightIn(min = 48.dp), contentAlignment = Alignment.Center) {
                Text(waitingMessages[messageIndex], color = Color(0xFFE4F5E8),
                    fontSize = 14.sp, lineHeight = 20.sp, textAlign = TextAlign.Center,
                    modifier = Modifier.alpha(messageAlpha))
            }
            Spacer(Modifier.height(26.dp))
            Box(Modifier.width(92.dp).height(3.dp)
                .background(Color(0xFF9AF4B9), RoundedCornerShape(10.dp)))
        }
        Spacer(Modifier.height(20.dp))
        Text("El resultado aparecerá aquí cuando termine el análisis.",
            color = Color(0xFF3A6349), fontSize = 11.sp, textAlign = TextAlign.Center)
    }
}
