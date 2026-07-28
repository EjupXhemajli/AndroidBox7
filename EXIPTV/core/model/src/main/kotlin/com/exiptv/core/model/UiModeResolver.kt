package com.exiptv.core.model

/**
 * Entscheidet aus realen Geraetefaehigkeiten (nicht aus Modellnamen),
 * welche UI-Shell verwendet wird. Reine Funktion, vollstaendig unit-testbar.
 */
object UiModeResolver {

    private val TV_CATEGORIES = setOf(
        DeviceCategory.ANDROID_TV,
        DeviceCategory.GOOGLE_TV,
        DeviceCategory.FIRE_TV,
        DeviceCategory.FIRE_TV_STICK,
        DeviceCategory.FIRE_TV_CUBE,
        DeviceCategory.TV_BOX,
        DeviceCategory.PROJECTOR,
    )

    fun resolve(
        profile: DeviceProfile,
        windowWidth: WindowWidthClass,
        overrideMode: UiModeOverride = UiModeOverride.AUTO,
    ): AppUiMode {
        // 1) Manuelle Ueberschreibung schlaegt jede Automatik.
        when (overrideMode) {
            UiModeOverride.TV -> return AppUiMode.Television
            UiModeOverride.PHONE -> return AppUiMode.TouchPhone
            UiModeOverride.TABLET -> return AppUiMode.TouchTablet
            UiModeOverride.HYBRID -> return AppUiMode.Hybrid
            UiModeOverride.AUTO -> Unit
        }

        // 2) TV-Umgebung: Fernseher mit Touchscreen erhalten die hybride Shell.
        val looksLikeTv = profile.isTelevisionUi || profile.category in TV_CATEGORIES
        if (looksLikeTv) {
            return if (profile.hasTouchscreen) AppUiMode.Hybrid else AppUiMode.Television
        }

        // 3) Kein Touch, aber D-Pad/Fernbedienung -> TV-Bedienmodell.
        if (!profile.hasTouchscreen && (profile.hasDpad || profile.hasRemoteControl)) {
            return AppUiMode.Television
        }

        // 4) Chromebook bzw. reine Tastatur-Maus-Bedienung -> Desktop-artig.
        if (profile.category == DeviceCategory.CHROMEBOOK ||
            (!profile.hasTouchscreen && profile.hasKeyboard && profile.hasMouse)
        ) {
            return AppUiMode.DesktopLike
        }

        // 5) Foldable behaelt eine eigene Shell (Scharnier-/Fensterlogik folgt in Phase 4).
        if (profile.category == DeviceCategory.FOLDABLE) {
            return AppUiMode.Foldable
        }

        // 6) Unsichere Erkennung: keinerlei bekannte Eingabemethode -> sichere hybride Shell.
        if (!profile.hasTouchscreen && !profile.hasDpad &&
            !profile.hasKeyboard && !profile.hasMouse && !profile.hasGamepad
        ) {
            return AppUiMode.Hybrid
        }

        // 7) Touch-Geraete nach Fensterbreite.
        return when (windowWidth) {
            WindowWidthClass.COMPACT -> AppUiMode.TouchPhone
            WindowWidthClass.MEDIUM, WindowWidthClass.EXPANDED -> AppUiMode.TouchTablet
        }
    }
}
