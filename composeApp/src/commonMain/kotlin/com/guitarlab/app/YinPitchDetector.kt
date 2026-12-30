package com.guitarlab.app

import kotlin.math.sqrt

data class PitchEstimate(val frequencyHz: Double, val confidence: Double, val rms: Double)

/** Single-window YIN. Samples are normalized PCM in [-1, 1]; null means inconclusive. */
class YinPitchDetector(private val sampleRate: Int, private val size: Int = 4096) {
    private val minFrequency = 65.0
    private val maxFrequency = 1000.0
    private val threshold = 0.12
    private val window = size / 2

    init {
        require(sampleRate in 22050..48000 && size >= 2048)
        require(window > sampleRate / minFrequency)
    }

    fun detect(samples: FloatArray): PitchEstimate? {
        require(samples.size == size)
        if (samples.any { !it.isFinite() || it !in -1f..1f }) return null
        val mean = samples.sumOf { it.toDouble() } / size
        val rms = sqrt(samples.sumOf { val x = it - mean; x * x } / size)
        if (rms < 0.01) return null
        val maxLag = (sampleRate / minFrequency).toInt().coerceAtMost(window - 1)
        val minLag = (sampleRate / maxFrequency).toInt().coerceAtLeast(2)
        val difference = DoubleArray(maxLag + 1)
        difference[0] = 1.0
        var running = 0.0
        for (lag in 1..maxLag) {
            var sum = 0.0
            for (index in 0 until window) {
                val delta = samples[index].toDouble() - samples[index + lag]
                sum += delta * delta
            }
            running += sum
            difference[lag] = if (running > 0.0) sum * lag / running else 1.0
        }
        var lag = minLag
        while (lag < maxLag && difference[lag] >= threshold) lag++
        if (lag == maxLag) return null
        while (lag + 1 <= maxLag && difference[lag + 1] < difference[lag]) lag++
        if (lag == maxLag) return null
        val left = difference[lag - 1]
        val center = difference[lag]
        val right = difference[lag + 1]
        val curvature = left - 2 * center + right
        val offset = if (curvature > 0.0) (0.5 * (left - right) / curvature).coerceIn(-0.5, 0.5) else 0.0
        return PitchEstimate(sampleRate / (lag + offset), (1.0 - center).coerceIn(0.0, 1.0), rms)
    }
}
