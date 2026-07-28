package com.exiptv.app.ui

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.List
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Settings
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import com.exiptv.app.MainUiState
import com.exiptv.core.model.AppUiMode
import com.exiptv.core.model.PrimaryInputMode

data class TouchDestination(
    val route: String,
    val label: String,
    val icon: ImageVector,
)

val touchDestinations = listOf(
    TouchDestination(route = "home", label = "Start", icon = Icons.Filled.Home),
    TouchDestination(route = "live", label = "Live-TV", icon = Icons.Filled.PlayArrow),
    TouchDestination(route = "sources", label = "Quellen", icon = Icons.AutoMirrored.Filled.List),
    TouchDestination(route = "settings", label = "Einstellungen", icon = Icons.Filled.Settings),
)

@Composable
fun AppNavHost(
    navController: NavHostController,
    modifier: Modifier,
    state: MainUiState,
    activeInput: PrimaryInputMode,
    resolvedMode: AppUiMode,
    actions: ShellActions,
) {
    NavHost(
        navController = navController,
        startDestination = "home",
        modifier = modifier,
    ) {
        composable("home") { PlaceholderScreen("Startseite") }
        composable("live") {
            ChannelListScreen(onPlaybackStarted = { navController.navigate("player") })
        }
        composable("player") {
            PlayerScreen(onClose = { navController.popBackStack() })
        }
        composable("sources") { SourcesScreen() }
        composable("settings") { DeviceInfoScreen(state, activeInput, resolvedMode, actions) }
    }
}
