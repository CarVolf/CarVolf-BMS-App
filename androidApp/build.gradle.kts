import java.util.Properties

plugins {
    alias(libs.plugins.androidApplication)
    alias(libs.plugins.composeCompiler)
}

/*
 * Per-developer settings live in local.properties at the project root (gitignored):
 *   carvolf.apiBaseUrl=http://10.0.2.2:6002          # debug API; default is the local garage app
 *   carvolf.vercelBypass=<Vercel bypass secret>       # unused: staging is no longer deployed (8 Dec 2026)
 * Release builds always use production and never carry the bypass secret.
 */
val localPropertiesFile = rootProject.file("local.properties")
val local = Properties().apply {
    localPropertiesFile.takeIf { it.exists() }?.inputStream()?.use { load(it) }
}
// BuildConfig fields come from local.properties. Track it as an input so changing the debug API URL
// regenerates BuildConfig instead of leaving a stale endpoint in an otherwise up-to-date APK.
// inputs.files, not inputs.file: the file is optional (fresh clones, CI and worktrees have none),
// and a missing file in a file collection is simply not tracked rather than failing validation.
tasks.matching { it.name.endsWith("DebugBuildConfig") }.configureEach {
    inputs.files(localPropertiesFile).withPropertyName("localProperties")
}
/*
 * Release signing. The key and its passwords stay out of the project, in ~/.gradle/gradle.properties:
 *   carvolf.release.storeFile=/Users/<you>/carvolf-bms-release.jks
 *   carvolf.release.storePassword=<password>
 *   carvolf.release.keyAlias=carvolf-bms
 *   carvolf.release.keyPassword=<password>            # optional: the store password when left out
 * Without them a release still builds, unsigned.
 */
fun releaseSigning(name: String): String? = providers.gradleProperty("carvolf.release.$name").orNull?.takeIf { it.isNotBlank() }
fun quoted(value: String) = "\"" + value.replace("\\", "\\\\").replace("\"", "\\\"") + "\""

android {
    namespace = "com.carvolf.carvolfbms.android"
    compileSdk {
        // Compose 1.13 needs API 37.1 to compile against; targetSdk stays separate.
        version = release(libs.versions.android.compileSdk.get().toInt()) { minorApiLevel = 1 }
    }

    defaultConfig {
        applicationId = "com.carvolf.carvolfbms"
        minSdk = libs.versions.android.minSdk.get().toInt()
        targetSdk = libs.versions.android.targetSdk.get().toInt()
        versionCode = 1
        versionName = "CV-1.6"
    }

    val releaseStore = releaseSigning("storeFile")
    if (releaseStore != null) {
        signingConfigs.create("release") {
            storeFile = file(releaseStore)
            storePassword = releaseSigning("storePassword")
            keyAlias = releaseSigning("keyAlias")
            keyPassword = releaseSigning("keyPassword") ?: storePassword
        }
    }

    buildTypes {
        debug {
            applicationIdSuffix = ".debug"
            buildConfigField("String", "API_BASE_URL", quoted(local.getProperty("carvolf.apiBaseUrl", "http://10.0.2.2:6002")))
            buildConfigField("String", "VERCEL_BYPASS", quoted(local.getProperty("carvolf.vercelBypass", "")))
        }
        release {
            signingConfig = signingConfigs.findByName("release")
            isMinifyEnabled = true
            isShrinkResources = true
            proguardFiles(getDefaultProguardFile("proguard-android-optimize.txt"), "proguard-rules.pro")
            buildConfigField("String", "API_BASE_URL", quoted("https://garage.carvolf.com"))
            buildConfigField("String", "VERCEL_BYPASS", quoted(""))
        }
    }

    buildFeatures {
        buildConfig = true
        compose = true
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }

    packaging {
        resources.excludes += "/META-INF/{AL2.0,LGPL2.1}"
    }
}

dependencies {
    implementation(project(":composeApp"))
    implementation(libs.androidx.activity.compose)
    implementation(libs.androidx.core.splashscreen)
    implementation(libs.koin.android)
    implementation(libs.kotlinx.coroutines.android)
}
