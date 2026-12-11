package com.carvolf.carvolfbms.android

import android.content.Context
import android.content.Intent
import android.content.res.Configuration
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.core.app.ActivityOptionsCompat
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import androidx.lifecycle.lifecycleScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.time.Duration.Companion.milliseconds

/**
 * Launcher entry: holds the branded system splash (Theme.CarVolf.Starting) for SPLASH_DURATION_MS on a
 * fresh launch, then hands off to [MainActivity] with a cross-fade and finishes, so Back never returns here.
 *
 * The splash stays up until this activity finishes and is never dismissed on its own. Dismissing it first plays
 * its exit fade and uncovers this activity's window, whose background on Android 11 and older is the same logo
 * (the compat splash sets it), so the logo showed twice before [MainActivity] faded in.
 */
class SplashActivity : ComponentActivity() {
    override fun attachBaseContext(newBase: Context) {
        // The platform splash resolves values-night from the activity configuration. Match that configuration
        // to the saved in-app choice so an explicit Light/Dark mode also applies before Compose starts.
        val mode = newBase.getSharedPreferences(THEME_PREFS, Context.MODE_PRIVATE)
            .getString(THEME_MODE_KEY, null)
        val configuration = Configuration(newBase.resources.configuration)
        configuration.uiMode = when (mode) {
            "Dark" -> (configuration.uiMode and Configuration.UI_MODE_NIGHT_MASK.inv()) or Configuration.UI_MODE_NIGHT_YES
            "Light", null -> (configuration.uiMode and Configuration.UI_MODE_NIGHT_MASK.inv()) or Configuration.UI_MODE_NIGHT_NO
            else -> configuration.uiMode // System Default follows the device's current night mode.
        }
        super.attachBaseContext(newBase.createConfigurationContext(configuration))
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        val splashScreen = installSplashScreen()
        super.onCreate(savedInstanceState)

        if (savedInstanceState == null) {
            splashScreen.setKeepOnScreenCondition { true }
            lifecycleScope.launch {
                delay(SPLASH_DURATION_MS.milliseconds)
                openMain()
            }
        } else {
            // Recreated (e.g. rotated) mid-splash: the delay was cancelled with the old instance, so go on now.
            openMain()
        }
    }

    private fun openMain() {
        val fade = ActivityOptionsCompat.makeCustomAnimation(this, android.R.anim.fade_in, android.R.anim.fade_out)
        val main = Intent(this, MainActivity::class.java)
        // Debug only: pass on the demo screen to open (see MainActivity).
        if (BuildConfig.DEBUG) intent.getStringExtra(MainActivity.EXTRA_SCREEN)?.let { main.putExtra(MainActivity.EXTRA_SCREEN, it) }
        startActivity(main, fade.toBundle())
        finish()
    }

    private companion object {
        const val THEME_PREFS = "carvolf_settings"
        const val THEME_MODE_KEY = "theme_mode"
        const val SPLASH_DURATION_MS = 1_200L
    }
}
