package com.example.vacones.Navigation

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.vacones.Navigation.components.VaconesBottomBar
import com.example.vacones.data.local.AppPreferences
import com.example.vacones.presentation.viewmodel.AuthViewModel
import com.example.vacones.presentation.viewmodel.AnalysisViewModel
import com.example.vacones.presentation.viewmodel.CowsViewModel
import com.example.vacones.presentation.viewmodel.HomeViewModel
import com.example.vacones.presentation.viewmodel.HistoryViewModel
import com.example.vacones.presentation.viewmodel.InvitationViewModel
import com.example.vacones.presentation.viewmodel.ProfileViewModel
import com.example.vacones.presentation.viewmodel.RanchViewModel
import com.example.vacones.presentation.viewmodel.SettingsViewModel
import com.example.vacones.presentation.viewmodel.SetupViewModel
import com.example.vacones.ui.theme.Forest
import com.example.vacones.ui.theme.Page
import com.example.vacones.views.login.LoginScreen
import com.example.vacones.views.analysis.AnalysisScreen
import com.example.vacones.views.cows.CowsScreen
import com.example.vacones.views.home.HomeScreen
import com.example.vacones.views.history.HistoryScreen
import com.example.vacones.views.invitations.InvitationsScreen
import com.example.vacones.views.profile.ProfileScreen
import com.example.vacones.views.ranch.RanchScreen
import com.example.vacones.views.register.RegisterScreen
import com.example.vacones.views.settings.SettingsScreen
import com.example.vacones.views.setup.SetupScreen
import com.example.vacones.views.tutorial.TutorialScreen

