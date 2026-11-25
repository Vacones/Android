package com.example.vacones.views.tutorial

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Agriculture
import androidx.compose.material.icons.outlined.CameraAlt
import androidx.compose.material.icons.outlined.Insights
import androidx.compose.material.icons.outlined.Pets
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.vacones.ui.theme.Forest
import com.example.vacones.ui.theme.Ink
import com.example.vacones.ui.theme.Mint
import com.example.vacones.ui.theme.Muted
import com.example.vacones.ui.theme.OutlineSoft
import com.example.vacones.ui.theme.Page
import kotlinx.coroutines.launch

private data class TutorialPage(val icon: ImageVector, val title: String, val body: String, val tips: List<String>)

private val pages = listOf(
    TutorialPage(
        Icons.Outlined.Pets, "Condición corporal con tres fotos",
        "Vacones estima el BCS de cada vaca a partir de tres fotos traseras y lo guarda en su ficha.",
        listOf(
            "El resultado va de 2.25 a 3.75 en pasos de 0.25.",
            "Puedes tomar las fotos con la cámara o elegirlas de la galería.",
            "Cada análisis queda en el historial de la vaca."
        )
    ),
    TutorialPage(
        Icons.Outlined.Agriculture, "Primero organiza tu rancho",
        "Todo se guarda dentro de un rancho, así tu equipo ve las mismas vacas.",
        listOf(
            "Crea tu rancho, o únete al de tu equipo con el código que te compartan.",
            "Agrega tus corrales para ubicar a cada vaca.",
            "Registra cada vaca con su número de arete."
        )
    ),
    TutorialPage(
        Icons.Outlined.CameraAlt, "Cómo tomar las fotos",
        "La foto es lo que más cambia el resultado. Tómala siempre de la misma forma.",
        listOf(
            "Párate detrás de la vaca y encuadra toda la grupa, de la cadera a la cola.",
            "Busca luz pareja y evita sombras fuertes, lodo u objetos enfrente.",
            "Toma tres fotos de la misma vaca. La app promedia las tres."
        )
    ),
    TutorialPage(
        Icons.Outlined.Insights, "Cómo leer el resultado",
        "Verás el BCS estimado y un margen de más o menos 0.25 puntos.",
        listOf(
            "Una vaca con BCS de 2.75 o menos se marca como flaca para que la revises.",
            "Pulsa Guardar en ficha para que el resultado cuente en su historial.",
            "Es una herramienta de apoyo y no sustituye la valoración del veterinario."
        )
    )
)

@Composable
fun TutorialScreen(onFinish: () -> Unit) {
    val pager = rememberPagerState { pages.size }
    val scope = rememberCoroutineScope()
    val last = pager.currentPage == pages.lastIndex

    Column(
        Modifier.fillMaxSize().background(Page).windowInsetsPadding(WindowInsets.safeDrawing)
            .padding(horizontal = 22.dp, vertical = 16.dp)
    ) {
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            Text("VACONES AI", color = Ink, fontWeight = FontWeight.Black, fontSize = 15.sp,
                modifier = Modifier.weight(1f))
            if (!last) TextButton(onClick = onFinish) { Text("Omitir", color = Muted) }
        }
        HorizontalPager(state = pager, modifier = Modifier.weight(1f).fillMaxWidth()) { index ->
            TutorialPageContent(pages[index])
        }
        Row(Modifier.fillMaxWidth().padding(vertical = 14.dp), horizontalArrangement = Arrangement.Center) {
            pages.indices.forEach { index ->
                Box(Modifier.padding(horizontal = 4.dp).size(if (index == pager.currentPage) 10.dp else 8.dp)
                    .background(if (index == pager.currentPage) Forest else OutlineSoft, CircleShape))
            }
        }
        Button(
            onClick = {
                if (last) onFinish()
                else scope.launch { pager.animateScrollToPage(pager.currentPage + 1) }
            },
            colors = ButtonDefaults.buttonColors(containerColor = Forest),
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier.fillMaxWidth().height(52.dp)
        ) {
            Text(if (last) "Comenzar" else "Siguiente", fontWeight = FontWeight.Bold)
        }
    }
}

@Composable
private fun TutorialPageContent(page: TutorialPage) {
    Column(
        Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(top = 24.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(Modifier.size(96.dp).background(Mint, CircleShape), contentAlignment = Alignment.Center) {
            Icon(page.icon, contentDescription = null, tint = Forest, modifier = Modifier.size(50.dp))
        }
        Spacer(Modifier.height(26.dp))
        Text(page.title, color = Ink, fontSize = 23.sp, fontWeight = FontWeight.Bold,
            textAlign = TextAlign.Center)
        Spacer(Modifier.height(10.dp))
        Text(page.body, color = Muted, fontSize = 14.sp, lineHeight = 20.sp, textAlign = TextAlign.Center)
        Spacer(Modifier.height(24.dp))
        Column(
            Modifier.fillMaxWidth().background(Color.White, RoundedCornerShape(16.dp)).padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            page.tips.forEachIndexed { index, tip ->
                Row(verticalAlignment = Alignment.Top) {
                    Box(Modifier.size(24.dp).background(Forest, CircleShape), contentAlignment = Alignment.Center) {
                        Text("${index + 1}", color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    }
                    Spacer(Modifier.width(10.dp))
                    Text(tip, color = Ink, fontSize = 13.sp, lineHeight = 18.sp, modifier = Modifier.weight(1f))
                }
            }
        }
    }
}
