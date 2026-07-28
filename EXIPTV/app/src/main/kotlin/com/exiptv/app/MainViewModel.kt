package com.exiptv.app

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.exiptv.core.device.DeviceSettingsRepository
import com.exiptv.core.model.DeviceCapabilityManager
import com.exiptv.core.model.DeviceProfile
import com.exiptv.core.model.DisplayCapabilities
import com.exiptv.core.model.InputModeController
import com.exiptv.core.model.MediaCapabilities
import com.exiptv.core.model.PrimaryInputMode
import com.exiptv.core.model.UiModeOverride
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class MainUiState(
    val profile: DeviceProfile = DeviceProfile.UNKNOWN,
    val display: DisplayCapabilities = DisplayCapabilities(),
    val media: MediaCapabilities = MediaCapabilities(),
    val uiOverride: UiModeOverride = UiModeOverride.AUTO,
)

@HiltViewModel
class MainViewModel @Inject constructor(
    private val deviceCapabilityManager: DeviceCapabilityManager,
    private val settingsRepository: DeviceSettingsRepository,
    inputModeController: InputModeController,
) : ViewModel() {

    val activeInputMode: StateFlow<PrimaryInputMode> = inputModeController.activeInputMode

    val uiState: StateFlow<MainUiState> = combine(
        deviceCapabilityManager.deviceProfile,
        deviceCapabilityManager.displayCapabilities,
        deviceCapabilityManager.mediaCapabilities,
        settingsRepository.uiModeOverride,
    ) { profile, display, media, uiOverride ->
        MainUiState(
            profile = profile,
            display = display,
            media = media,
            uiOverride = uiOverride,
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = MainUiState(),
    )

    fun setUiModeOverride(value: UiModeOverride) {
        viewModelScope.launch {
            settingsRepository.setUiModeOverride(value)
        }
    }

    fun refreshCapabilities() {
        deviceCapabilityManager.refreshCapabilities()
    }
}
