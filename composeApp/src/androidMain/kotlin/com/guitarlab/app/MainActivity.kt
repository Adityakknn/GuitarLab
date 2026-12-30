package com.guitarlab.app

import android.content.Context
import android.content.res.Configuration
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.platform.LocalConfiguration
import org.json.JSONObject
import java.util.Locale

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val profiles = ProfileStore(getSharedPreferences("profile", MODE_PRIVATE))
        val learning = getSharedPreferences("learning", MODE_PRIVATE)
        setContent {
            var profile by remember { mutableStateOf(profiles.read()) }
            var firstRun by remember { mutableStateOf(!profiles.configured) }
            var settings by rememberSaveable { mutableStateOf(false) }
            val navigationState = androidx.compose.runtime.saveable.rememberSaveableStateHolder()
            var completed by remember {
                mutableStateOf(learning.getStringSet("completed", emptySet()).orEmpty().toSet())
            }
            val system = LocalConfiguration.current
            val context = remember(system, profile.language) {
                profile.language.tag?.let { tag ->
                    createConfigurationContext(Configuration(system).apply { setLocale(Locale.forLanguageTag(tag)) })
                } ?: this
            }
            val lessons = remember(context, system) { readLessons(context) }
            val saveProfile: (LearnerProfile) -> Unit = { saved ->
                profiles.save(saved)
                profile = saved
                firstRun = false
                settings = false
            }
            MaterialTheme {
                Surface {
                    if (firstRun || settings) {
                        val dismiss = { if (firstRun) saveProfile(profile) else settings = false }
                        BackHandler(onBack = dismiss)
                        ProfileScreen(context, profile, firstRun, saveProfile, dismiss)
                    } else {
                        navigationState.SaveableStateProvider("navigation") {
                            PracticeNavigation(context, profile, lessons, completed, { settings = true }) { id ->
                                completed = completed + id
                                learning.edit().putStringSet("completed", completed).apply()
                            }
                        }
                    }
                }
            }
        }
    }
}

private fun readLessons(context: Context): List<Lesson> = runCatching {
    val asset = context.getString(R.string.lesson_asset)
    val root = context.assets.open(asset).bufferedReader().use { JSONObject(it.readText()) }
    require(root.getInt("version") == 2)
    val rows = root.getJSONArray("lessons")
    List(rows.length()) { index ->
        val row = rows.getJSONObject(index)
        val choices = row.getJSONArray("choices")
        val prerequisites = row.getJSONArray("prerequisites")
        Lesson(row.getString("id"), row.getString("title"), row.getString("body"),
            row.getString("question"), List(choices.length()) { choices.getString(it) },
            row.getInt("answer"), row.getString("hint"), row.getString("objective"), row.getInt("estimatedMinutes"),
            List(prerequisites.length()) { prerequisites.getString(it) }.toSet())
    }.also { require(it.isNotEmpty() && it.distinctBy(Lesson::id).size == it.size) }
}.getOrDefault(emptyList())
