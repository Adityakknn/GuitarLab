package com.guitarlab.app

import android.content.Context
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.saveable.rememberSaveableStateHolder
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import kotlin.random.Random

private enum class Destination(val label: Int) {
    Home(R.string.home), Learn(R.string.learn), Practice(R.string.practice),
    Tools(R.string.tools), Progress(R.string.activity_progress)
}

@Composable
internal fun PracticeNavigation(
    context: Context, profile: LearnerProfile, lessons: List<Lesson>, completed: Set<String>,
    onSettings: () -> Unit, onComplete: (String) -> Unit
) {
    var tab by rememberSaveable { mutableStateOf(Destination.Home) }
    var selected by rememberSaveable { mutableStateOf<String?>(null) }
    val tabState = rememberSaveableStateHolder()
    val finished = lessons.filter { it.id in completed }
    val progress = context.getString(R.string.progress, finished.size, lessons.size)
    BackHandler(enabled = selected != null || tab != Destination.Home) {
        if (selected != null) selected = null else tab = Destination.Home
    }

    Column(Modifier.fillMaxSize().safeDrawingPadding()) {
        Box(Modifier.fillMaxWidth().weight(1f)) {
            tabState.SaveableStateProvider(tab.name) {
                if (tab == Destination.Learn) {
                    LearningScreen(lessons, completed, selected, { selected = it },
                        context.getString(R.string.settings), onSettings,
                        context.getString(R.string.lesson_path), progress, context.getString(R.string.back),
                        context.getString(R.string.correct), context.getString(R.string.completed),
                        context.getString(R.string.unavailable),
                        { context.getString(R.string.requires_lesson, it) }, { context.getString(R.string.minutes, it) }, onComplete)
                } else {
                    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(20.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        Text(context.getString(tab.label), style = MaterialTheme.typography.headlineMedium)
                        when (tab) {
                            Destination.Home -> {
                                Text(context.getString(R.string.daily_target, profile.goalMinutes))
                                TextButton(onClick = onSettings) { Text(context.getString(R.string.settings)) }
                                Text(progress)
                                val next = lessons.firstOrNull { it.id !in completed && it.isAvailable(completed) }
                                if (next != null) {
                                    Text(next.title, style = MaterialTheme.typography.titleLarge)
                                    Button(onClick = { selected = next.id; tab = Destination.Learn }) {
                                        Text(context.getString(R.string.continue_lesson))
                                    }
                                } else {
                                    Text(context.getString(if (lessons.isEmpty()) R.string.unavailable else R.string.all_complete))
                                }
                            }
                            Destination.Progress -> {
                                Text(progress)
                                if (lessons.isEmpty()) Text(context.getString(R.string.unavailable))
                                else if (finished.isEmpty()) Text(context.getString(R.string.no_completed))
                                finished.forEach { lesson ->
                                    OutlinedButton(onClick = { selected = lesson.id; tab = Destination.Learn }) {
                                        Text(context.getString(R.string.review) + " · " + lesson.title)
                                    }
                                }
                            }
                            Destination.Tools -> GuitarTools(context, profile.hand)
                            Destination.Practice -> NoteQuiz(context)
                            Destination.Learn -> Unit
                        }
                    }
                }
            }
        }
        if (selected == null) {
            NavigationBar {
                Destination.entries.forEach { item ->
                    NavigationBarItem(selected = tab == item, onClick = { tab = item },
                        icon = { Text(context.getString(item.label), style = MaterialTheme.typography.labelMedium) })
                }
            }
        }
    }
}

private enum class GuitarTool(val label: Int) {
    Notes(R.string.note_finder), Chords(R.string.chord_library), Metronome(R.string.metro)
}

@Composable
private fun GuitarTools(context: Context, hand: Hand) {
    var tool by rememberSaveable { mutableStateOf(GuitarTool.Notes) }
    var expanded by remember { mutableStateOf(false) }
    val toolState = rememberSaveableStateHolder()
    Box {
        OutlinedButton(onClick = { expanded = true }) {
            Text(context.getString(R.string.tool_select, context.getString(tool.label)))
        }
        DropdownMenu(expanded, { expanded = false }) {
            GuitarTool.entries.forEach { item ->
                DropdownMenuItem(text = { Text(context.getString(item.label)) },
                    onClick = { tool = item; expanded = false })
            }
        }
    }
    toolState.SaveableStateProvider(tool.name) {
        when (tool) {
            GuitarTool.Notes -> NoteFinder(context)
            GuitarTool.Chords -> ChordBrowser(context, hand)
            GuitarTool.Metronome -> MetronomeTool(context)
        }
    }
}

@Composable
private fun NoteFinder(context: Context) {
    var string by rememberSaveable { mutableIntStateOf(6) }
    var fret by rememberSaveable { mutableIntStateOf(0) }
    Text(context.getString(R.string.note_finder), style = MaterialTheme.typography.titleLarge)
    NumberMenu(StandardFretboard.strings, string, { context.getString(R.string.string_number, it) }) { string = it }
    NumberMenu(StandardFretboard.frets, fret, { context.getString(R.string.fret, it) }) { fret = it }
    Text(StandardFretboard.note(string, fret), style = MaterialTheme.typography.displayMedium)
}

@Composable
internal fun NumberMenu(range: IntRange, selected: Int, label: (Int) -> String, select: (Int) -> Unit) {
    var expanded by remember { mutableStateOf(false) }
    Box {
        OutlinedButton(onClick = { expanded = true }) { Text(label(selected)) }
        DropdownMenu(expanded, { expanded = false }) {
            range.forEach { value ->
                DropdownMenuItem(text = { Text(label(value)) }, onClick = {
                    select(value)
                    expanded = false
                })
            }
        }
    }
}

@Composable
private fun NoteQuiz(context: Context) {
    val fretCount = StandardFretboard.frets.count()
    val positionCount = StandardFretboard.strings.count() * fretCount
    var position by rememberSaveable { mutableIntStateOf(Random.nextInt(positionCount)) }
    var choice by rememberSaveable { mutableStateOf<String?>(null) }
    val string = 1 + position / fretCount
    val fret = position % fretCount
    val answer = StandardFretboard.pitchClass(string, fret)
    Text(context.getString(R.string.note_quiz), style = MaterialTheme.typography.titleLarge)
    Text(context.getString(R.string.quiz_prompt, string, fret))
    StandardFretboard.pitchClasses.chunked(3).forEach { row ->
        Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
            row.forEach { name ->
                OutlinedButton(onClick = { choice = name }, enabled = choice != answer,
                    modifier = Modifier.weight(1f)) { Text(name) }
            }
        }
    }
    if (choice != null) {
        if (choice == answer) {
            Text(context.getString(R.string.quiz_correct, StandardFretboard.note(string, fret)))
            Button(onClick = {
                position = (position + Random.nextInt(1, positionCount)) % positionCount
                choice = null
            }) { Text(context.getString(R.string.next_position)) }
        } else {
            Text(context.getString(R.string.quiz_retry, StandardFretboard.note(string, 0)))
        }
    }
}
