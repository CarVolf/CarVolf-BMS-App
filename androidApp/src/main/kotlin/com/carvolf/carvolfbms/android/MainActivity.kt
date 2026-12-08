package com.carvolf.carvolfbms.android

import android.graphics.Color
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.carvolf.carvolfbms.app.App

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge()
        super.onCreate(savedInstanceState)
        // Debug only: `adb shell am start -n com.carvolf.carvolfbms.debug/com.carvolf.carvolfbms.android.SplashActivity --es screen 14.2`
        // opens that module screen in the demo, without signing in.
        val startScreen = if (BuildConfig.DEBUG) intent.getStringExtra(EXTRA_SCREEN) else null
        setContent {
            // Bar icons follow what the app draws behind them, not the phone's theme: Light Mode on a phone set to
            // dark would otherwise draw white icons on a white bar, and the matte app bar needs white ones in Light Mode.
            App(startScreen = startScreen, onSystemBarsChange = { bars ->
                enableEdgeToEdge(statusBarStyle = style(bars.statusBarDark), navigationBarStyle = style(bars.navigationBarDark))
            })
        }
    }

    private fun style(dark: Boolean): SystemBarStyle =
        if (dark) SystemBarStyle.dark(Color.TRANSPARENT) else SystemBarStyle.light(Color.TRANSPARENT, Color.TRANSPARENT)

    companion object {
        const val EXTRA_SCREEN = "screen"
    }
}
