package com.guitarlab.app

import android.content.Context
import android.media.AudioTrack
import android.os.SystemClock
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.withContext

@Composable
internal fun MetronomeTool(context: Context) {
    var bpm by rememberSaveable { mutableIntStateOf(80) }
    var beats by rememberSaveable { mutableIntStateOf(4) }
    var subdivision by rememberSaveable { mutableIntStateOf(1) }
    var playing by remember { mutableStateOf(false) }
    var failed by remember { mutableStateOf(false) }
    var beat by remember { mutableIntStateOf(0) }
    val taps = remember { TapTempo() }

    StopAudioOnFocusLoss { playing = false }
    LaunchedEffect(playing, bpm, beats, subdivision) {
        if (playing) {
            try {
                val pattern = MetronomePattern(bpm, beats, subdivision)
                val pcm = withContext(Dispatchers.Default) { pattern.render() }
                useStaticTrack(pcm, pattern.sampleRate) { track ->
                    check(track.setLoopPoints(0, pcm.size, -1) == AudioTrack.SUCCESS)
                    track.play()
                    while (true) {
                        beat = pattern.beatAt(track.playbackHeadPosition.toLong() and 0xffffffffL)
                        delay(24)
                    }
                }
            } catch (cancelled: CancellationException) {
                throw cancelled
            } catch (error: RuntimeException) {
                failed = true
                playing = false
            }
        }
    }

    Text(context.getString(R.string.metro), style = MaterialTheme.typography.titleLarge)
    Text(context.getString(R.string.bpm_value, bpm), style = MaterialTheme.typography.headlineMedium)
    Slider(value = bpm.toFloat(), onValueChange = { bpm = it.toInt() }, valueRange = 30f..300f,
        enabled = !playing)
    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        OutlinedButton(onClick = { bpm-- }, enabled = bpm > 30) { Text("−1") }
        OutlinedButton(onClick = { bpm++ }, enabled = bpm < 300) { Text("+1") }
        TextButton(onClick = { taps.tap(SystemClock.elapsedRealtime())?.let { bpm = it } }) {
            Text(context.getString(R.string.tap_tempo))
        }
    }
    NumberMenu(2..4, beats, { context.getString(R.string.meter_value, it) }) { beats = it }
    NumberMenu(1..4, subdivision, { context.getString(R.string.subdivision_value, it) }) { subdivision = it }
    if (playing) Text(context.getString(R.string.beat_value, beat + 1, beats))
    Button(onClick = { failed = false; playing = !playing }) {
        Text(context.getString(if (playing) R.string.stop_click else R.string.start_click))
    }
    if (failed) Text(context.getString(R.string.preview_failed))
}
