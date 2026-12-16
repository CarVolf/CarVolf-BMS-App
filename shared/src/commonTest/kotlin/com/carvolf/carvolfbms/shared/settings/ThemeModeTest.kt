package com.carvolf.carvolfbms.shared.settings

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class ThemeModeTest {
    @Test
    fun newInstallStartsLight() {
        assertEquals(ThemeMode.Light, ThemeMode.Default)
        assertEquals(ThemeMode.Light, InMemoryThemeStore().mode.value)
    }

    @Test
    fun lightAndDarkIgnoreThePhone() {
        assertFalse(ThemeMode.Light.isDark(systemDark = true))
        assertTrue(ThemeMode.Dark.isDark(systemDark = false))
    }

    @Test
    fun onlyLightAndDark() {
        assertEquals(listOf(ThemeMode.Light, ThemeMode.Dark), ThemeMode.entries)
        // An older app saved "System": that is now Light.
        assertEquals(ThemeMode.Light, ThemeMode.fromName("System"))
    }

    @Test
    fun savedNamesRoundTripAndUnknownFallsBackToLight() {
        ThemeMode.entries.forEach { assertEquals(it, ThemeMode.fromName(it.name)) }
        assertEquals(ThemeMode.Light, ThemeMode.fromName(null))
        assertEquals(ThemeMode.Light, ThemeMode.fromName("Sepia"))
    }

    @Test
    fun storeRemembersTheChoice() {
        val store = InMemoryThemeStore()
        store.set(ThemeMode.Dark)
        assertEquals(ThemeMode.Dark, store.mode.value)
    }
}
