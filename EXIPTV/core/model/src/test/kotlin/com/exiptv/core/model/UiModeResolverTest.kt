package com.exiptv.core.model

import org.junit.Assert.assertEquals
import org.junit.Test

class UiModeResolverTest {

    @Test
    fun fireTvStickOhneTouch_ergibtTvOberflaeche() {
        val profile = DeviceProfile(
            category = DeviceCategory.FIRE_TV,
            isTelevisionUi = true,
            hasDpad = true,
            hasRemoteControl = true,
            isAmazonDevice = true,
        )
        assertEquals(
            AppUiMode.Television,
            UiModeResolver.resolve(profile, WindowWidthClass.EXPANDED),
        )
    }

    @Test
    fun androidTvOhneGooglePlayServices_ergibtTrotzdemTvOberflaeche() {
        val profile = DeviceProfile(
            category = DeviceCategory.ANDROID_TV,
            isTelevisionUi = true,
            hasDpad = true,
            hasGooglePlayServices = false,
        )
        assertEquals(
            AppUiMode.Television,
            UiModeResolver.resolve(profile, WindowWidthClass.EXPANDED),
        )
    }

    @Test
    fun fernseherMitTouchscreen_ergibtHybrid() {
        val profile = DeviceProfile(
            category = DeviceCategory.ANDROID_TV,
            isTelevisionUi = true,
            hasDpad = true,
            hasTouchscreen = true,
        )
        assertEquals(
            AppUiMode.Hybrid,
            UiModeResolver.resolve(profile, WindowWidthClass.EXPANDED),
        )
    }

    @Test
    fun smartphoneSchmalesFenster_ergibtTouchPhone() {
        val profile = DeviceProfile(
            category = DeviceCategory.PHONE,
            primaryInputMode = PrimaryInputMode.TOUCH,
            hasTouchscreen = true,
        )
        assertEquals(
            AppUiMode.TouchPhone,
            UiModeResolver.resolve(profile, WindowWidthClass.COMPACT),
        )
    }

    @Test
    fun smartphoneMitGamepad_bleibtTouchPhone() {
        val profile = DeviceProfile(
            category = DeviceCategory.PHONE,
            hasTouchscreen = true,
            hasGamepad = true,
        )
        assertEquals(
            AppUiMode.TouchPhone,
            UiModeResolver.resolve(profile, WindowWidthClass.COMPACT),
        )
    }

    @Test
    fun tabletBreitesFenster_ergibtTouchTablet() {
        val profile = DeviceProfile(
            category = DeviceCategory.TABLET,
            hasTouchscreen = true,
        )
        assertEquals(
            AppUiMode.TouchTablet,
            UiModeResolver.resolve(profile, WindowWidthClass.EXPANDED),
        )
    }

    @Test
    fun tabletMitBluetoothFernbedienung_bleibtTouchOberflaeche() {
        // Touch vorhanden -> Touch gewinnt, Fernbedienung funktioniert parallel (Hybrid-Regeln der Shell).
        val profile = DeviceProfile(
            category = DeviceCategory.TABLET,
            hasTouchscreen = true,
            hasDpad = true,
            hasRemoteControl = true,
        )
        assertEquals(
            AppUiMode.TouchTablet,
            UiModeResolver.resolve(profile, WindowWidthClass.MEDIUM),
        )
    }

    @Test
    fun dpadOhneTouchscreen_ergibtTvOberflaeche() {
        val profile = DeviceProfile(hasDpad = true)
        assertEquals(
            AppUiMode.Television,
            UiModeResolver.resolve(profile, WindowWidthClass.EXPANDED),
        )
    }

    @Test
    fun chromebookMitTastaturUndMaus_ergibtDesktop() {
        val profile = DeviceProfile(
            category = DeviceCategory.CHROMEBOOK,
            hasKeyboard = true,
            hasMouse = true,
        )
        assertEquals(
            AppUiMode.DesktopLike,
            UiModeResolver.resolve(profile, WindowWidthClass.EXPANDED),
        )
    }

    @Test
    fun foldable_ergibtFoldableShell() {
        val profile = DeviceProfile(
            category = DeviceCategory.FOLDABLE,
            hasTouchscreen = true,
        )
        assertEquals(
            AppUiMode.Foldable,
            UiModeResolver.resolve(profile, WindowWidthClass.MEDIUM),
        )
    }

    @Test
    fun unbekanntesGeraetOhneEingaben_ergibtSichereHybrideShell() {
        assertEquals(
            AppUiMode.Hybrid,
            UiModeResolver.resolve(DeviceProfile.UNKNOWN, WindowWidthClass.COMPACT),
        )
    }

    @Test
    fun manuelleUeberschreibungTv_schlaegtAutomatik() {
        val profile = DeviceProfile(
            category = DeviceCategory.PHONE,
            hasTouchscreen = true,
        )
        assertEquals(
            AppUiMode.Television,
            UiModeResolver.resolve(profile, WindowWidthClass.COMPACT, UiModeOverride.TV),
        )
    }

    @Test
    fun manuelleUeberschreibungTablet_schlaegtAutomatik() {
        val profile = DeviceProfile(
            category = DeviceCategory.ANDROID_TV,
            isTelevisionUi = true,
            hasDpad = true,
        )
        assertEquals(
            AppUiMode.TouchTablet,
            UiModeResolver.resolve(profile, WindowWidthClass.EXPANDED, UiModeOverride.TABLET),
        )
    }
}
