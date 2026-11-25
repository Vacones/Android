package com.example.vacones.views.setup

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material.icons.outlined.Agriculture
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.Fence
import androidx.compose.material.icons.outlined.GroupAdd
import androidx.compose.material.icons.outlined.Pets
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.vacones.presentation.viewmodel.SetupStep
import com.example.vacones.presentation.viewmodel.SetupUiState
import com.example.vacones.ui.theme.Forest
import com.example.vacones.ui.theme.Ink
import com.example.vacones.ui.theme.Mint
import com.example.vacones.ui.theme.Muted
import com.example.vacones.ui.theme.OutlineSoft
import com.example.vacones.ui.theme.Page

private val ErrorRed = Color(0xFFB33F3F)

@Composable
fun SetupScreen(
    state: SetupUiState,
    userEmail: String,
    canCancel: Boolean,
    onGoTo: (SetupStep) -> Unit,
    onBack: () -> Boolean,
    onCreateRanch: (String) -> Unit,
    onJoin: (String) -> Unit,
    onCheckInvitations: () -> Unit,
    onCreateCorral: (String) -> Unit,
    onCreateCow: (String, String) -> Unit,
    onFinish: (analyzeCowId: String?) -> Unit,
    onCancel: () -> Unit,
    onLogout: () -> Unit
) {
    // En la primera configuración, Atrás en la elección cierra la app como cualquier pantalla inicial.
    BackHandler(enabled = state.step != SetupStep.CHOOSE || canCancel) {
        if (!onBack()) {
            when {
                state.step == SetupStep.DONE -> onFinish(null)
                canCancel && state.step == SetupStep.CHOOSE -> onCancel()
            }
        }
    }
    Column(
        Modifier.fillMaxSize().background(Page).windowInsetsPadding(WindowInsets.safeDrawing).imePadding()
            .verticalScroll(rememberScrollState()).padding(horizontal = 20.dp, vertical = 18.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            if (state.step == SetupStep.CREATE_RANCH || state.step == SetupStep.JOIN ||
                (state.step == SetupStep.CHOOSE && canCancel)) {
                Icon(Icons.AutoMirrored.Outlined.ArrowBack, "Regresar", tint = Ink,
                    modifier = Modifier.size(26.dp).clickable(enabled = !state.working) {
                        if (!onBack()) onCancel()
                    })
                Spacer(Modifier.width(10.dp))
            }
            Text("VACONES AI", color = Ink, fontWeight = FontWeight.Black, fontSize = 15.sp,
                modifier = Modifier.weight(1f))
            if (state.step == SetupStep.CHOOSE && !canCancel) {
                TextButton(onClick = onLogout) { Text("Cerrar sesión", color = Muted, fontSize = 12.sp) }
            }
        }
        Spacer(Modifier.height(18.dp))
        if (state.step in listOf(SetupStep.CREATE_RANCH, SetupStep.CORRAL, SetupStep.COW) ||
            (state.step == SetupStep.DONE && !state.joined)) {
            SetupProgress(state.step)
            Spacer(Modifier.height(20.dp))
        }
        when (state.step) {
            SetupStep.CHOOSE -> ChooseStep(canCancel, onGoTo)
            SetupStep.CREATE_RANCH -> CreateRanchStep(state, onCreateRanch)
            SetupStep.JOIN -> JoinStep(state, userEmail, onJoin, onCheckInvitations)
            SetupStep.CORRAL -> CorralStep(state, onCreateCorral) { onGoTo(SetupStep.COW) }
            SetupStep.COW -> CowStep(state, onCreateCow) { onGoTo(SetupStep.DONE) }
            SetupStep.DONE -> DoneStep(state, onFinish)
        }
    }
}

