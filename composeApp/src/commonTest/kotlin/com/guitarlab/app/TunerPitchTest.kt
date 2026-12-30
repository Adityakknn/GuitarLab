package com.guitarlab.app

import kotlin.math.abs
import kotlin.math.pow
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue

class TunerPitchTest {
    @Test fun standardStringsAndDeviation() {
        for ((midi, name) in listOf(40 to "E2", 45 to "A2", 50 to "D3", 55 to "G3", 59 to "B3", 64 to "E4")) {
            val target = 440.0 * 2.0.pow((midi - 69) / 12.0)
            for (cents in listOf(-20.0, 0.0, 20.0)) {
                val reading = assertNotNull(TunerPitch.reading(PitchEstimate(target * 2.0.pow(cents / 1200.0), 0.95, 0.1)))
                assertEquals(midi, reading.midiNote)
                assertEquals(name, reading.noteName)
                assertTrue(abs(reading.cents - cents) < 0.00001)
            }
        }
    }

    @Test fun referenceAndInvalidInputs() {
        val reading = assertNotNull(TunerPitch.reading(PitchEstimate(442.0, 0.9, 0.1), 442.0))
        assertEquals("A4", reading.noteName)
        assertTrue(abs(reading.cents) < 0.00001)
        assertNull(TunerPitch.reading(PitchEstimate(Double.NaN, 0.9, 0.1)))
        assertNull(TunerPitch.reading(PitchEstimate(440.0, Double.NaN, 0.1)))
        assertNull(TunerPitch.reading(PitchEstimate(440.0, 0.9, 0.0)))
        assertNull(TunerPitch.reading(PitchEstimate(440.0, 0.9, 0.1), 0.0))
        assertNull(TunerPitch.reading(PitchEstimate(Double.MIN_VALUE, 0.9, 0.1)))
    }
}
