package com.guitarlab.app

/** String 1 is the thinnest string. Fret 0 represents an open string. */
object StandardFretboard {
    private val openMidi = listOf(64, 59, 55, 50, 45, 40)
    val pitchClasses = listOf("C", "C♯", "D", "D♯", "E", "F", "F♯", "G", "G♯", "A", "A♯", "B")
    val strings = 1..6
    val frets = 0..12

    fun midi(string: Int, fret: Int): Int {
        require(string in strings && fret in frets)
        return openMidi[string - 1] + fret
    }

    fun note(string: Int, fret: Int): String {
        val midi = midi(string, fret)
        return pitchClasses[midi % 12] + (midi / 12 - 1)
    }

    fun pitchClass(string: Int, fret: Int): String = pitchClasses[midi(string, fret) % 12]
}
