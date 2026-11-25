package com.example.vacones.views.login

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.unit.dp
import com.example.vacones.presentation.viewmodel.AuthUiState
import com.example.vacones.views.login.components.BrandHeader
import com.example.vacones.views.login.components.LoginFooter
import com.example.vacones.views.login.components.LoginForm
import com.example.vacones.ui.theme.Forest
import com.example.vacones.ui.theme.Page

@Composable
fun LoginScreen(state: AuthUiState, onLogin: (String, String, Boolean) -> Unit, onRegister: () -> Unit) {
    var email by rememberSaveable { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var rememberSession by rememberSaveable { mutableStateOf(true) }
    val focusManager = LocalFocusManager.current

    Box(
        modifier = Modifier.fillMaxSize().background(Page)
            .windowInsetsPadding(WindowInsets.safeDrawing).imePadding(),
        contentAlignment = Alignment.Center
    ) {
        when {
            state.checkingSession || state.user != null -> CircularProgressIndicator(color = Forest)
            else -> Column(
                modifier = Modifier.fillMaxWidth().verticalScroll(rememberScrollState())
                    .padding(horizontal = 22.dp, vertical = 36.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                BrandHeader()
                Spacer(Modifier.height(30.dp))
                LoginForm(
                    email = email,
                    onEmailChange = { email = it },
                    password = password,
                    onPasswordChange = { password = it },
                    rememberSession = rememberSession,
                    onRememberSessionChange = { rememberSession = it },
                    loading = state.loading,
                    error = state.error,
                    onSubmit = {
                        focusManager.clearFocus()
                        onLogin(email, password, rememberSession)
                    }
                )
                Spacer(Modifier.height(25.dp))
                LoginFooter(onRegister = onRegister)
            }
        }
    }
}
