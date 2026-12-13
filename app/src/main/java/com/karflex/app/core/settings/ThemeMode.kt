package com.karflex.app.core.settings

import androidx.appcompat.app.AppCompatDelegate

/** App theme choice (US-12). Stored as [storageValue]; shown in this order in the picker. */
enum class ThemeMode(
    val storageValue: String,
    val nightMode: Int,
) {
    SYSTEM("system", AppCompatDelegate.MODE_NIGHT_FOLLOW_SYSTEM),
    LIGHT("light", AppCompatDelegate.MODE_NIGHT_NO),
    DARK("dark", AppCompatDelegate.MODE_NIGHT_YES),
    ;

    companion object {
        val DEFAULT = SYSTEM

        /** Unknown or missing values fall back to System, so a corrupted pref never breaks the app. */
        fun fromStorage(value: String?): ThemeMode = entries.firstOrNull { it.storageValue == value } ?: DEFAULT
    }
}
