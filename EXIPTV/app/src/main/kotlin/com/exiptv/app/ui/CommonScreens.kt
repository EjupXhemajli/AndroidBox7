package com.exiptv.app.ui

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.exiptv.app.MainUiState
import com.exiptv.core.model.AppUiMode
import com.exiptv.core.model.PrimaryInputMode
import com.exiptv.core.model.UiModeOverride
import kotlin.math.roundToInt

@Composable
fun PlaceholderScreen(title: String) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Text(
            text = title,
            style = MaterialTheme.typography.headlineSmall,
            color = MaterialTheme.colorScheme.onBackground,
        )
        Spacer(Modifier.height(8.dp))
        Text(
            text = "Dieser Bereich wird in den naechsten Phasen implementiert.",
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}

/** Einstellungen -> Geraet und Bedienung: erkanntes Profil + manuelle Ueberschreibung. */
@Composable
fun DeviceInfoScreen(
    state: MainUiState,
    activeInput: PrimaryInputMode,
    resolvedMode: AppUiMode,
    actions: ShellActions,
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(24.dp),
        verticalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        Text(
            text = "Geraet und Bedienung",
            style = MaterialTheme.typography.headlineSmall,
            color = MaterialTheme.colorScheme.onBackground,
        )
        Spacer(Modifier.height(8.dp))

        InfoRow("Erkanntes Geraet", state.profile.category.germanLabel())
        InfoRow("Oberflaechenmodus", resolvedMode.germanLabel())
        InfoRow("Primaere Bedienung", state.profile.primaryInputMode.germanLabel())
        InfoRow("Zuletzt aktive Eingabe", activeInput.germanLabel())
        InfoRow("Touchscreen", jaNein(state.profile.hasTouchscreen))
        InfoRow("D-Pad / Fernbedienung", jaNein(state.profile.hasDpad || state.profile.hasRemoteControl))
        InfoRow("Tastatur", if (state.profile.hasKeyboard) "Verbunden" else "Nicht verbunden")
        InfoRow("Maus", if (state.profile.hasMouse) "Verbunden" else "Nicht verbunden")
        InfoRow("Gamepad", if (state.profile.hasGamepad) "Verbunden" else "Nicht verbunden")
        InfoRow("Leistungsprofil", state.profile.performanceClass.germanLabel())
        InfoRow("Low-RAM-Geraet", jaNein(state.profile.isLowRamDevice))
        InfoRow("Aufloesung", "${state.display.widthPx} x ${state.display.heightPx} (${state.display.densityDpi} dpi)")
        InfoRow("Bildwiederholrate", "${state.display.refreshRate.roundToInt()} Hz")
        InfoRow("HEVC-Hardwaredecoder", jaNein(state.media.hevcHardwareDecoder))
        InfoRow("AV1-Hardwaredecoder", jaNein(state.media.av1HardwareDecoder))
        InfoRow("VP9-Hardwaredecoder", jaNein(state.media.vp9HardwareDecoder))
        InfoRow("Picture-in-Picture", if (state.profile.supportsPictureInPicture) "Unterstuetzt" else "Nicht unterstuetzt")
        InfoRow("Google Play Services", if (state.profile.hasGooglePlayServices) "Verfuegbar" else "Nicht verfuegbar")

        Spacer(Modifier.height(16.dp))
        Text(
            text = "Oberflaeche ueberschreiben",
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.onBackground,
        )
        Row(
            modifier = Modifier.horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            UiModeOverride.entries.forEach { option ->
                FilterChip(
                    selected = state.uiOverride == option,
                    onClick = { actions.onOverride(option) },
                    label = { Text(option.germanLabel()) },
                )
            }
        }

        Spacer(Modifier.height(8.dp))
        Button(onClick = actions.onRefresh) {
            Text("Geraetefaehigkeiten neu ermitteln")
        }
    }
}

@Composable
private fun InfoRow(label: String, value: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        Text(label, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Text(value, color = MaterialTheme.colorScheme.onBackground)
    }
}

private fun jaNein(value: Boolean): String = if (value) "Ja" else "Nein"
