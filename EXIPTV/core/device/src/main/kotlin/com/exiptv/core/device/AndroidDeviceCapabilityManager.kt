package com.exiptv.core.device

import android.app.ActivityManager
import android.app.UiModeManager
import android.content.Context
import android.content.pm.PackageManager
import android.content.res.Configuration
import android.hardware.input.InputManager
import android.media.MediaCodecInfo
import android.media.MediaCodecList
import android.os.Build
import android.os.Handler
import android.os.Looper
import android.view.Display
import android.view.InputDevice
import android.view.WindowManager
import com.exiptv.core.model.DeviceCapabilityManager
import com.exiptv.core.model.DeviceCategory
import com.exiptv.core.model.DeviceProfile
import com.exiptv.core.model.DisplayCapabilities
import com.exiptv.core.model.InputCapabilities
import com.exiptv.core.model.MediaCapabilities
import com.exiptv.core.model.PerformanceClassifier
import com.exiptv.core.model.PrimaryInputMode
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

/**
 * Erkennung anhand realer Geraetefaehigkeiten (UiModeManager, Systemfeatures,
 * registrierte InputDevices, ActivityManager, MediaCodecList).
 * Hersteller-/Modellnamen dienen nur als ergaenzende Heuristik.
 *
 * Reagiert zur Laufzeit auf An- und Abstecken von Eingabegeraeten
 * (Bluetooth-Fernbedienung, Tastatur, Maus, Gamepad).
 */
