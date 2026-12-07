import java.util.Properties
import org.jetbrains.kotlin.gradle.dsl.JvmTarget

plugins {
    alias(libs.plugins.androidApplication)
    alias(libs.plugins.kotlinAndroid)
    alias(libs.plugins.composeCompiler)
}

/*
 * Per-developer settings live in local.properties (gitignored, never committed):
 *   carvolf.apiBaseUrl=http://10.0.2.2:6002        # debug API; default is the local garage app
 *   carvolf.vercelBypass=<staging bypass secret>    # only when pointing debug at staging
 *   carvolf.releaseApiBaseUrl=https://...           # required to build release
 * Release builds never carry the bypass secret.
 */
val local = Properties().apply {
    rootProject.file("local.properties").takeIf { it.exists() }?.inputStream()?.use { load(it) }
}
fun quoted(value: String) = "\"" + value.replace("\\", "\\\\").replace("\"", "\\\"") + "\""

kotlin {
    // Target JVM 17 bytecode without requiring a JDK 17 install (builds with any JDK >= 17).
    compilerOptions { jvmTarget.set(JvmTarget.JVM_17) }
}

android {
    namespace = "com.carvolf.carvolfbms.android"
    compileSdk = libs.versions.android.compileSdk.get().toInt()

    defaultConfig {
        applicationId = "com.carvolf.carvolfbms"
        minSdk = libs.versions.android.minSdk.get().toInt()
        targetSdk = libs.versions.android.targetSdk.get().toInt()
        versionCode = 1
        versionName = "0.1.0"
    }

    buildTypes {
        debug {
            applicationIdSuffix = ".debug"
            buildConfigField("String", "API_BASE_URL", quoted(local.getProperty("carvolf.apiBaseUrl", "http://10.0.2.2:6002")))
            buildConfigField("String", "VERCEL_BYPASS", quoted(local.getProperty("carvolf.vercelBypass", "")))
        }
        release {
            // No production URL is assumed: set carvolf.releaseApiBaseUrl (or CARVOLF_RELEASE_API_BASE_URL in CI).
            val releaseUrl = local.getProperty("carvolf.releaseApiBaseUrl") ?: System.getenv("CARVOLF_RELEASE_API_BASE_URL") ?: ""
            buildConfigField("String", "API_BASE_URL", quoted(releaseUrl))
            buildConfigField("String", "VERCEL_BYPASS", quoted(""))
            isMinifyEnabled = true
            proguardFiles(getDefaultProguardFile("proguard-android-optimize.txt"), "proguard-rules.pro")
        }
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }

    buildFeatures {
        buildConfig = true
        compose = true
    }

    packaging {
        resources.excludes += "/META-INF/{AL2.0,LGPL2.1}"
    }
}

dependencies {
    implementation(projects.shared)
    implementation(libs.androidx.activity.compose)
    implementation(libs.kotlinx.coroutines.android)
}

// A release build must know its server; fail early instead of shipping an app that can't sign in.
tasks.matching { it.name == "preReleaseBuild" }.configureEach {
    val url = local.getProperty("carvolf.releaseApiBaseUrl") ?: System.getenv("CARVOLF_RELEASE_API_BASE_URL")
    doFirst {
        require(!url.isNullOrBlank() && url.startsWith("https://")) {
            "Set carvolf.releaseApiBaseUrl (https) in local.properties or CARVOLF_RELEASE_API_BASE_URL to build release."
        }
    }
}
