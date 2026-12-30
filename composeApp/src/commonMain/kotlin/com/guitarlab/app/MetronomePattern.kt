package com.guitarlab.app

import kotlin.math.PI
import kotlin.math.exp
import kotlin.math.roundToInt
import kotlin.math.sin

/** One complete measure. Every click is placed at an absolute PCM frame from its start. */
class MetronomePattern(val bpm: Int, val beats: Int, val subdivision: Int) {
    init {
        require(bpm in 30..300 && beats in 2..4 && subdivision in 1..4)
    }

    val sampleRate = 22050
    private val framesPerPulse = sampleRate * 60.0 / (bpm * subdivision)
    val frameCount = (framesPerPulse * beats * subdivision).roundToInt()
    fun pulseFrame(index: Int): Int = (index * framesPerPulse).roundToInt()

    fun beatAt(frame: Long): Int {
        val position = (frame % frameCount).toInt()
        return (beats - 1 downTo 1).firstOrNull { pulseFrame(it * subdivision) <= position } ?: 0
    }

    fun render(): ShortArray {
        val pcm = ShortArray(frameCount)
        for (pulse in 0 until beats * subdivision) {
            val beat = pulse % subdivision == 0
            val frequency = when {
                pulse == 0 -> 1500
                beat -> 1050
                else -> 700
            }
            val peak = if (beat) 14000 else 7000
            val start = pulseFrame(pulse)
            for (sample in 0 until sampleRate / 50) {
                val seconds = sample.toDouble() / sampleRate
                pcm[start + sample] = (peak * exp(-260 * seconds) * sin(2 * PI * frequency * seconds)).toInt().toShort()
            }
        }
        return pcm
    }
}

/** Average up to four recent tap intervals. An out-of-range interval starts a new sequence. */
class TapTempo {
    private val taps = mutableListOf<Long>()

    fun tap(timeMs: Long): Int? {
        if (taps.isNotEmpty() && timeMs - taps.last() !in 200L..2000L) taps.clear()
        taps.add(timeMs)
        if (taps.size > 5) taps.removeAt(0)
        if (taps.size < 2) return null
        return (60000.0 * (taps.size - 1) / (taps.last() - taps.first())).roundToInt().coerceIn(30, 300)
    }
}
