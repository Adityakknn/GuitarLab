package com.guitarlab.app

import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioTrack
import android.view.ViewTreeObserver
import androidx.compose.runtime.*
import androidx.compose.ui.platform.LocalView
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.withContext

@Composable
internal fun StopAudioOnFocusLoss(stop: () -> Unit) {
    val view = LocalView.current
    val lifecycle = LocalLifecycleOwner.current.lifecycle
    val latestStop by rememberUpdatedState(stop)
    DisposableEffect(view, lifecycle) {
        val observer = view.viewTreeObserver
        val listener = ViewTreeObserver.OnWindowFocusChangeListener { focused -> if (!focused) latestStop() }
        val lifecycleObserver = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_STOP) latestStop()
        }
        observer.addOnWindowFocusChangeListener(listener)
        lifecycle.addObserver(lifecycleObserver)
        onDispose {
            lifecycle.removeObserver(lifecycleObserver)
            if (observer.isAlive) observer.removeOnWindowFocusChangeListener(listener)
        }
    }
}

internal suspend fun useStaticTrack(pcm: ShortArray, sampleRate: Int, playback: suspend (AudioTrack) -> Unit) {
    val track = AudioTrack.Builder()
        .setAudioAttributes(AudioAttributes.Builder().setUsage(AudioAttributes.USAGE_MEDIA)
            .setContentType(AudioAttributes.CONTENT_TYPE_MUSIC).build())
        .setAudioFormat(AudioFormat.Builder().setEncoding(AudioFormat.ENCODING_PCM_16BIT)
            .setSampleRate(sampleRate).setChannelMask(AudioFormat.CHANNEL_OUT_MONO).build())
        .setBufferSizeInBytes(pcm.size * Short.SIZE_BYTES)
        .setTransferMode(AudioTrack.MODE_STATIC)
        .build()
    try {
        withContext(Dispatchers.IO) { check(track.write(pcm, 0, pcm.size) == pcm.size) }
        playback(track)
    } finally {
        track.release()
    }
}

internal suspend fun playChord(shape: ChordShape) {
    val pcm = withContext(Dispatchers.Default) { ChordPreview.render(shape) }
    useStaticTrack(pcm, ChordPreview.sampleRate) { track ->
        track.play()
        delay(1100)
    }
}
