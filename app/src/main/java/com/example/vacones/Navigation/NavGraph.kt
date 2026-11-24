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
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.vacones.Navigation.components.VaconesBottomBar
import com.example.vacones.presentation.viewmodel.AuthViewModel
import com.example.vacones.presentation.viewmodel.AnalysisViewModel
import com.example.vacones.presentation.viewmodel.CowsViewModel
import com.example.vacones.presentation.viewmodel.HomeViewModel
import com.example.vacones.presentation.viewmodel.HistoryViewModel
import com.example.vacones.presentation.viewmodel.ProfileViewModel
import com.example.vacones.presentation.viewmodel.SettingsViewModel
import com.example.vacones.ui.theme.Forest
import com.example.vacones.ui.theme.Page
import com.example.vacones.views.login.LoginScreen
import com.example.vacones.views.analysis.AnalysisScreen
import com.example.vacones.views.cows.CowsScreen
import com.example.vacones.views.home.HomeScreen
import com.example.vacones.views.history.HistoryScreen
import com.example.vacones.views.profile.ProfileScreen
import com.example.vacones.views.settings.SettingsScreen

@Composable
fun VaconesNavGraph(auth: AuthViewModel) {
    val navController = rememberNavController()
    var pendingScanCow by remember { mutableStateOf<Pair<String, String>?>(null) }
    val authState = auth.state.value
    val currentRoute by navController.currentBackStackEntryAsState()
    val selectedRoute = currentRoute?.destination?.route
    val returnToHome = {
        if (!navController.popBackStack(Screen.Home.route, inclusive = false)) {
            navController.navigate(Screen.Home.route) { launchSingleTop = true }
        }
    }

    // A change in the authenticated user resets the back stack so Back cannot reopen login or private tabs.
    LaunchedEffect(authState.checkingSession, authState.user?.id) {
        if (!authState.checkingSession) {
            navController.navigate(if (authState.user == null) Screen.Login.route else Screen.Home.route) {
                popUpTo(navController.graph.id) { inclusive = false }
                launchSingleTop = true
            }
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
                                navController.navigate(screen.route) {
                                    popUpTo(Screen.Home.route) { saveState = true }
                                    launchSingleTop = true
                                    restoreState = true
                                }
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
            composable(Screen.Login.route) {
                LoginScreen(state = authState, onLogin = auth::login)
            }
            composable(Screen.Home.route) {
                val home: HomeViewModel = viewModel()
                HomeScreen(
                    userName = authState.user?.fullName.orEmpty(),
                    state = home.state.value,
                    onRefresh = home::refresh,
                    onSelectRanch = home::selectRanch,
                    onOpenProfile = { navController.navigate(Screen.Profile.route) },
                    onOpenHistory = { navController.navigate(Screen.History.route) { launchSingleTop = true } }
                )
            }
            composable(Screen.Cows.route) {
                val cows: CowsViewModel = viewModel()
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
                    }
                )
            }
            composable(Screen.Analyze.route) {
                val analysis: AnalysisViewModel = viewModel()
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
                    onNewAnalysis = analysis::newAnalysis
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
                    onLogout = auth::logout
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
