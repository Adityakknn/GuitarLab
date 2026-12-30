package com.guitarlab.app

import kotlin.test.*

class StandardFretboardTest {
    @Test fun openStringsFollowConventionalNumbering() {
        assertEquals(listOf("E4", "B3", "G3", "D3", "A2", "E2"),
            StandardFretboard.strings.map { StandardFretboard.note(it, 0) })
    }

    @Test fun everyPositionAdvancesOneSemitoneAndRepeatsAtTheOctave() {
        for (string in StandardFretboard.strings) {
            for (fret in 1..12) {
                assertEquals(StandardFretboard.midi(string, fret - 1) + 1, StandardFretboard.midi(string, fret))
            }
            assertEquals(StandardFretboard.pitchClass(string, 0), StandardFretboard.pitchClass(string, 12))
        }
        assertEquals("C4", StandardFretboard.note(2, 1))
        assertEquals("F♯2", StandardFretboard.note(6, 2))
    }

    @Test fun rejectsPositionsOutsideTheDisplayedRange() {
        assertFailsWith<IllegalArgumentException> { StandardFretboard.note(0, 0) }
        assertFailsWith<IllegalArgumentException> { StandardFretboard.note(1, 13) }
    }
}
