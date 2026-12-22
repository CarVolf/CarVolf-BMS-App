package com.carvolf.carvolfbms.android

import android.content.Context
import android.content.res.Configuration
import android.graphics.Color
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import androidx.lifecycle.lifecycleScope
import com.carvolf.carvolfbms.app.App
import com.carvolf.carvolfbms.shared.settings.ThemeMode
import com.carvolf.carvolfbms.shared.settings.ThemeStore
import kotlinx.coroutines.flow.drop
import kotlinx.coroutines.launch
import org.koin.android.ext.android.inject

/**
 * The only activity, and the launcher entry. It starts in Theme.CarVolf.Starting: the system splash (AndroidX
 * SplashScreen) is plain white, because Android can't play a full-screen animation there, and uncovers the first
 * Compose frame, where the CarVolf intro (SplashIntro) plays on the same white. The intro plays on a fresh launch
 * only; a recreated activity (rotation, theme change) goes straight on.
 *
 * Don't add a separate splash activity: two launch activities show the splash twice (once for each window).
 */
class MainActivity : ComponentActivity() {
    private val themeStore: ThemeStore by inject()
    private var appliedTheme: ThemeMode? = null

    override fun attachBaseContext(newBase: Context) {
        // The splash and the window background resolve values-night from this activity's configuration. Match it to
        // the saved in-app choice (Light or Dark) so it also applies before Compose starts.
        val mode = ThemeMode.fromName(
            newBase.getSharedPreferences(THEME_PREFS, Context.MODE_PRIVATE).getString(THEME_MODE_KEY, null),
        )
        appliedTheme = mode
        val configuration = Configuration(newBase.resources.configuration)
        val night = when (mode) {
            ThemeMode.Dark -> Configuration.UI_MODE_NIGHT_YES
            ThemeMode.Light -> Configuration.UI_MODE_NIGHT_NO
        }
        configuration.uiMode = (configuration.uiMode and Configuration.UI_MODE_NIGHT_MASK.inv()) or night
        super.attachBaseContext(newBase.createConfigurationContext(configuration))
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        installSplashScreen()
        val startScreen = if (BuildConfig.DEBUG) intent.getStringExtra(EXTRA_SCREEN) else null
        val playIntro = savedInstanceState == null && startScreen == null
        if (playIntro) enableEdgeToEdge(statusBarStyle = style(dark = false), navigationBarStyle = style(dark = false)) else enableEdgeToEdge()
        super.onCreate(savedInstanceState)

        // The configuration above is fixed for this activity's life. When the choice changes in Profile → Appearance,
        // recreate so the window, the next splash and isSystemInDarkTheme() all follow it.
        lifecycleScope.launch {
            themeStore.mode.drop(1).collect { mode -> if (mode != appliedTheme) recreate() }
        }

        // Debug only: `adb shell am start -n com.carvolf.carvolfbms.debug/com.carvolf.carvolfbms.android.MainActivity --es screen 14.2`
        // opens that module screen in the demo, without signing in or the intro.
        setContent {
            // Bar icons follow what the app draws behind them, not the phone's theme: Light Mode on a phone set to
            // dark would otherwise draw white icons on a white bar, and the matte app bar needs white ones in Light Mode.
            App(startScreen = startScreen, playIntro = playIntro, onSystemBarsChange = { bars ->
                enableEdgeToEdge(statusBarStyle = style(bars.statusBarDark), navigationBarStyle = style(bars.navigationBarDark))
            })
        }
    }

    private fun style(dark: Boolean): SystemBarStyle =
        if (dark) SystemBarStyle.dark(Color.TRANSPARENT) else SystemBarStyle.light(Color.TRANSPARENT, Color.TRANSPARENT)

    companion object {
        const val EXTRA_SCREEN = "screen"
        private const val THEME_PREFS = "carvolf_settings"
        private const val THEME_MODE_KEY = "theme_mode"
    }
}
