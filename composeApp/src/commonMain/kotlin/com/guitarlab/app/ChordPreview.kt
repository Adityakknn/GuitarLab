package com.guitarlab.app

import kotlin.math.PI
import kotlin.math.exp
import kotlin.math.min
import kotlin.math.pow
import kotlin.math.sin

object ChordPreview {
    const val sampleRate = 22050

    /** Each sounding string begins together. A short attack and release prevent clicks. */
    fun render(shape: ChordShape): ShortArray {
        val frequencies = shape.midiNotes.map { 440.0 * 2.0.pow((it - 69) / 12.0) }
        val frames = sampleRate
        return ShortArray(frames) { frame ->
            val seconds = frame.toDouble() / sampleRate
            val attack = min(1.0, frame / (sampleRate * 0.008))
            val release = min(1.0, (frames - 1 - frame) / (sampleRate * 0.04))
            val wave = frequencies.sumOf { sin(2 * PI * it * seconds) } / frequencies.size
            (wave * attack * release * exp(-2.5 * seconds) * 22000).toInt().toShort()
        }
    }
}
