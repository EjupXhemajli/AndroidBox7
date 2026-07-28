package com.exiptv.core.model

import kotlinx.coroutines.flow.StateFlow

/**
 * Zentrale Geraeteerkennung. Die Implementierung ist Android-abhaengig,
 * die Entscheidungslogik (UiModeResolver, PerformanceClassifier) bewusst nicht --
 * dadurch bleiben alle Geraeteprofile ohne Emulator testbar.
 */
interface DeviceCapabilityManager {
    val deviceProfile: StateFlow<DeviceProfile>
    val inputCapabilities: StateFlow<InputCapabilities>
    val displayCapabilities: StateFlow<DisplayCapabilities>
    val mediaCapabilities: StateFlow<MediaCapabilities>

    fun refreshCapabilities()
}

/**
 * Verfolgt die zuletzt aktiv verwendete Eingabemethode.
 * Darf sich zur Laufzeit jederzeit aendern (hybride Bedienung).
 */
interface InputModeController {
    val activeInputMode: StateFlow<PrimaryInputMode>

    fun onTouchInput()
    fun onDpadInput()
    fun onKeyboardInput()
    fun onMouseInput()
    fun onGamepadInput()
    fun seed(mode: PrimaryInputMode)
}
