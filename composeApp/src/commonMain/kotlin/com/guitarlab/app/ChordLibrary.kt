package com.guitarlab.app

enum class ChordQuality(val formula: String, val intervals: List<Int>) {
    Major("1 3 5", listOf(0, 4, 7)),
    Minor("1 ♭3 5", listOf(0, 3, 7)),
    Dominant7("1 3 5 ♭7", listOf(0, 4, 7, 10)),
    Major7("1 3 5 7", listOf(0, 4, 7, 11)),
    Minor7("1 ♭3 5 ♭7", listOf(0, 3, 7, 10)),
    Sus2("1 2 5", listOf(0, 2, 7)),
    Sus4("1 4 5", listOf(0, 5, 7)),
    Diminished("1 ♭3 ♭5", listOf(0, 3, 6)),
    Augmented("1 3 ♯5", listOf(0, 4, 8)),
    Add9("1 3 5 9", listOf(0, 4, 7, 14)),
    Power("1 5", listOf(0, 7))
}

/** Both six-character patterns run from bass to treble. x = muted, 0 = open. */
class ChordShape(val name: String, fretPattern: String, fingerPattern: String) {
    init { require(fretPattern.length == 6 && fingerPattern.length == 6) }
    val frets = fretPattern.map { if (it == 'x') null else it.digitToInt() }
    val fingers = fingerPattern.map { if (it == 'x') null else it.digitToInt() }
    val midiNotes = frets.mapIndexedNotNull { index, fret -> fret?.let { StandardFretboard.midi(6 - index, it) } }
    fun stringsInDisplayOrder(hand: Hand) = if (hand == Hand.Right) 6 downTo 1 else 1..6
    val hasBarre = fingers.filterNotNull().filter { it > 0 }.groupingBy { it }.eachCount().any { it.value > 1 }

    init {
        require(midiNotes.isNotEmpty())
        require(frets.indices.all { i ->
            when (frets[i]) {
                null -> fingers[i] == null
                0 -> fingers[i] == 0
                else -> fingers[i] in 1..4
            }
        })
    }
}

data class GuitarChord(val name: String, val quality: ChordQuality, val tones: List<String>, val shapes: List<ChordShape>) {
    val root: String get() = tones.first()
}

object ChordLibrary {
    private fun chord(name: String, quality: ChordQuality, tones: String, frets: String, fingers: String,
                      vararg alternatives: ChordShape) = GuitarChord(name, quality, tones.split(" "),
        listOf(ChordShape(name, frets, fingers)) + alternatives)

    val chords = listOf(
        chord("Em", ChordQuality.Minor, "E G B", "022000", "023000"),
        chord("Am", ChordQuality.Minor, "A C E", "x02210", "x02310"),
        chord("E", ChordQuality.Major, "E G♯ B", "022100", "023100"),
        chord("A", ChordQuality.Major, "A C♯ E", "x02220", "x01230"),
        chord("D", ChordQuality.Major, "D F♯ A", "xx0232", "xx0132"),
        chord("G", ChordQuality.Major, "G B D", "320003", "210003"),
        chord("C", ChordQuality.Major, "C E G", "x32010", "x32010",
            ChordShape("C/E", "032010", "032010"), ChordShape("C", "x35553", "x12341")),
        chord("Dm", ChordQuality.Minor, "D F A", "xx0231", "xx0231"),
        chord("F", ChordQuality.Major, "F A C", "133211", "134211"),
        chord("A7", ChordQuality.Dominant7, "A C♯ E G", "x02020", "x01020"),
        chord("Cmaj7", ChordQuality.Major7, "C E G B", "x32000", "x32000"),
        chord("Am7", ChordQuality.Minor7, "A C E G", "x02010", "x02010"),
        chord("Dsus2", ChordQuality.Sus2, "D E A", "xx0230", "xx0120"),
        chord("Dsus4", ChordQuality.Sus4, "D G A", "xx0233", "xx0123"),
        chord("Bdim", ChordQuality.Diminished, "B D F", "x2343x", "x1243x"),
        chord("Caug", ChordQuality.Augmented, "C E G♯", "x3211x", "x3211x"),
        chord("Cadd9", ChordQuality.Add9, "C E G D", "x32033", "x21034"),
        chord("A5", ChordQuality.Power, "A E", "x022xx", "x012xx")
    )

    fun related(chord: GuitarChord): List<GuitarChord> = chords.filter { candidate ->
        candidate != chord && (candidate.root == chord.root || candidate.tones.intersect(chord.tones.toSet()).size >= 2)
    }.take(4)
}
