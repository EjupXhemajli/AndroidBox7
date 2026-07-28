package com.exiptv.core.device

import com.exiptv.core.model.InputModeController
import com.exiptv.core.model.PrimaryInputMode
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

@Singleton
class DefaultInputModeController @Inject constructor() : InputModeController {

    private val _activeInputMode = MutableStateFlow(PrimaryInputMode.HYBRID)
    override val activeInputMode: StateFlow<PrimaryInputMode> = _activeInputMode.asStateFlow()

    override fun onTouchInput() {
        _activeInputMode.value = PrimaryInputMode.TOUCH
    }

    override fun onDpadInput() {
        _activeInputMode.value = PrimaryInputMode.DPAD_REMOTE
    }

    override fun onKeyboardInput() {
        _activeInputMode.value = PrimaryInputMode.KEYBOARD_MOUSE
    }

    override fun onMouseInput() {
        _activeInputMode.value = PrimaryInputMode.KEYBOARD_MOUSE
    }

    override fun onGamepadInput() {
        _activeInputMode.value = PrimaryInputMode.GAMEPAD
    }

    override fun seed(mode: PrimaryInputMode) {
        _activeInputMode.value = mode
    }
}
