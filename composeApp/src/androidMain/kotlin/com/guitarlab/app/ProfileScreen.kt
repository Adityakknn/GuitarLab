package com.guitarlab.app

import android.content.Context
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.mapSaver
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

private val profileSaver = mapSaver(
    save = { profile: LearnerProfile -> profile.encode() },
    restore = { fields -> LearnerProfile.decode(fields.mapValues { it.value as String }) }
)

@Composable
internal fun ProfileScreen(
    context: Context, initial: LearnerProfile, firstRun: Boolean,
    onSave: (LearnerProfile) -> Unit, onDismiss: () -> Unit
) {
    var draft by rememberSaveable(stateSaver = profileSaver) { mutableStateOf(initial) }
    val title = context.getString(if (firstRun) R.string.setup else R.string.settings)
    Column(Modifier.fillMaxSize().safeDrawingPadding().verticalScroll(rememberScrollState()).padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(title, style = MaterialTheme.typography.headlineMedium)
        TextButton(onClick = onDismiss) { Text(context.getString(if (firstRun) R.string.skip else R.string.cancel)) }
        ProfileChoice(context.getString(R.string.language), draft.language, Language.entries,
            { context.getString(when (it) {
                Language.Device -> R.string.device
                Language.Indonesian -> R.string.indonesian
                Language.English -> R.string.english
            }) }) { draft = draft.copy(language = it) }
        ProfileChoice(context.getString(R.string.level), draft.experience, Experience.entries,
            { context.getString(when (it) {
                Experience.Beginner -> R.string.beginner
                Experience.Intermediate -> R.string.intermediate
                Experience.Advanced -> R.string.advanced
            }) }) { draft = draft.copy(experience = it) }
        ProfileChoice(context.getString(R.string.guitar), draft.guitar, Guitar.entries,
            { context.getString(when (it) {
                Guitar.Acoustic -> R.string.acoustic
                Guitar.Classical -> R.string.classical
                Guitar.Electric -> R.string.electric
            }) }) { draft = draft.copy(guitar = it) }
        ProfileChoice(context.getString(R.string.hand), draft.hand, Hand.entries,
            { context.getString(if (it == Hand.Left) R.string.left_hand else R.string.right_hand) }
        ) { draft = draft.copy(hand = it) }
        ProfileChoice(context.getString(R.string.goal), draft.goalMinutes, LearnerProfile.dailyGoals,
            { context.getString(R.string.minutes, it) }) { draft = draft.copy(goalMinutes = it) }
        Text(context.getString(R.string.interests), style = MaterialTheme.typography.titleMedium)
        Interest.entries.forEach { interest ->
            val selected = interest in draft.interests
            FilterChip(selected = selected, onClick = {
                draft = draft.copy(interests = if (selected) draft.interests - interest else draft.interests + interest)
            }, label = { Text(context.getString(when (interest) {
                Interest.Chords -> R.string.chords
                Interest.Melody -> R.string.melody
                Interest.Rhythm -> R.string.rhythm
                Interest.Fingerstyle -> R.string.fingerstyle
            })) })
        }
        Button(onClick = { onSave(draft) }, modifier = Modifier.fillMaxWidth()) { Text(context.getString(R.string.save)) }
    }
}

@Composable
private fun <T> ProfileChoice(
    label: String, selected: T, options: List<T>, display: (T) -> String, onSelect: (T) -> Unit
) {
    var expanded by remember { mutableStateOf(false) }
    Box {
        OutlinedButton(onClick = { expanded = true }, modifier = Modifier.fillMaxWidth()) {
            Text("$label · ${display(selected)}")
        }
        DropdownMenu(expanded, { expanded = false }) {
            options.forEach { option ->
                DropdownMenuItem(text = { Text(display(option)) }, onClick = {
                    onSelect(option)
                    expanded = false
                })
            }
        }
    }
}
