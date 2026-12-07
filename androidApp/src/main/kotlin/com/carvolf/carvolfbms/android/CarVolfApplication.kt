package com.carvolf.carvolfbms.android

import android.app.Application
import com.carvolf.carvolfbms.AppGraph
import com.carvolf.carvolfbms.api.ApiConfig

class CarVolfApplication : Application() {
    lateinit var graph: AppGraph
        private set

    override fun onCreate() {
        super.onCreate()
        val config = ApiConfig(
            baseUrl = BuildConfig.API_BASE_URL,
            vercelBypass = BuildConfig.VERCEL_BYPASS,
            userAgent = "CarVolfBMS/${BuildConfig.VERSION_NAME} Android",
        )
        graph = AppGraph(config, KeystoreSessionStore(this))
    }
}
