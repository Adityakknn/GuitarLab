package com.guitarlab.app

import kotlin.math.*
import kotlin.random.Random
import kotlin.test.*

class YinPitchDetectorTest {
    @Test fun guitarStringsAndDetunedNotesAcrossSampleRates() {
        for (rate in listOf(44100, 48000)) {
            val detector = YinPitchDetector(rate)
            for (frequency in listOf(82.4069, 110.0, 146.8324, 195.9977, 246.9417, 329.6276)) {
                for (cents in listOf(-20.0, 0.0, 20.0)) {
                    val target = frequency * 2.0.pow(cents / 1200.0)
                    val pcm = FloatArray(4096) { i ->
                        val phase = 2 * PI * target * i / rate
                        (0.2 * sin(phase) + 0.1 * sin(2 * phase) + 0.05).toFloat()
                    }
                    val result = assertNotNull(detector.detect(pcm), "$target Hz at $rate")
                    assertTrue(abs(1200 * log2(result.frequencyHz / target)) < 5, "$result vs $target")
                    assertTrue(result.confidence > 0.85)
                }
            }
        }
    }

    @Test fun rejectsSilenceWeakSignalsNoiseAndInvalidPcm() {
        val detector = YinPitchDetector(44100)
        assertNull(detector.detect(FloatArray(4096) { 0.4f }))
        assertNull(detector.detect(FloatArray(4096) { (0.001 * sin(2 * PI * 110 * it / 44100)).toFloat() }))
        val random = Random(23)
        assertNull(detector.detect(FloatArray(4096) { random.nextFloat() * 0.5f - 0.25f }))
        assertNull(detector.detect(FloatArray(4096) { Float.NaN }))
    }
}