@Composable
private fun SetupProgress(step: SetupStep) {
    val current = when (step) {
        SetupStep.CREATE_RANCH -> 0
        SetupStep.CORRAL -> 1
        SetupStep.COW -> 2
        else -> 3
    }
    Row(verticalAlignment = Alignment.CenterVertically) {
        listOf("Rancho", "Corral", "Vaca").forEachIndexed { index, label ->
            val done = index < current
            val active = index == current
            Box(Modifier.size(26.dp).background(if (done || active) Forest else OutlineSoft, CircleShape),
                contentAlignment = Alignment.Center) {
                Text(if (done) "✓" else "${index + 1}", color = if (done || active) Color.White else Muted,
                    fontSize = 12.sp, fontWeight = FontWeight.Bold)
            }
            Text(label, color = if (active) Ink else Muted, fontSize = 12.sp,
                fontWeight = if (active) FontWeight.Bold else FontWeight.Normal,
                modifier = Modifier.padding(start = 6.dp, end = 6.dp))
            if (index < 2) Box(Modifier.weight(1f).height(2.dp).background(if (done) Forest else OutlineSoft))
        }
    }
}

@Composable
private fun StepHeader(icon: ImageVector, title: String, subtitle: String) {
    Box(Modifier.size(64.dp).background(Mint, CircleShape), contentAlignment = Alignment.Center) {
        Icon(icon, null, tint = Forest, modifier = Modifier.size(34.dp))
    }
    Spacer(Modifier.height(14.dp))
    Text(title, color = Ink, fontSize = 22.sp, fontWeight = FontWeight.Bold)
    Spacer(Modifier.height(6.dp))
    Text(subtitle, color = Muted, fontSize = 13.sp, lineHeight = 18.sp)
    Spacer(Modifier.height(18.dp))
}

@Composable
private fun SetupCard(content: @Composable ColumnScope.() -> Unit) {
    Column(Modifier.fillMaxWidth().background(Color.White, RoundedCornerShape(16.dp))
        .border(1.dp, OutlineSoft, RoundedCornerShape(16.dp)).padding(16.dp), content = content)
}

@Composable
private fun ErrorText(error: String?) {
    if (error != null) {
        Spacer(Modifier.height(10.dp))
        Text(error, color = ErrorRed, fontSize = 12.sp)
    }
}

@Composable
private fun PrimaryButton(text: String, enabled: Boolean, onClick: () -> Unit) {
    Button(onClick = onClick, enabled = enabled,
        colors = ButtonDefaults.buttonColors(containerColor = Forest),
        shape = RoundedCornerShape(12.dp), modifier = Modifier.fillMaxWidth().height(50.dp)) {
        Text(text, fontWeight = FontWeight.Bold)
    }
}

@Composable
private fun ChooseStep(canCancel: Boolean, onGoTo: (SetupStep) -> Unit) {
    StepHeader(Icons.Outlined.Agriculture,
        if (canCancel) "Agregar otro rancho" else "Configura tu rancho",
        "Tus vacas, corrales y análisis se guardan dentro de un rancho. Elige cómo quieres empezar.")
    ChoiceCard(Icons.Outlined.Agriculture, "Crear un rancho",
        "Soy dueño o encargado y voy a registrar el rancho, sus corrales y sus vacas.") {
        onGoTo(SetupStep.CREATE_RANCH)
    }
    Spacer(Modifier.height(12.dp))
    ChoiceCard(Icons.Outlined.GroupAdd, "Unirme a un rancho",
        "Alguien de mi equipo ya lo creó y me compartió un código.") {
        onGoTo(SetupStep.JOIN)
    }
}

@Composable
private fun ChoiceCard(icon: ImageVector, title: String, body: String, onClick: () -> Unit) {
    Row(Modifier.fillMaxWidth().background(Color.White, RoundedCornerShape(16.dp))
        .border(1.dp, OutlineSoft, RoundedCornerShape(16.dp)).clickable(onClick = onClick).padding(16.dp),
        verticalAlignment = Alignment.CenterVertically) {
        Box(Modifier.size(46.dp).background(Forest, RoundedCornerShape(12.dp)), contentAlignment = Alignment.Center) {
            Icon(icon, null, tint = Color.White, modifier = Modifier.size(26.dp))
        }
        Column(Modifier.weight(1f).padding(start = 14.dp)) {
            Text(title, color = Ink, fontSize = 16.sp, fontWeight = FontWeight.Bold)
            Text(body, color = Muted, fontSize = 12.sp, lineHeight = 16.sp)
        }
    }
}

