package com.exiptv.app

import android.os.Bundle
import android.view.InputDevice
import android.view.KeyEvent
import android.view.MotionEvent
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.material3.windowsizeclass.ExperimentalMaterial3WindowSizeClassApi
import androidx.compose.material3.windowsizeclass.WindowWidthSizeClass
import androidx.compose.material3.windowsizeclass.calculateWindowSizeClass
import com.exiptv.core.designsystem.ExIptvTheme
import com.exiptv.core.model.InputModeController
import com.exiptv.core.model.WindowWidthClass
import com.exiptv.core.player.PlayerController
import dagger.hilt.android.AndroidEntryPoint
import javax.inject.Inject

@AndroidEntryPoint
class MainActivity : ComponentActivity() {

    @Inject
    lateinit var inputModeController: InputModeController

    @Inject
    lateinit var playerController: PlayerController

    @OptIn(ExperimentalMaterial3WindowSizeClassApi::class)
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            // Reagiert ohne Activity-Neustart auf Fenstergroessen-, Format-
            // und Konfigurationswechsel (configChanges im Manifest deklariert).
            val windowSizeClass = calculateWindowSizeClass(this)
            val windowWidth = when (windowSizeClass.widthSizeClass) {
                WindowWidthSizeClass.Compact -> WindowWidthClass.COMPACT
                WindowWidthSizeClass.Medium -> WindowWidthClass.MEDIUM
                else -> WindowWidthClass.EXPANDED
            }
            ExIptvTheme {
                ExIptvApp(windowWidth = windowWidth)
            }
        }
    }

    override fun onDestroy() {
        // Nur beim echten Beenden freigeben -- Konfigurationswechsel werden ohne
        // Neustart behandelt (configChanges), der Stream bleibt dabei erhalten.
        if (isFinishing && ::playerController.isInitialized) {
            playerController.release()
        }
        super.onDestroy()
    }

    // ------- Laufzeiterkennung der zuletzt aktiv verwendeten Eingabemethode -------

    override fun dispatchTouchEvent(ev: MotionEvent): Boolean {
        if (::inputModeController.isInitialized) {
            inputModeController.onTouchInput()
        }
        return super.dispatchTouchEvent(ev)
    }

    override fun dispatchGenericMotionEvent(ev: MotionEvent): Boolean {
        if (::inputModeController.isInitialized &&
            ev.source and InputDevice.SOURCE_MOUSE == InputDevice.SOURCE_MOUSE
        ) {
            inputModeController.onMouseInput()
        }
        return super.dispatchGenericMotionEvent(ev)
    }

    override fun dispatchKeyEvent(event: KeyEvent): Boolean {
        if (::inputModeController.isInitialized) {
            when {
                KeyEvent.isGamepadButton(event.keyCode) -> inputModeController.onGamepadInput()
                event.keyCode in DPAD_KEY_CODES -> inputModeController.onDpadInput()
                else -> inputModeController.onKeyboardInput()
            }
        }
        return super.dispatchKeyEvent(event)
    }

    private companion object {
        val DPAD_KEY_CODES = setOf(
            KeyEvent.KEYCODE_DPAD_UP,
            KeyEvent.KEYCODE_DPAD_DOWN,
            KeyEvent.KEYCODE_DPAD_LEFT,
            KeyEvent.KEYCODE_DPAD_RIGHT,
            KeyEvent.KEYCODE_DPAD_CENTER,
            KeyEvent.KEYCODE_ENTER,
            KeyEvent.KEYCODE_BACK,
            KeyEvent.KEYCODE_CHANNEL_UP,
            KeyEvent.KEYCODE_CHANNEL_DOWN,
        )
    }
}
