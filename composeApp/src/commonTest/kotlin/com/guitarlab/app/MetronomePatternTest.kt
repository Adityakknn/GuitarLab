package com.guitarlab.app

import kotlin.test.*

class MetronomePatternTest {
    @Test fun pulsePlacementAndVisualBeatAgreeAcrossTheLoopBoundary() {
        val pattern = MetronomePattern(137, 3, 4)
        assertEquals(pattern.pulseFrame(12), pattern.frameCount)
        for (beat in 0..2) {
            val frame = pattern.pulseFrame(beat * 4).toLong()
            assertEquals(beat, pattern.beatAt(frame))
            assertEquals(beat, pattern.beatAt(frame + pattern.frameCount))
        }
        assertEquals(2, pattern.beatAt(pattern.frameCount - 1L))
    }

    @Test fun fastestSubdivisionsFitAndLeaveSilenceBetweenClicks() {
        val pattern = MetronomePattern(300, 2, 4)
        val pcm = pattern.render()
        assertEquals(8820, pcm.size)
        for (pulse in 0 until 8) {
            val start = pattern.pulseFrame(pulse)
            assertTrue(pcm[start + 1] > 0)
            assertEquals(0, pcm[start + 600].toInt())
        }
        assertEquals(176400, MetronomePattern(30, 4, 1).frameCount)
    }

    @Test fun tapsAverageAndExpire() {
        val taps = TapTempo()
        assertNull(taps.tap(0))
        assertEquals(120, taps.tap(500))
        assertEquals(120, taps.tap(1000))
        assertNull(taps.tap(4000))
        assertEquals(60, taps.tap(5000))
    }
}
