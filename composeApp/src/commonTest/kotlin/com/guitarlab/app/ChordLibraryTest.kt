package com.guitarlab.app

import kotlin.math.abs
import kotlin.test.*

class ChordLibraryTest {
    @Test fun everyVoicingSoundsExactlyTheNotesOfItsFormula() {
        val pitchNames = StandardFretboard.pitchClasses
        for (chord in ChordLibrary.chords) {
            val root = pitchNames.indexOf(chord.root)
            assertTrue(root >= 0)
            val expected = chord.quality.intervals.map { (root + it) % 12 }
            assertEquals(expected.map { pitchNames[it] }, chord.tones, chord.name)
            for (shape in chord.shapes) {
                assertEquals(expected.toSet(), shape.midiNotes.map { it % 12 }.toSet(), shape.name)
                assertEquals(shape.name.substringAfter('/', chord.root), pitchNames[shape.midiNotes.min() % 12])
            }
        }
        assertEquals(ChordQuality.entries.toSet(), ChordLibrary.chords.map { it.quality }.toSet())
    }

    @Test fun fingersInABarreStayOnOneFretAndLeaveNoLowerFretInside() {
        for (shape in ChordLibrary.chords.flatMap { it.shapes }) {
            for (finger in 1..4) {
                val index = shape.fingers.indices.filter { shape.fingers[it] == finger }
                if (index.size < 2) continue
                val fret = shape.frets[index.first()]!!
                assertTrue(index.all { shape.frets[it] == fret })
                assertTrue((index.first()..index.last()).all { (shape.frets[it] ?: -1) >= fret })
            }
        }
    }

    @Test fun mirroringPreservesTheStringAssignmentsAndMutedStringsAreSilent() {
        val c = ChordLibrary.chords.single { it.name == "C" }.shapes.first()
        assertEquals(listOf(6, 5, 4, 3, 2, 1), c.stringsInDisplayOrder(Hand.Right).toList())
        assertEquals(c.stringsInDisplayOrder(Hand.Right).reversed().toList(), c.stringsInDisplayOrder(Hand.Left).toList())
        assertEquals(listOf(48, 52, 55, 60, 64), c.midiNotes)
    }

    @Test fun previewIsBoundedAndFadesToSilence() {
        val pcm = ChordPreview.render(ChordLibrary.chords.first().shapes.first())
        assertEquals(ChordPreview.sampleRate, pcm.size)
        assertEquals(0, pcm.first().toInt())
        assertEquals(0, pcm.last().toInt())
        assertTrue(pcm.maxOf { abs(it.toInt()) } in 1000..22000)
    }
}
