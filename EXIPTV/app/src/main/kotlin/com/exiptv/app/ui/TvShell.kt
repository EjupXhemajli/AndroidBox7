package com.exiptv.app.ui

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.exiptv.app.MainUiState
import com.exiptv.core.designsystem.ExColors
import com.exiptv.core.model.AppUiMode
import com.exiptv.core.model.PrimaryInputMode

enum class TvDestination(val label: String) {
    HOME("Startseite"),
    LIVE("Live-TV"),
    EPG("TV-Guide"),
    MOVIES("Filme"),
    SERIES("Serien"),
    SOURCES("Quellen"),
    SETTINGS("Einstellungen"),
}

/**
 * TV-Shell: vollstaendig per D-Pad bedienbar, deutlich sichtbarer Fokus,
 * Overscan-sichere Abstaende, seitliche Hauptnavigation.
 * Zurueck fuehrt zunaechst zur Startseite statt die App zu beenden.
 */
@Composable
fun TvShell(
    state: MainUiState,
    activeInput: PrimaryInputMode,
    resolvedMode: AppUiMode,
    actions: ShellActions,
) {
    var selected by rememberSaveable { mutableStateOf(TvDestination.HOME) }
    var playerVisible by rememberSaveable { mutableStateOf(false) }

    // Vollbild-Player: eigener Zustand, Zurueck wird im PlayerScreen behandelt.
    if (playerVisible) {
        PlayerScreen(onClose = { playerVisible = false })
        return
    }

    BackHandler(enabled = selected != TvDestination.HOME) {
        selected = TvDestination.HOME
    }

    Row(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
    ) {
        Column(
            modifier = Modifier
                .fillMaxHeight()
                .width(240.dp)
                .background(MaterialTheme.colorScheme.surface)
                .padding(horizontal = 24.dp, vertical = 48.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Text(
                text = "EXIPTV",
                style = MaterialTheme.typography.headlineMedium,
                color = MaterialTheme.colorScheme.primary,
                modifier = Modifier.padding(bottom = 24.dp),
            )
            TvDestination.entries.forEach { destination ->
                TvNavItem(
                    label = destination.label,
                    selected = selected == destination,
                    onClick = { selected = destination },
                )
            }
        }

        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 48.dp, vertical = 32.dp),
        ) {
            when (selected) {
                TvDestination.LIVE ->
                    ChannelListScreen(onPlaybackStarted = { playerVisible = true })

                TvDestination.SOURCES ->
                    SourcesScreen()

                TvDestination.SETTINGS ->
                    DeviceInfoScreen(state, activeInput, resolvedMode, actions)

                else ->
                    PlaceholderScreen(selected.label)
            }
        }
    }
}

@Composable
private fun TvNavItem(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
) {
    var focused by remember { mutableStateOf(false) }

    val backgroundColor = when {
        focused -> MaterialTheme.colorScheme.primary.copy(alpha = 0.25f)
        selected -> MaterialTheme.colorScheme.surfaceVariant
        else -> Color.Transparent
    }

    Box(
        modifier = Modifier
            .fillMaxWidth()
            // Reihenfolge bewusst: Fokusbeobachtung VOR dem fokussierbaren clickable.
            .onFocusChanged { focused = it.isFocused }
            .border(
                width = 2.dp,
                color = if (focused) ExColors.FocusBorder else Color.Transparent,
                shape = RoundedCornerShape(10.dp),
            )
            .clip(RoundedCornerShape(10.dp))
            .background(backgroundColor)
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 12.dp),
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.onBackground,
        )
    }
}
