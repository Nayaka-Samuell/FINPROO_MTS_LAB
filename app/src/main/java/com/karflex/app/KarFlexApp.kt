package com.karflex.app

import android.app.Application
import com.karflex.app.core.settings.ThemePreference

/** Applies the saved theme before any screen (including the splash) is created. */
class KarFlexApp : Application() {
    override fun onCreate() {
        super.onCreate()
        ThemePreference(this).applySaved()
    }
}
