package com.exiptv.app

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.exiptv.app.ui.LargeShell
import com.exiptv.app.ui.ShellActions
import com.exiptv.app.ui.TouchShell
import com.exiptv.app.ui.TvShell
import com.exiptv.core.model.AppUiMode
import com.exiptv.core.model.UiModeResolver
import com.exiptv.core.model.WindowWidthClass

@Composable
fun ExIptvApp(
    windowWidth: WindowWidthClass,
    viewModel: MainViewModel = hiltViewModel(),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val activeInput by viewModel.activeInputMode.collectAsStateWithLifecycle()

    val uiMode = UiModeResolver.resolve(
        profile = state.profile,
        windowWidth = windowWidth,
        overrideMode = state.uiOverride,
    )

    val actions = ShellActions(
        onOverride = viewModel::setUiModeOverride,
        onRefresh = viewModel::refreshCapabilities,
    )

    when (uiMode) {
        AppUiMode.Television ->
            TvShell(state, activeInput, uiMode, actions)

        AppUiMode.TouchPhone ->
            TouchShell(state, activeInput, uiMode, actions)

        // Tablet, Foldable, Desktop und Hybrid teilen sich vorerst die
        // Large-Screen-Shell (Navigation Rail); Foldable-Scharnierlogik folgt in Phase 4.
        AppUiMode.TouchTablet,
        AppUiMode.Foldable,
        AppUiMode.DesktopLike,
        AppUiMode.Hybrid,
        ->
            LargeShell(state, activeInput, uiMode, actions)
    }
}
