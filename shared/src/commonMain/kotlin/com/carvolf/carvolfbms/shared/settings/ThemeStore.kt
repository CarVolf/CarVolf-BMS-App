package com.carvolf.carvolfbms.shared.settings

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow

/** The app's colour scheme, chosen in Profile → Appearance. */
enum class ThemeMode(val label: String) {
    Light("Light Mode"),
    Dark("Dark Mode"),
    System("System Default");

    /** Whether this mode draws dark, given the phone's own setting [systemDark]. */
    fun isDark(systemDark: Boolean): Boolean = when (this) {
        Light -> false
        Dark -> true
        System -> systemDark
    }

    companion object {
        /** What a new install starts with. */
        val Default = Light

        /** The saved name back to a mode; anything unknown (an older or newer app wrote it) is [Default]. */
        fun fromName(name: String?): ThemeMode = entries.firstOrNull { it.name == name } ?: Default
    }
}

/**
 * Remembers [ThemeMode] on this phone. It isn't tied to a session: it survives sign-out and applies on the
 * sign-in screen too. Platform code supplies one that persists (Android: SharedPreferences).
 */
interface ThemeStore {
    val mode: StateFlow<ThemeMode>
    fun set(mode: ThemeMode)
}

/** Kept in memory only: for iOS (until it has a stored one), tests and previews. */
class InMemoryThemeStore(initial: ThemeMode = ThemeMode.Default) : ThemeStore {
    private val state = MutableStateFlow(initial)
    override val mode: StateFlow<ThemeMode> = state
    override fun set(mode: ThemeMode) { state.value = mode }
}
