# CarVolf-BMS-Android

Standalone Kotlin Multiplatform (KMP) project for the **CarVolf BMS** Android app (applicationId `com.carvolf.carvolfbms`).
It is deliberately separate from `BMS-CarVolf` (the pnpm/Turbo web monorepo):
its own git repo, Gradle toolchain, SDK config and secrets.

## Layout

| Module        | What it is                                                                 |
|---------------|-----------------------------------------------------------------------------|
| `shared/`     | KMP library: business logic + Compose Multiplatform UI (`commonMain`), Android specifics in `androidMain`. iOS targets can be added here later. |
| `androidApp/` | Thin Android application shell: `MainActivity` hosting `App()` from `shared`. |

Versions are pinned in `gradle/libs.versions.toml`.

## Requirements

- Android Studio (bundled JBR 21 works; the build targets JVM 17)
- Android SDK platform 36 (`local.properties` → `sdk.dir`, not committed)

## First-time setup

1. Open this folder (`CarVolf-BMS-Android/`) in Android Studio — not the parent folder.
2. Let Gradle sync (it downloads Gradle 8.14.3 per `gradle/wrapper/gradle-wrapper.properties`).
3. Generate the wrapper scripts once so CLI builds work, from the Studio terminal:
   `gradle wrapper` (or run the `wrapper` task in the Gradle tool window). Commit `gradlew`, `gradlew.bat` and `gradle/wrapper/gradle-wrapper.jar`.
4. If Studio suggests an AGP/Kotlin upgrade, accept it via the AGP Upgrade Assistant.

## Common commands

```bash
./gradlew :androidApp:assembleDebug     # build debug APK
./gradlew :androidApp:installDebug      # install on emulator/device
./gradlew :shared:allTests              # run shared tests
```

Debug builds use applicationId `com.carvolf.carvolfbms.debug` so they can sit beside release builds on one device.

## Environments & secrets

Keep API URLs and keys out of source. Add per-environment values via Gradle
`buildConfigField`/product flavors (e.g. `dev`, `preprod`, `prod`), reading secrets
from `local.properties` or CI env vars. Signing keystores and `keystore.properties` are gitignored.
