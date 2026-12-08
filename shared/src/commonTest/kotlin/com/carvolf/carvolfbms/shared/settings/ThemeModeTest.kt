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
    fun systemFollowsThePhone() {
        assertTrue(ThemeMode.System.isDark(systemDark = true))
        assertFalse(ThemeMode.System.isDark(systemDark = false))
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
