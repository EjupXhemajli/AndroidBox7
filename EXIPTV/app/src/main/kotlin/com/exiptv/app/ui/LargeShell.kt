package com.exiptv.app.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.exiptv.app.MainUiState
import com.exiptv.core.model.AppUiMode
import com.exiptv.core.model.PrimaryInputMode

/**
 * Large-Screen-Shell fuer Tablet, Foldable, Desktop-artige Geraete und Hybrid:
 * Navigation Rail, per Touch UND D-Pad/Tastatur bedienbar
 * (NavigationRailItem ist fokussierbar; sichtbare Fokus-/Auswahlzustaende).
 */
@Composable
fun LargeShell(
    state: MainUiState,
    activeInput: PrimaryInputMode,
    resolvedMode: AppUiMode,
    actions: ShellActions,
) {
    val navController = rememberNavController()
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route

    Row(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
    ) {
        NavigationRail(
            containerColor = MaterialTheme.colorScheme.surface,
        ) {
            Spacer(Modifier.height(16.dp))
            touchDestinations.forEach { destination ->
                NavigationRailItem(
                    selected = currentRoute == destination.route,
                    onClick = {
                        navController.navigate(destination.route) {
                            popUpTo(navController.graph.findStartDestination().id) {
                                saveState = true
                            }
                            launchSingleTop = true
                            restoreState = true
                        }
                    },
                    icon = { Icon(destination.icon, contentDescription = destination.label) },
                    label = { Text(destination.label) },
                )
            }
        }

        AppNavHost(
            navController = navController,
            modifier = Modifier.fillMaxSize(),
            state = state,
            activeInput = activeInput,
            resolvedMode = resolvedMode,
            actions = actions,
        )
    }
}
