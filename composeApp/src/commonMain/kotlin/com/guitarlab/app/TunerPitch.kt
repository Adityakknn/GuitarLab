package com.guitarlab.app

import kotlin.math.abs
import kotlin.math.log2
import kotlin.math.pow
import kotlin.math.roundToInt

data class TunerReading(
    val midiNote: Int,
    val noteName: String,
    val targetFrequencyHz: Double,
    val cents: Double,
    val confidence: Double,
)

/** Converts a reliable pitch estimate to the nearest chromatic note using the selected A4 reference. */
object TunerPitch {
    private val names = listOf("C", "C#", "D", "D#", "E", "F", "F#", "G", "G#", "A", "A#", "B")

    fun reading(estimate: PitchEstimate, referenceHz: Double = 440.0): TunerReading? {
        if (!referenceHz.isFinite() || referenceHz !in 400.0..480.0 ||
            !estimate.frequencyHz.isFinite() || estimate.frequencyHz <= 0.0 ||
            !estimate.confidence.isFinite() || estimate.confidence !in 0.0..1.0 ||
            !estimate.rms.isFinite() || estimate.rms <= 0.0
        ) return null
        val midi = 69.0 + 12.0 * log2(estimate.frequencyHz / referenceHz)
        if (!midi.isFinite() || midi < -0.5 || midi >= 127.5) return null
        val note = midi.roundToInt().coerceIn(0, 127)
        val target = referenceHz * 2.0.pow((note - 69) / 12.0)
        val cents = 1200.0 * log2(estimate.frequencyHz / target)
        if (!cents.isFinite() || abs(cents) > 50.000001) return null
        return TunerReading(note, names[note % 12] + (note / 12 - 1), target, cents, estimate.confidence)
    }
}
