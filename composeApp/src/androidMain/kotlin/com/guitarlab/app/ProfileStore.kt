package com.guitarlab.app

import android.content.SharedPreferences

internal class ProfileStore(private val preferences: SharedPreferences) {
    val configured: Boolean get() = preferences.getBoolean("configured", false)

    fun read(): LearnerProfile = LearnerProfile.decode(preferences.all.mapNotNull { (key, value) ->
        (value as? String)?.let { key to it }
    }.toMap())

    fun save(profile: LearnerProfile) {
        val editor = preferences.edit().putBoolean("configured", true)
        profile.encode().forEach { (key, value) -> editor.putString(key, value) }
        editor.apply()
    }
}
