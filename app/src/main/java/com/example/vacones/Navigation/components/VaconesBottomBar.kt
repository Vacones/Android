package com.example.vacones.Navigation.components

import androidx.compose.foundation.background
import androidx.compose.foundation.Image
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.PhotoCamera
import androidx.compose.material.icons.outlined.History
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.vacones.Navigation.Screen
import com.example.vacones.R
import com.example.vacones.ui.theme.Forest
import com.example.vacones.ui.theme.OutlineSoft

private val NavInk = Color(0xFF41493E)
private val CameraRing = Color(0xFF8DF4B7)

/** Shared five-tab bar from the Figma layout: 72 dp white base and a raised camera action. */
@Composable
fun VaconesBottomBar(selectedRoute: String?, onSelect: (Screen) -> Unit) {
    Box(
        modifier = Modifier.fillMaxWidth().background(Color.White).navigationBarsPadding().height(88.dp)
    ) {
        Box(
            modifier = Modifier.fillMaxWidth().height(72.dp).align(Alignment.BottomCenter)
                .background(Color.White)
                .drawBehind { drawLine(OutlineSoft, Offset.Zero, Offset(size.width, 0f), 1.dp.toPx()) }
        ) {
            Row(modifier = Modifier.fillMaxSize(), verticalAlignment = Alignment.CenterVertically) {
                NavTabItem(Screen.Home, "Inicio", selectedRoute == Screen.Home.route, Modifier.weight(1f), onSelect)
                NavTabItem(Screen.Cows, "Mi Ganado", selectedRoute == Screen.Cows.route, Modifier.weight(1f), onSelect)
                Spacer(Modifier.weight(1f))
                NavTabItem(Screen.History, "Historial", selectedRoute == Screen.History.route, Modifier.weight(1f), onSelect)
                NavTabItem(Screen.Settings, "Ajustes", selectedRoute == Screen.Settings.route, Modifier.weight(1f), onSelect)
            }
        }

        Column(
            modifier = Modifier.align(Alignment.TopCenter).width(78.dp)
                .selectable(selected = selectedRoute == Screen.Analyze.route, role = Role.Tab) {
                    onSelect(Screen.Analyze)
                },
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Box(
                modifier = Modifier.size(64.dp).shadow(5.dp, CircleShape)
                    .background(Forest, CircleShape).border(4.dp, CameraRing, CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Icon(Icons.Filled.PhotoCamera, contentDescription = null, tint = Color.White, modifier = Modifier.size(30.dp))
            }
            Text(
                "Analizar",
                color = Forest,
                fontSize = 11.sp,
                lineHeight = 12.sp,
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.Center
            )
        }
    }
}

@Composable
private fun NavTabItem(
    screen: Screen,
    label: String,
    selected: Boolean,
    modifier: Modifier,
    onSelect: (Screen) -> Unit
) {
    val tint = if (selected) Forest else NavInk
    Column(
        modifier = modifier.height(72.dp).selectable(selected = selected, role = Role.Tab) { onSelect(screen) },
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        when (screen) {
            Screen.Home -> Icon(Icons.Outlined.Home, null, modifier = Modifier.size(25.dp), tint = tint)
            Screen.Cows -> Image(
                painter = painterResource(R.drawable.vacones_nav_cow),
                contentDescription = null,
                colorFilter = ColorFilter.tint(tint),
                modifier = Modifier.size(23.dp)
            )
            Screen.History -> Icon(Icons.Outlined.History, null, modifier = Modifier.size(26.dp), tint = tint)
            Screen.Settings -> Icon(Icons.Outlined.Settings, null, modifier = Modifier.size(26.dp), tint = tint)
            else -> Unit
        }
        Text(
            label,
            color = tint,
            fontSize = 10.sp,
            lineHeight = 12.sp,
            fontWeight = if (selected) FontWeight.Bold else FontWeight.SemiBold,
            maxLines = 1,
            textAlign = TextAlign.Center
        )
    }
}