@Singleton
class AndroidDeviceCapabilityManager @Inject constructor(
    @ApplicationContext private val context: Context,
) : DeviceCapabilityManager, InputManager.InputDeviceListener {

    private val _deviceProfile = MutableStateFlow(DeviceProfile.UNKNOWN)
    override val deviceProfile: StateFlow<DeviceProfile> = _deviceProfile.asStateFlow()

    private val _inputCapabilities = MutableStateFlow(InputCapabilities())
    override val inputCapabilities: StateFlow<InputCapabilities> = _inputCapabilities.asStateFlow()

    private val _displayCapabilities = MutableStateFlow(DisplayCapabilities())
    override val displayCapabilities: StateFlow<DisplayCapabilities> = _displayCapabilities.asStateFlow()

    private val _mediaCapabilities = MutableStateFlow(MediaCapabilities())
    override val mediaCapabilities: StateFlow<MediaCapabilities> = _mediaCapabilities.asStateFlow()

    /** MediaCodecList ist teuer und aendert sich zur Laufzeit nicht -> einmal ermitteln. */
    private val cachedMediaCapabilities: MediaCapabilities by lazy { readMediaCapabilities() }

    init {
        refreshCapabilities()
        val inputManager = context.getSystemService(Context.INPUT_SERVICE) as? InputManager
        inputManager?.registerInputDeviceListener(this, Handler(Looper.getMainLooper()))
    }

    override fun onInputDeviceAdded(deviceId: Int) = refreshCapabilities()
    override fun onInputDeviceRemoved(deviceId: Int) = refreshCapabilities()
    override fun onInputDeviceChanged(deviceId: Int) = refreshCapabilities()

    override fun refreshCapabilities() {
        val pm = context.packageManager
        val input = scanInputDevices(pm)
        val display = readDisplay()
        _inputCapabilities.value = input
        _displayCapabilities.value = display
        _mediaCapabilities.value = cachedMediaCapabilities
        _deviceProfile.value = buildProfile(pm, input, display)
    }

    // ------------------------------------------------------------------ Eingabe

    private fun scanInputDevices(pm: PackageManager): InputCapabilities {
        var touch = pm.hasSystemFeature(PackageManager.FEATURE_TOUCHSCREEN)
        var dpad = false
        var keyboard = false
        var mouse = false
        var gamepad = false

        InputDevice.getDeviceIds().forEach { id ->
            val device = InputDevice.getDevice(id) ?: return@forEach
            if (device.isVirtual) return@forEach
            val sources = device.sources
            fun has(source: Int) = sources and source == source

            if (has(InputDevice.SOURCE_TOUCHSCREEN)) touch = true
            if (has(InputDevice.SOURCE_DPAD)) dpad = true
            if (has(InputDevice.SOURCE_MOUSE)) mouse = true
            if (has(InputDevice.SOURCE_GAMEPAD) || has(InputDevice.SOURCE_JOYSTICK)) gamepad = true
            if (has(InputDevice.SOURCE_KEYBOARD) &&
                device.keyboardType == InputDevice.KEYBOARD_TYPE_ALPHABETIC
            ) {
                keyboard = true
            }
        }

        val tvUi = isTelevisionUiMode(pm)
        return InputCapabilities(
            hasTouchscreen = touch,
            hasDpad = dpad,
            hasRemoteControl = tvUi && dpad,
            hasKeyboard = keyboard,
            hasMouse = mouse,
            hasGamepad = gamepad,
        )
    }

    // ------------------------------------------------------------------ Anzeige

    private fun readDisplay(): DisplayCapabilities {
        val metrics = context.resources.displayMetrics
        val configuration = context.resources.configuration
        val refreshRate = currentDisplay()?.refreshRate ?: 60f
        return DisplayCapabilities(
            widthPx = metrics.widthPixels,
            heightPx = metrics.heightPixels,
            densityDpi = metrics.densityDpi,
            refreshRate = refreshRate,
            smallestWidthDp = configuration.smallestScreenWidthDp,
        )
    }

    private fun currentDisplay(): Display? =
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            // Auf Nicht-Fenster-Contexts kann getDisplay eine Exception werfen.
            runCatching { context.display }.getOrNull()
        } else {
            @Suppress("DEPRECATION")
            (context.getSystemService(Context.WINDOW_SERVICE) as? WindowManager)?.defaultDisplay
        }

    // ------------------------------------------------------------------ Codecs

    private fun readMediaCapabilities(): MediaCapabilities {
        val codecInfos = runCatching {
            MediaCodecList(MediaCodecList.REGULAR_CODECS).codecInfos
        }.getOrNull() ?: return MediaCapabilities()

        fun hasHardwareDecoder(mime: String): Boolean = codecInfos.any { info ->
            !info.isEncoder &&
                info.supportedTypes.any { it.equals(mime, ignoreCase = true) } &&
                info.isHardwareAcceleratedCompat()
        }

        return MediaCapabilities(
            hevcHardwareDecoder = hasHardwareDecoder("video/hevc"),
            av1HardwareDecoder = hasHardwareDecoder("video/av01"),
            vp9HardwareDecoder = hasHardwareDecoder("video/x-vnd.on2.vp9"),
        )
    }

    private fun MediaCodecInfo.isHardwareAcceleratedCompat(): Boolean =
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            isHardwareAccelerated
        } else {
            val lowerName = name.lowercase()
            !(lowerName.startsWith("omx.google.") || lowerName.startsWith("c2.android."))
        }

    // ------------------------------------------------------------------ Profil

    private fun buildProfile(
        pm: PackageManager,
        input: InputCapabilities,
        display: DisplayCapabilities,
    ): DeviceProfile {
        val tvUi = isTelevisionUiMode(pm)

        val isFireTv = pm.hasSystemFeature(FEATURE_FIRE_TV) ||
            (Build.MANUFACTURER.equals("Amazon", ignoreCase = true) && tvUi)
        val isGoogleTv = pm.hasSystemFeature(FEATURE_GOOGLE_TV)
        val isChromebook = pm.hasSystemFeature(FEATURE_ARC) ||
            pm.hasSystemFeature(FEATURE_ARC_MANAGEMENT)

        val category = when {
            isFireTv -> DeviceCategory.FIRE_TV
            isGoogleTv -> DeviceCategory.GOOGLE_TV
            tvUi -> DeviceCategory.ANDROID_TV
            isChromebook -> DeviceCategory.CHROMEBOOK
            display.smallestWidthDp >= TABLET_SMALLEST_WIDTH_DP -> DeviceCategory.TABLET
            display.smallestWidthDp > 0 -> DeviceCategory.PHONE
            else -> DeviceCategory.UNKNOWN
        }

        val activityManager = context.getSystemService(Context.ACTIVITY_SERVICE) as? ActivityManager
        val isLowRam = activityManager?.isLowRamDevice ?: false
        val memoryClassMb = activityManager?.memoryClass ?: 0

        val performance = PerformanceClassifier.classify(
            isLowRamDevice = isLowRam,
            memoryClassMb = memoryClassMb,
            cpuCores = Runtime.getRuntime().availableProcessors(),
            sdkInt = Build.VERSION.SDK_INT,
        )

        return DeviceProfile(
            category = category,
            primaryInputMode = derivePrimaryInput(input, tvUi),
            hasTouchscreen = input.hasTouchscreen,
            hasDpad = input.hasDpad,
            hasRemoteControl = input.hasRemoteControl,
            hasKeyboard = input.hasKeyboard,
            hasMouse = input.hasMouse,
            hasGamepad = input.hasGamepad,
            isTelevisionUi = tvUi,
            isAmazonDevice = isFireTv,
            isGoogleTvDevice = isGoogleTv,
            isLowRamDevice = isLowRam,
            hasGooglePlayServices = hasGooglePlayServices(pm),
            supportsPictureInPicture = Build.VERSION.SDK_INT >= Build.VERSION_CODES.O &&
                pm.hasSystemFeature(PackageManager.FEATURE_PICTURE_IN_PICTURE),
            supportsOrientationChanges = !tvUi,
            performanceClass = performance,
        )
    }

    private fun derivePrimaryInput(input: InputCapabilities, tvUi: Boolean): PrimaryInputMode = when {
        tvUi && input.hasTouchscreen -> PrimaryInputMode.HYBRID
        tvUi -> PrimaryInputMode.DPAD_REMOTE
        input.hasTouchscreen && (input.hasDpad || input.hasKeyboard || input.hasMouse) ->
            PrimaryInputMode.HYBRID
        input.hasTouchscreen -> PrimaryInputMode.TOUCH
        input.hasKeyboard || input.hasMouse -> PrimaryInputMode.KEYBOARD_MOUSE
        input.hasDpad -> PrimaryInputMode.DPAD_REMOTE
        input.hasGamepad -> PrimaryInputMode.GAMEPAD
        else -> PrimaryInputMode.HYBRID
    }

    private fun isTelevisionUiMode(pm: PackageManager): Boolean {
        val uiModeManager = context.getSystemService(Context.UI_MODE_SERVICE) as? UiModeManager
        val tvMode = uiModeManager?.currentModeType == Configuration.UI_MODE_TYPE_TELEVISION
        return tvMode || pm.hasSystemFeature(PackageManager.FEATURE_LEANBACK)
    }

    /**
     * Bewusst ohne GMS-Bibliothek geloest (Fire-TV-Anforderung):
     * reine Paketpruefung, deklariert unter <queries> im App-Manifest.
     */
    private fun hasGooglePlayServices(pm: PackageManager): Boolean = runCatching {
        pm.getPackageInfo(GMS_PACKAGE, 0)
    }.isSuccess

    private companion object {
        const val FEATURE_FIRE_TV = "amazon.hardware.fire_tv"
        const val FEATURE_GOOGLE_TV = "com.google.android.feature.AMATI_EXPERIENCE"
        const val FEATURE_ARC = "org.chromium.arc"
        const val FEATURE_ARC_MANAGEMENT = "org.chromium.arc.device_management"
        const val GMS_PACKAGE = "com.google.android.gms"
        const val TABLET_SMALLEST_WIDTH_DP = 600
    }
}
