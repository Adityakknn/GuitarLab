package com.guitarlab.app

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

@Composable
fun LearningScreen(
    lessons: List<Lesson>, completed: Set<String>, selected: String?, onSelect: (String?) -> Unit,
    settings: String, onSettings: () -> Unit, heading: String, progress: String,
    back: String, correct: String, done: String, unavailable: String,
    requires: (String) -> String, minutes: (Int) -> String, onComplete: (String) -> Unit
) {

    val lesson = lessons.find { it.id == selected }
    MaterialTheme {
        Surface(modifier = Modifier.fillMaxSize()) {
            key(selected) {
                Column(
                    Modifier.safeDrawingPadding().verticalScroll(rememberScrollState()).padding(24.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    if (lesson == null) {
                        Text(heading, style = MaterialTheme.typography.headlineMedium)
                        TextButton(onClick = onSettings) { Text(settings) }
                        if (lessons.isEmpty()) Text(unavailable) else Text(progress)
                        lessons.forEach { item ->
                            val available = item.isAvailable(completed)
                            OutlinedButton(onClick = { onSelect(item.id) }, enabled = available, modifier = Modifier.fillMaxWidth()) {
                                Text(if (item.id in completed) "${item.title} · $done" else item.title)
                            }
                            if (!available) {
                                val missing = lessons.filter { it.id in item.prerequisites && it.id !in completed }
                                Text(requires(missing.joinToString { it.title }))
                            }
                        }
                    } else {
                        var choice by rememberSaveable { mutableStateOf<Int?>(null) }
                        TextButton(onClick = { onSelect(null) }) { Text(back) }
                        Text(lesson.title, style = MaterialTheme.typography.headlineMedium)
                        Text(minutes(lesson.estimatedMinutes))
                        Text(lesson.objective, style = MaterialTheme.typography.titleMedium)
                        Text(lesson.body)
                        Text(lesson.question, style = MaterialTheme.typography.titleMedium)
                        lesson.choices.forEachIndexed { index, label ->
                            OutlinedButton(onClick = {
                                choice = index
                                if (lesson.isCorrect(index)) onComplete(lesson.id)
                            }, modifier = Modifier.fillMaxWidth()) { Text(label) }
                        }
                        choice?.let { Text(if (lesson.isCorrect(it)) correct else lesson.hint) }
                    }
                }
            }
        }
    }
}