@Composable
private fun CreateRanchStep(state: SetupUiState, onCreate: (String) -> Unit) {
    var name by rememberSaveable { mutableStateOf("") }
    StepHeader(Icons.Outlined.Agriculture, "¿Cómo se llama tu rancho?",
        "Quedarás como dueño. Después podrás invitar a tu equipo desde Ajustes.")
    SetupCard {
        OutlinedTextField(name, { name = it.take(120) }, label = { Text("Nombre del rancho") },
            placeholder = { Text("Ej. Rancho El Roble") }, singleLine = true, enabled = !state.working,
            keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Words),
            modifier = Modifier.fillMaxWidth())
        ErrorText(state.error)
        Spacer(Modifier.height(14.dp))
        PrimaryButton(if (state.working) "Creando…" else "Crear rancho", !state.working && name.isNotBlank()) {
            onCreate(name)
        }
    }
}

@Composable
private fun JoinStep(state: SetupUiState, userEmail: String, onJoin: (String) -> Unit, onCheck: () -> Unit) {
    var code by rememberSaveable { mutableStateOf("") }
    StepHeader(Icons.Outlined.GroupAdd, "Únete a tu equipo",
        "Pide el código al dueño o encargado. Lo encuentra en Ajustes, en Mi rancho.")
    if (!state.codesUnavailable) {
        SetupCard {
            OutlinedTextField(code, { code = it.uppercase().filter { c -> c.isLetterOrDigit() }.take(8) },
                label = { Text("Código de 8 caracteres") }, placeholder = { Text("Ej. K7MP4QX2") },
                singleLine = true, enabled = !state.working,
                textStyle = androidx.compose.ui.text.TextStyle(fontFamily = FontFamily.Monospace,
                    fontSize = 18.sp, letterSpacing = 3.sp),
                keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Characters),
                modifier = Modifier.fillMaxWidth())
            ErrorText(state.error)
            Spacer(Modifier.height(14.dp))
            PrimaryButton(if (state.working) "Revisando…" else "Unirme", !state.working && code.length == 8) {
                onJoin(code)
            }
        }
        Spacer(Modifier.height(16.dp))
    }
    SetupCard {
        Text("¿No tienes código?", color = Ink, fontWeight = FontWeight.Bold, fontSize = 14.sp)
        Spacer(Modifier.height(6.dp))
        Text("El dueño también puede agregarte desde Mi rancho con tu correo:", color = Muted, fontSize = 12.sp)
        Text(userEmail, color = Ink, fontWeight = FontWeight.SemiBold, fontSize = 14.sp,
            modifier = Modifier.padding(vertical = 6.dp))
        if (state.codesUnavailable) ErrorText(state.error)
        if (state.noInvitationYet) Text("Todavía no te han agregado a ningún rancho.", color = Muted,
            fontSize = 12.sp, modifier = Modifier.padding(top = 4.dp))
        Spacer(Modifier.height(10.dp))
        OutlinedButton(onClick = onCheck, enabled = !state.working, modifier = Modifier.fillMaxWidth()) {
            Text("Ya me agregaron, revisar", color = Forest)
        }
    }
}

@Composable
private fun CorralStep(state: SetupUiState, onCreate: (String) -> Unit, onSkip: () -> Unit) {
    var name by rememberSaveable { mutableStateOf("") }
    StepHeader(Icons.Outlined.Fence, "Crea tu primer corral",
        "Los corrales te ayudan a encontrar a cada vaca y a filtrar tu ganado. Puedes agregar más después.")
    SetupCard {
        OutlinedTextField(name, { name = it.take(120) }, label = { Text("Nombre del corral") },
            placeholder = { Text("Ej. Corral 1 o Vacas en ordeña") }, singleLine = true,
            enabled = !state.working,
            keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Sentences),
            modifier = Modifier.fillMaxWidth())
        ErrorText(state.error)
        Spacer(Modifier.height(14.dp))
        PrimaryButton(if (state.working) "Guardando…" else "Crear corral", !state.working && name.isNotBlank()) {
            onCreate(name)
        }
        TextButton(onClick = onSkip, enabled = !state.working, modifier = Modifier.align(Alignment.CenterHorizontally)) {
            Text("Omitir por ahora", color = Muted)
        }
    }
}

