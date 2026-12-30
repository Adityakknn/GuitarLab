package com.guitarlab.app

import android.content.Context
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import kotlinx.coroutines.CancellationException

@Composable
internal fun ChordBrowser(context: Context, hand: Hand) {
    var name by rememberSaveable { mutableStateOf("Em") }
    val chord = ChordLibrary.chords.firstOrNull { it.name == name } ?: ChordLibrary.chords.first()
    var shapeIndex by rememberSaveable(name) { mutableIntStateOf(0) }
    val shape = chord.shapes.getOrElse(shapeIndex) { chord.shapes.first() }
    var expanded by remember { mutableStateOf(false) }
    Text(context.getString(R.string.chord_library), style = MaterialTheme.typography.titleLarge)
    Box {
        OutlinedButton(onClick = { expanded = true }) { Text(context.getString(R.string.pick_chord, chord.name)) }
        DropdownMenu(expanded, { expanded = false }) {
            ChordLibrary.chords.forEach { option ->
                DropdownMenuItem(text = { Text(option.name) }, onClick = {
                    name = option.name
                    expanded = false
                })
            }
        }
    }
    Text(context.getString(R.string.notes_formula, chord.tones.joinToString(" · "), chord.quality.formula))
    if (chord.shapes.size > 1) {
        chord.shapes.forEachIndexed { index, option ->
            FilterChip(selected = shapeIndex == index, onClick = { shapeIndex = index },
                label = { Text(context.getString(R.string.shape_number, index + 1, option.name)) })
        }
    }
    val instructions = shape.stringsInDisplayOrder(hand).joinToString(". ") { string ->
        when (val fret = shape.frets[6 - string]) {
            null -> context.getString(R.string.muted_string, string)
            0 -> context.getString(R.string.open_string, string)
            else -> context.getString(R.string.pressed_string, string, fret, shape.fingers[6 - string])
        }
    }
    Text(context.getString(if (shape.hasBarre || chord.quality == ChordQuality.Diminished)
        R.string.chord_medium else R.string.chord_easy))
    ChordDiagram(shape, hand, instructions)
    Text(context.getString(R.string.diagram_key))
    key(shape) { PreviewButton(context, shape) }
    val related = ChordLibrary.related(chord)
    if (related.isNotEmpty()) {
        Text(context.getString(R.string.related_chords))
        Row {
            related.forEach { item -> TextButton(onClick = { name = item.name }) { Text(item.name) } }
        }
    }
}

@Composable
private fun PreviewButton(context: Context, shape: ChordShape) {
    var playing by remember { mutableStateOf(false) }
    var failed by remember { mutableStateOf(false) }
    StopAudioOnFocusLoss { playing = false }
    LaunchedEffect(playing) {
        if (playing) {
            try {
                playChord(shape)
            } catch (cancelled: CancellationException) {
                throw cancelled
            } catch (error: RuntimeException) {
                failed = true
            } finally {
                playing = false
            }
        }
    }
    Button(enabled = !playing, onClick = { failed = false; playing = true }) {
        Text(context.getString(if (playing) R.string.playing_chord else R.string.play_chord))
    }
    if (failed) Text(context.getString(R.string.preview_failed))
}
