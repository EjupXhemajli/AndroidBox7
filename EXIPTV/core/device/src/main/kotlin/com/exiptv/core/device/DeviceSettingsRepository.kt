package com.exiptv.core.device

import android.content.Context
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.exiptv.core.model.UiModeOverride
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.deviceSettingsStore by preferencesDataStore(name = "device_settings")

/**
 * Persistente Benutzereinstellungen zu "Geraet und Bedienung".
 * Die automatische Erkennung bleibt Standard; der Benutzer kann sie ueberschreiben.
 */
@Singleton
class DeviceSettingsRepository @Inject constructor(
    @ApplicationContext private val context: Context,
) {
    val uiModeOverride: Flow<UiModeOverride> = context.deviceSettingsStore.data.map { prefs ->
        prefs[KEY_UI_MODE_OVERRIDE]
            ?.let { stored -> UiModeOverride.entries.firstOrNull { it.name == stored } }
            ?: UiModeOverride.AUTO
    }

    suspend fun setUiModeOverride(value: UiModeOverride) {
        context.deviceSettingsStore.edit { prefs ->
            prefs[KEY_UI_MODE_OVERRIDE] = value.name
        }
    }

    private companion object {
        val KEY_UI_MODE_OVERRIDE = stringPreferencesKey("ui_mode_override")
    }
}