@Composable
private fun CowStep(state: SetupUiState, onCreate: (String, String) -> Unit, onSkip: () -> Unit) {
    var earTag by rememberSaveable { mutableStateOf("") }
    var name by rememberSaveable { mutableStateOf("") }
    StepHeader(Icons.Outlined.Pets, "Registra tu primera vaca",
        "Con el arete identificas a la vaca en cada análisis. Los demás datos se pueden llenar después en su ficha.")
    SetupCard {
        OutlinedTextField(earTag, { earTag = it.take(100) }, label = { Text("Arete o número *") },
            placeholder = { Text("Ej. MX-104") }, singleLine = true, enabled = !state.working,
            modifier = Modifier.fillMaxWidth())
        Spacer(Modifier.height(10.dp))
        OutlinedTextField(name, { name = it.take(120) }, label = { Text("Nombre (opcional)") },
            placeholder = { Text("Ej. Margarita") }, singleLine = true, enabled = !state.working,
            keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Words),
            modifier = Modifier.fillMaxWidth())
        state.corral?.let {
            Text("Quedará en ${it.name}.", color = Muted, fontSize = 12.sp,
                modifier = Modifier.padding(top = 8.dp))
        }
        ErrorText(state.error)
        Spacer(Modifier.height(14.dp))
        PrimaryButton(if (state.working) "Guardando…" else "Registrar vaca", !state.working && earTag.isNotBlank()) {
            onCreate(earTag, name)
        }
        TextButton(onClick = onSkip, enabled = !state.working, modifier = Modifier.align(Alignment.CenterHorizontally)) {
            Text("Omitir por ahora", color = Muted)
        }
    }
}

@Composable
private fun DoneStep(state: SetupUiState, onFinish: (String?) -> Unit) {
    Column(Modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally) {
        Icon(Icons.Outlined.CheckCircle, null, tint = Forest, modifier = Modifier.size(72.dp))
        Spacer(Modifier.height(12.dp))
        Text(if (state.joined) "Ya eres parte de ${state.ranch?.name.orEmpty()}" else "Tu rancho está listo",
            color = Ink, fontSize = 22.sp, fontWeight = FontWeight.Bold, textAlign = TextAlign.Center)
        Spacer(Modifier.height(6.dp))
        Text(if (state.joined) "Ya puedes ver las vacas del rancho y analizar su condición corporal."
            else "Así quedó tu configuración:", color = Muted, fontSize = 13.sp, textAlign = TextAlign.Center)
    }
    Spacer(Modifier.height(18.dp))
    if (!state.joined) {
        SetupCard {
            SummaryRow("Rancho", state.ranch?.name)
            SummaryRow("Corral", state.corral?.name)
            SummaryRow("Vaca", state.cow?.displayName)
        }
        Spacer(Modifier.height(18.dp))
    }
    val cow = state.cow
    if (cow != null) {
        PrimaryButton("Analizar a ${cow.displayName} ahora", true) { onFinish(cow.id) }
        Spacer(Modifier.height(8.dp))
        OutlinedButton(onClick = { onFinish(null) }, modifier = Modifier.fillMaxWidth()) {
            Text("Ir al inicio", color = Forest)
        }
    } else {
        PrimaryButton("Ir al inicio", true) { onFinish(null) }
    }
}

@Composable
private fun SummaryRow(label: String, value: String?) {
    Row(Modifier.fillMaxWidth().padding(vertical = 6.dp), verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp)) {
        Text(if (value != null) "✓" else "○", color = if (value != null) Forest else Muted,
            fontWeight = FontWeight.Bold, modifier = Modifier.width(16.dp))
        Text(label, color = Muted, fontSize = 13.sp, modifier = Modifier.width(60.dp))
        Text(value ?: "Lo puedes agregar después", color = if (value != null) Ink else Muted,
            fontSize = 13.sp, fontWeight = if (value != null) FontWeight.SemiBold else FontWeight.Normal)
    }
}
