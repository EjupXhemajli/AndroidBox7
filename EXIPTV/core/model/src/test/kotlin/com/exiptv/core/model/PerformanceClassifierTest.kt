package com.exiptv.core.model

import org.junit.Assert.assertEquals
import org.junit.Test

class PerformanceClassifierTest {

    @Test
    fun lowRamKennzeichnung_ergibtLowEnd() {
        assertEquals(
            DevicePerformanceClass.LOW_END,
            PerformanceClassifier.classify(
                isLowRamDevice = true,
                memoryClassMb = 256,
                cpuCores = 8,
                sdkInt = 34,
            ),
        )
    }

    @Test
    fun wenigSpeicher_ergibtLowEnd() {
        assertEquals(
            DevicePerformanceClass.LOW_END,
            PerformanceClassifier.classify(
                isLowRamDevice = false,
                memoryClassMb = 96,
                cpuCores = 4,
                sdkInt = 30,
            ),
        )
    }

    @Test
    fun zweiKerne_ergibtLowEnd() {
        assertEquals(
            DevicePerformanceClass.LOW_END,
            PerformanceClassifier.classify(
                isLowRamDevice = false,
                memoryClassMb = 192,
                cpuCores = 2,
                sdkInt = 28,
            ),
        )
    }

    @Test
    fun starkeAusstattung_ergibtHighEnd() {
        assertEquals(
            DevicePerformanceClass.HIGH_END,
            PerformanceClassifier.classify(
                isLowRamDevice = false,
                memoryClassMb = 512,
                cpuCores = 8,
                sdkInt = 34,
            ),
        )
    }

    @Test
    fun mittlereAusstattung_ergibtStandard() {
        assertEquals(
            DevicePerformanceClass.STANDARD,
            PerformanceClassifier.classify(
                isLowRamDevice = false,
                memoryClassMb = 192,
                cpuCores = 4,
                sdkInt = 26,
            ),
        )
    }

    @Test
    fun altesAndroidTrotzGuterHardware_ergibtStandard() {
        assertEquals(
            DevicePerformanceClass.STANDARD,
            PerformanceClassifier.classify(
                isLowRamDevice = false,
                memoryClassMb = 512,
                cpuCores = 8,
                sdkInt = 24,
            ),
        )
    }
}
