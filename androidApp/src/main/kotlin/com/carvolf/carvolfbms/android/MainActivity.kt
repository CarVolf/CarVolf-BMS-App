package com.carvolf.carvolfbms.android

import android.os.Bundle
import androidx.activity.ComponentActivity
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
        setContent { App(startScreen = startScreen) }
    }

    companion object {
        const val EXTRA_SCREEN = "screen"
    }
}
