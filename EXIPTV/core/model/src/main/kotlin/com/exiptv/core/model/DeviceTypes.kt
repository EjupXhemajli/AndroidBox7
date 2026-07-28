package com.exiptv.core.model

enum class DeviceCategory {
    PHONE,
    TABLET,
    FOLDABLE,
    ANDROID_TV,
    GOOGLE_TV,
    FIRE_TV,
    FIRE_TV_STICK,
    FIRE_TV_CUBE,
    TV_BOX,
    PROJECTOR,
    CHROMEBOOK,
    EXTERNAL_DISPLAY,
    UNKNOWN,
}

enum class PrimaryInputMode {
    TOUCH,
    DPAD_REMOTE,
    KEYBOARD_MOUSE,
    GAMEPAD,
    HYBRID,
}

enum class DevicePerformanceClass {
    LOW_END,
    STANDARD,
    HIGH_END,
}

/** Manuelle Ueberschreibung des automatisch erkannten Oberflaechenmodus. */
enum class UiModeOverride {
    AUTO,
    TV,
    PHONE,
    TABLET,
    HYBRID,
}

/** Eigene, Android-unabhaengige Abbildung der Window Size Class (Breite). */
enum class WindowWidthClass {
    COMPACT,
    MEDIUM,
    EXPANDED,
}

/** Vom Startsystem gewaehlte UI-Shell. */
sealed interface AppUiMode {
    data object Television : AppUiMode
    data object TouchPhone : AppUiMode
    data object TouchTablet : AppUiMode
    data object Foldable : AppUiMode
    data object DesktopLike : AppUiMode
    data object Hybrid : AppUiMode
}
