package com.karflex.app.core.settings

import android.content.Context
import androidx.appcompat.app.AppCompatDelegate
import androidx.core.content.edit

/**
 * Remembers the theme choice in its own private prefs file, separate from the session,
 * so logging out keeps the user's theme.
 */
class ThemePreference(
    context: Context,
) {
    private val prefs = context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    fun current(): ThemeMode = ThemeMode.fromStorage(prefs.getString(KEY_THEME, null))

    /** Saves and applies the choice; open screens are recreated by AppCompat with the new colors. */
    fun set(mode: ThemeMode) {
        prefs.edit { putString(KEY_THEME, mode.storageValue) }
        AppCompatDelegate.setDefaultNightMode(mode.nightMode)
    }

    /** Called once at app start, before the first screen is drawn. */
    fun applySaved() {
        AppCompatDelegate.setDefaultNightMode(current().nightMode)
    }

    private companion object {
        const val PREFS_NAME = "karflex_settings"
        const val KEY_THEME = "theme_mode"
    }
}
