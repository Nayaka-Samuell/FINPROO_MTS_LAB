package com.karflex.app.core.settings

import androidx.appcompat.app.AppCompatDelegate
import org.junit.Assert.assertEquals
import org.junit.Test

class ThemeModeTest {
    @Test
    fun `stored values round trip`() {
        ThemeMode.entries.forEach { assertEquals(it, ThemeMode.fromStorage(it.storageValue)) }
    }

    @Test
    fun `missing or unknown values fall back to system`() {
        listOf(null, "", "DARK", "purple", " dark ").forEach {
            assertEquals(it.toString(), ThemeMode.SYSTEM, ThemeMode.fromStorage(it))
        }
    }

    @Test
    fun `each mode maps to the matching AppCompat night mode`() {
        assertEquals(AppCompatDelegate.MODE_NIGHT_FOLLOW_SYSTEM, ThemeMode.SYSTEM.nightMode)
        assertEquals(AppCompatDelegate.MODE_NIGHT_NO, ThemeMode.LIGHT.nightMode)
        assertEquals(AppCompatDelegate.MODE_NIGHT_YES, ThemeMode.DARK.nightMode)
    }

    @Test
    fun `picker order is system, light, dark with system as default`() {
        assertEquals(listOf(ThemeMode.SYSTEM, ThemeMode.LIGHT, ThemeMode.DARK), ThemeMode.entries)
        assertEquals(ThemeMode.SYSTEM, ThemeMode.DEFAULT)
    }
}
