package com.carvolf.carvolfbms.android

import android.content.Context
import androidx.core.content.edit
import com.carvolf.carvolfbms.shared.settings.ThemeMode
import com.carvolf.carvolfbms.shared.settings.ThemeStore
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow

/** [ThemeStore] in plain SharedPreferences: the choice isn't secret, and it stays across sign-outs. */
class PrefsThemeStore(context: Context) : ThemeStore {
    private val prefs = context.getSharedPreferences("carvolf_settings", Context.MODE_PRIVATE)
    private val state = MutableStateFlow(ThemeMode.fromName(prefs.getString(KEY_MODE, null)))
    override val mode: StateFlow<ThemeMode> = state

    override fun set(mode: ThemeMode) {
        prefs.edit { putString(KEY_MODE, mode.name) }
        state.value = mode
    }

    private companion object {
        const val KEY_MODE = "theme_mode"
    }
}