@Composable
fun VaconesNavGraph(auth: AuthViewModel) {
    val navController = rememberNavController()
    val context = LocalContext.current
    val prefs = remember { AppPreferences(context) }
    var pendingScanCow by remember { mutableStateOf<Pair<String, String>?>(null) }
    var pendingNewCow by remember { mutableStateOf(false) }
    val authState = auth.state.value
    val currentRoute by navController.currentBackStackEntryAsState()
    val selectedRoute = currentRoute?.destination?.route
    val returnToHome = {
        if (!navController.popBackStack(Screen.Home.route, inclusive = false)) {
            navController.navigate(Screen.Home.route) { launchSingleTop = true }
        }
    }
    val openTab: (Screen) -> Unit = { screen ->
        navController.navigate(screen.route) {
            popUpTo(Screen.Home.route) { saveState = true }
            launchSingleTop = true
            restoreState = true
        }
    }
    // Limpia la pila para que Atrás no regrese a pantallas de otra sesión o de la configuración.
    val resetTo: (Screen) -> Unit = { screen ->
        navController.navigate(screen.route) {
            popUpTo(navController.graph.id) { inclusive = false }
            launchSingleTop = true
        }
    }
    val goHome = {
        resetTo(Screen.Home)
        if (pendingScanCow != null) openTab(Screen.Analyze)
    }

    // Decide la primera pantalla: tutorial, inicio de sesión, configurar rancho o inicio.
    LaunchedEffect(authState.checkingSession, authState.user?.id, authState.hasRanch) {
        if (authState.checkingSession) return@LaunchedEffect
        when {
            authState.user == null -> if (selectedRoute != Screen.Register.route) {
                resetTo(if (prefs.tutorialSeen) Screen.Login else Screen.Tutorial)
            }
            authState.hasRanch == false -> resetTo(Screen.Setup)
            authState.hasRanch == true -> goHome()
        }
    }

    Scaffold(
        modifier = Modifier.fillMaxSize().background(Page),
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        bottomBar = {
            if (authState.user != null && (Screen.tabs.any { it.route == selectedRoute } || selectedRoute == Screen.Profile.route)) {
                VaconesBottomBar(
                    selectedRoute = selectedRoute,
                    onSelect = { screen ->
                        if (screen.route != selectedRoute) {
                            if (selectedRoute == Screen.Profile.route && screen == Screen.Home) {
                                returnToHome()
                            } else {
                                openTab(screen)
                            }
                        }
                    }
                )
            }
        }
    ) { padding ->
        NavHost(
            navController = navController,
            startDestination = Screen.Gate.route,
            modifier = Modifier.fillMaxSize().padding(padding)
        ) {
            composable(Screen.Gate.route) {
                Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator(color = Forest)
                }
            }
            composable(Screen.Tutorial.route) {
                TutorialScreen(onFinish = {
                    prefs.tutorialSeen = true
                    if (authState.user == null) resetTo(Screen.Login) else navController.popBackStack()
                })
            }
            composable(Screen.Login.route) {
                LoginScreen(state = authState, onLogin = auth::login, onRegister = {
                    auth.clearError()
                    navController.navigate(Screen.Register.route) { launchSingleTop = true }
                })
            }
            composable(Screen.Register.route) {
                RegisterScreen(state = authState, onRegister = auth::register, onBackToLogin = {
                    auth.clearError()
                    if (!navController.popBackStack()) resetTo(Screen.Login)
                })
            }
            composable(Screen.Setup.route) {
                val setup: SetupViewModel = viewModel()
                // Si ya tiene un rancho, la configuración se puede cancelar y al terminar se vuelve al inicio.
                val addingAnother = authState.hasRanch == true
                SetupScreen(
                    state = setup.state.value,
                    userEmail = authState.user?.email.orEmpty(),
                    canCancel = addingAnother,
                    onGoTo = setup::goTo,
                    onBack = setup::back,
                    onCreateRanch = setup::createRanch,
                    onOpenInvitations = { navController.navigate(Screen.Invitations.route) { launchSingleTop = true } },
                    onCreateCorral = setup::createCorral,
                    onCreateCow = setup::createCow,
                    onFinish = { cowId ->
                        val ranchId = setup.state.value.ranch?.id
                        if (cowId != null && ranchId != null) pendingScanCow = ranchId to cowId
                        if (addingAnother) goHome() else auth.ranchReady()
                    },
                    onCancel = { navController.popBackStack() },
                    onLogout = auth::logout
                )
            }
            composable(Screen.Home.route) {
                val home: HomeViewModel = viewModel()
                LaunchedEffect(Unit) { home.onShown() }
                HomeScreen(
                    userName = authState.user?.fullName.orEmpty(),
                    state = home.state.value,
                    onRefresh = home::refresh,
                    onSelectRanch = home::selectRanch,
                    onOpenProfile = { navController.navigate(Screen.Profile.route) },
                    onOpenHistory = { navController.navigate(Screen.History.route) { launchSingleTop = true } },
                    onSetupRanch = { navController.navigate(Screen.Setup.route) { launchSingleTop = true } },
                    onCreateCorral = home::createCorral,
                    onClearCorralError = home::clearCorralError,
                    onRegisterCow = {
                        pendingNewCow = true
                        openTab(Screen.Cows)
                    },
                    onAnalyze = { openTab(Screen.Analyze) }
                )
            }
            composable(Screen.Cows.route) {
                val cows: CowsViewModel = viewModel()
                LaunchedEffect(Unit) { cows.onShown() }
                CowsScreen(
                    state = cows.state.value,
                    onHome = returnToHome,
                    onRefresh = cows::refresh,
                    onSelectRanch = cows::selectRanch,
                    onQuery = cows::setQuery,
                    onFilter = cows::setFilter,
                    onSelectCorral = cows::selectCorral,
                    onSort = cows::setSort,
                    onShowMore = cows::showMore,
                    onSelectCow = cows::selectCow,
                    onCloseCow = cows::closeCow,
                    onCreateCow = cows::createCow,
                    onUpdateCow = cows::updateCow,
                    onClearCowFormError = cows::clearCowFormError,
                    onScanCow = { ranchId, cowId ->
                        pendingScanCow = ranchId to cowId
                        navController.navigate(Screen.Analyze.route) { launchSingleTop = true }
                    },
                    onCreateCorral = cows::createCorral,
                    openNewCowForm = pendingNewCow,
                    onNewCowFormShown = { pendingNewCow = false }
                )
            }
            composable(Screen.Analyze.route) {
                val analysis: AnalysisViewModel = viewModel()
                var guideOpen by remember { mutableStateOf(!prefs.captureGuideSeen) }
                LaunchedEffect(Unit) { analysis.onShown() }
                LaunchedEffect(pendingScanCow) {
                    pendingScanCow?.let { (ranchId, cowId) ->
                        analysis.prepareForCow(ranchId, cowId)
                        pendingScanCow = null
                    }
                }
                AnalysisScreen(
                    state = analysis.state.value,
                    onHome = returnToHome,
                    onRefresh = analysis::refresh,
                    onSelectRanch = analysis::selectRanch,
                    onSelectCow = analysis::selectCow,
                    onCreateCow = analysis::createCow,
                    onClearCowFormError = analysis::clearCowFormError,
                    onSourceChange = analysis::selectSource,
                    newCameraFile = analysis::newCameraFile,
                    onCaptured = analysis::addCameraPhoto,
                    onGallerySelected = analysis::addGalleryPhotos,
                    onRemovePhoto = analysis::removePhoto,
                    onError = analysis::showError,
                    onPredict = analysis::predict,
                    onSave = analysis::save,
                    onDismissSaveConfirmation = analysis::dismissSaveConfirmation,
                    onNewAnalysis = analysis::newAnalysis,
                    onCreateCorral = analysis::createCorral,
                    captureGuideOpen = guideOpen,
                    onOpenCaptureGuide = { guideOpen = true },
                    onCloseCaptureGuide = {
                        prefs.captureGuideSeen = true
                        guideOpen = false
                    }
                )
            }
            composable(Screen.History.route) {
                val history: HistoryViewModel = viewModel()
                HistoryScreen(
                    state = history.state.value,
                    onRefresh = history::refresh,
                    onHome = returnToHome,
                    onSelectRanch = history::selectRanch,
                    onQuery = history::setQuery,
                    onFilter = history::setFilter
                )
            }
            composable(Screen.Settings.route) {
                val settings: SettingsViewModel = viewModel()
                SettingsScreen(
                    state = settings.state.value,
                    onHome = returnToHome,
                    onRefresh = settings::refresh,
                    onBeginPasswordChange = settings::clearPasswordStatus,
                    onChangePassword = settings::changePassword,
                    onLogout = auth::logout,
                    onOpenRanch = { navController.navigate(Screen.Ranch.route) { launchSingleTop = true } },
                    onOpenInvitations = { navController.navigate(Screen.Invitations.route) { launchSingleTop = true } },
                    onOpenTutorial = { navController.navigate(Screen.Tutorial.route) { launchSingleTop = true } }
                )
            }
            composable(Screen.Invitations.route) {
                val invitations: InvitationViewModel = viewModel()
                InvitationsScreen(
                    state = invitations.state.value,
                    onBack = { navController.popBackStack() },
                    onRefresh = invitations::refresh,
                    onSelectRanch = invitations::selectRanch,
                    onSend = invitations::send,
                    onAccept = { id -> invitations.accept(id) {
                        auth.ranchReady()
                        resetTo(Screen.Home)
                    } },
                    onDecline = invitations::decline
                )
            }
            composable(Screen.Ranch.route) {
                val ranch: RanchViewModel = viewModel()
                RanchScreen(
                    state = ranch.state.value,
                    onBack = { navController.popBackStack() },
                    onRefresh = ranch::refresh,
                    onSelectRanch = ranch::selectRanch,
                    onCreateCorral = ranch::createCorral,
                    onClearCorralError = ranch::clearCorralError,
                    onOpenInvitations = { navController.navigate(Screen.Invitations.route) { launchSingleTop = true } },
                    onAddRanch = { navController.navigate(Screen.Setup.route) { launchSingleTop = true } }
                )
            }
            composable(Screen.Profile.route) {
                val profile: ProfileViewModel = viewModel()
                ProfileScreen(
                    state = profile.state.value,
                    onRefresh = profile::refresh,
                    onHome = returnToHome,
                    onBeginEdit = profile::clearSaveStatus,
                    onSave = { name, email -> profile.save(name, email, auth::updateUser) },
                    onLogout = auth::logout
                )
            }
        }
    }
}
