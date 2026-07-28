package com.exiptv.core.model

data class InputCapabilities(
    val hasTouchscreen: Boolean = false,
    val hasDpad: Boolean = false,
    val hasRemoteControl: Boolean = false,
    val hasKeyboard: Boolean = false,
    val hasMouse: Boolean = false,
    val hasGamepad: Boolean = false,
)

data class DisplayCapabilities(
    val widthPx: Int = 0,
    val heightPx: Int = 0,
    val densityDpi: Int = 0,
    val refreshRate: Float = 60f,
    val smallestWidthDp: Int = 0,
)

data class MediaCapabilities(
    val hevcHardwareDecoder: Boolean = false,
    val av1HardwareDecoder: Boolean = false,
    val vp9HardwareDecoder: Boolean = false,
)

data class DeviceProfile(
    val category: DeviceCategory = DeviceCategory.UNKNOWN,
    val primaryInputMode: PrimaryInputMode = PrimaryInputMode.HYBRID,
    val hasTouchscreen: Boolean = false,
    val hasDpad: Boolean = false,
    val hasRemoteControl: Boolean = false,
    val hasKeyboard: Boolean = false,
    val hasMouse: Boolean = false,
    val hasGamepad: Boolean = false,
    val isTelevisionUi: Boolean = false,
    val isAmazonDevice: Boolean = false,
    val isGoogleTvDevice: Boolean = false,
    val isLowRamDevice: Boolean = false,
    val hasGooglePlayServices: Boolean = false,
    val supportsPictureInPicture: Boolean = false,
    val supportsOrientationChanges: Boolean = true,
    val performanceClass: DevicePerformanceClass = DevicePerformanceClass.STANDARD,
) {
    companion object {
        val UNKNOWN = DeviceProfile()
    }
}
