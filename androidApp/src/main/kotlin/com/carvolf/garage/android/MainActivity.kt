package com.carvolf.garage.android

import android.os.Bundle
import android.os.SystemClock
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import com.carvolf.garage.app.App

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        // Before super.onCreate: shows the branded splash (Theme.CarVolf.Starting).
        val splash = installSplashScreen()
        enableEdgeToEdge()
        super.onCreate(savedInstanceState)

        // Hold the splash for SPLASH_MIN_MS on a fresh launch only; a recreated activity
        // (rotation, theme change, process restore) skips the hold so the app doesn't re-splash.
        // The condition is checked before each frame, so no timer or callback is needed.
        if (savedInstanceState == null) {
            val shownAt = SystemClock.uptimeMillis()
            splash.setKeepOnScreenCondition { (SystemClock.uptimeMillis() - shownAt) < SPLASH_MIN_MS }
        }
        splash.setOnExitAnimationListener { view ->
            view.view.animate().alpha(0f).setDuration(SPLASH_FADE_MS).withEndAction { view.remove() }.start()
        }
        setContent { App() }
    }

    private companion object {
        const val SPLASH_MIN_MS = 3_000L
        const val SPLASH_FADE_MS = 200L
    }
}
