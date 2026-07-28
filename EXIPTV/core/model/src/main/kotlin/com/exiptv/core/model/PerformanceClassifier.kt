package com.exiptv.core.model

/**
 * Bestimmt das Leistungsprofil aus realen Kennzahlen.
 * Reine Funktion, vollstaendig unit-testbar.
 */
object PerformanceClassifier {

    fun classify(
        isLowRamDevice: Boolean,
        memoryClassMb: Int,
        cpuCores: Int,
        sdkInt: Int,
    ): DevicePerformanceClass = when {
        isLowRamDevice || memoryClassMb in 1..128 || cpuCores in 1..2 ->
            DevicePerformanceClass.LOW_END

        memoryClassMb >= 256 && cpuCores >= 6 && sdkInt >= 28 ->
            DevicePerformanceClass.HIGH_END

        else -> DevicePerformanceClass.STANDARD
    }
}
