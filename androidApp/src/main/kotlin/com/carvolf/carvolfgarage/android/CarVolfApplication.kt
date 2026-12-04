package com.carvolf.carvolfgarage.android

import android.app.Application
import com.carvolf.carvolfgarage.app.AppEnvironment
import com.carvolf.carvolfgarage.app.appModule
import com.carvolf.carvolfgarage.shared.api.ApiConfig
import org.koin.android.ext.koin.androidContext
import org.koin.core.context.startKoin

class CarVolfApplication : Application() {
    override fun onCreate() {
        super.onCreate()
        val config = ApiConfig(
            baseUrl = BuildConfig.API_BASE_URL,
            vercelBypass = BuildConfig.VERCEL_BYPASS,
            userAgent = "CarVolfMobile/${BuildConfig.VERSION_NAME} Android",
        )
        startKoin {
            androidContext(this@CarVolfApplication)
            modules(appModule(config, KeystoreSessionStore(this@CarVolfApplication), AppEnvironment(developerTools = BuildConfig.DEBUG)))
        }
    }
}
