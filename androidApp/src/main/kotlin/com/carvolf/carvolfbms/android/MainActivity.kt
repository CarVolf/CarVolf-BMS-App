package com.carvolf.carvolfbms.android

import android.graphics.Color
import android.os.Bundle
import androidx.activity.SystemBarStyle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.carvolf.carvolfbms.App

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        // The UI is light-only, so system bar icons stay dark even when the phone is in dark mode.
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.light(Color.TRANSPARENT, Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.light(Color.TRANSPARENT, Color.TRANSPARENT),
        )
        super.onCreate(savedInstanceState)
        val graph = (application as CarVolfApplication).graph
        // Debug only: `adb shell am start -n …/.MainActivity --es screen 14.2` opens the demo on a screen.
        val demoScreen = if (BuildConfig.DEBUG) intent.getStringExtra("screen") else null
        setContent { App(graph, demoAvailable = BuildConfig.DEBUG, demoScreen = demoScreen) }
    }
}
