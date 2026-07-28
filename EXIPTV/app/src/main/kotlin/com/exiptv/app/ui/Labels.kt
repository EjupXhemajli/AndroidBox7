package com.exiptv.app.ui

import com.exiptv.core.model.AppUiMode
import com.exiptv.core.model.DeviceCategory
import com.exiptv.core.model.DevicePerformanceClass
import com.exiptv.core.model.PrimaryInputMode
import com.exiptv.core.model.UiModeOverride

// Zentrale deutsche Beschriftungen (TODO Phase 4: in strings.xml + weitere Sprachen ueberfuehren).

fun DeviceCategory.germanLabel(): String = when (this) {
    DeviceCategory.PHONE -> "Smartphone"
    DeviceCategory.TABLET -> "Tablet"
    DeviceCategory.FOLDABLE -> "Foldable"
    DeviceCategory.ANDROID_TV -> "Android TV"
    DeviceCategory.GOOGLE_TV -> "Google TV"
    DeviceCategory.FIRE_TV -> "Amazon Fire TV"
    DeviceCategory.FIRE_TV_STICK -> "Fire TV Stick"
    DeviceCategory.FIRE_TV_CUBE -> "Fire TV Cube"
    DeviceCategory.TV_BOX -> "Android-TV-Box"
    DeviceCategory.PROJECTOR -> "Projektor"
    DeviceCategory.CHROMEBOOK -> "Chromebook"
    DeviceCategory.EXTERNAL_DISPLAY -> "Externer Bildschirm"
    DeviceCategory.UNKNOWN -> "Unbekannt"
}

fun PrimaryInputMode.germanLabel(): String = when (this) {
    PrimaryInputMode.TOUCH -> "Touch"
    PrimaryInputMode.DPAD_REMOTE -> "Fernbedienung"
    PrimaryInputMode.KEYBOARD_MOUSE -> "Tastatur/Maus"
    PrimaryInputMode.GAMEPAD -> "Gamepad"
    PrimaryInputMode.HYBRID -> "Hybrid"
}

fun DevicePerformanceClass.germanLabel(): String = when (this) {
    DevicePerformanceClass.LOW_END -> "Niedrig"
    DevicePerformanceClass.STANDARD -> "Standard"
    DevicePerformanceClass.HIGH_END -> "Hoch"
}

fun UiModeOverride.germanLabel(): String = when (this) {
    UiModeOverride.AUTO -> "Automatisch"
    UiModeOverride.TV -> "TV"
    UiModeOverride.PHONE -> "Smartphone"
    UiModeOverride.TABLET -> "Tablet"
    UiModeOverride.HYBRID -> "Hybrid"
}

fun AppUiMode.germanLabel(): String = when (this) {
    AppUiMode.Television -> "TV"
    AppUiMode.TouchPhone -> "Smartphone"
    AppUiMode.TouchTablet -> "Tablet"
    AppUiMode.Foldable -> "Foldable"
    AppUiMode.DesktopLike -> "Desktop"
    AppUiMode.Hybrid -> "Hybrid"
}
