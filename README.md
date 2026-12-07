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

1. Open this folder (`CarVolf-BMS App/`) in Android Studio — not the parent folder.
2. Let Gradle sync (it downloads Gradle 8.14.3 per `gradle/wrapper/gradle-wrapper.properties`).
3. If Studio suggests an AGP/Kotlin upgrade, accept it via the AGP Upgrade Assistant.

## Common commands

```bash
./gradlew :androidApp:assembleDebug     # build debug APK
./gradlew :androidApp:installDebug      # install on emulator/device
./gradlew :shared:testDebugUnitTest     # run shared tests (use :shared:allTests once iOS targets exist)
```

Debug builds use applicationId `com.carvolf.carvolfbms.debug` so they can sit beside release builds on one device.

## Sign-in

The app signs garage staff in through the garage app's mobile API (`POST /api/v1/auth/sign-in`,
then `GET /api/v1/me`; design: `BMS-CarVolf/docs/architecture/mobile-api-v1.md`). The session token is
encrypted with an Android Keystore key (`KeystoreSessionStore`) and excluded from backups. A 401 from
any call returns to sign-in. Accounts with two-step sign-in or a temporary password are told to finish
on the web.

| Where | What |
|---|---|
| `shared/.../api` | Ktor client, models, error mapping |
| `shared/.../auth` | `AuthRepository`, `SessionStore` |
| `shared/.../ui` | Theme, design components (`ui/design`), app shell and navigation (`ui/nav`), screens (`ui/screens`), sign-in |
| `androidApp` | `CarVolfApplication` (wiring), `KeystoreSessionStore`, build config |

Which server it talks to comes from `local.properties` (gitignored):

```properties
# Debug default: the local garage app as the emulator sees it (run it with MOBILE_API_ENABLED=true).
carvolf.apiBaseUrl=http://10.0.2.2:6002
# Staging instead: the garage Preview plus its Protection Bypass for Automation secret (debug builds only).
# carvolf.apiBaseUrl=https://<staging host>
# carvolf.vercelBypass=<secret from Vercel>
# Required for release builds (or CARVOLF_RELEASE_API_BASE_URL in CI); must be https.
# carvolf.releaseApiBaseUrl=https://<production host>
```

Only debug builds allow plain HTTP, and only to `10.0.2.2` and `localhost`.

## Screens and design

The UI follows the staff mobile frames in `CarVolf BMS Design System.fig` (page "CRM Reference", sections
"01 — Authentication (Mobile)" to "27 — Vehicle Master (Mobile)"). The `.fig` was decoded locally into
`design/specs/`: one text outline per screen (layers, sizes, colours, auto-layout, text), `INDEX.tsv`,
`COMPONENT_USAGE.txt` and the CarVolf Theme colour variables. `design/specs/BUILD_GUIDE.md` explains the format.

- Theme tokens: `ui/Theme.kt` (`Cv.colors`); shared components: `ui/design/Components.kt`, `ui/design/Charts.kt`.
- Each module is one file in `ui/screens/<module>/` exporting a `Module`; `ui/nav/ScreenRegistry.kt` lists them.
- Bottom tabs: Home (02.1), Bookings (06.2), Vehicles (05.1), Modules (every module and screen), Profile.
- Only sign-in, `/me`, garage/branch switching and sign-out talk to the server. Every other screen shows
  sample data from the design until its API exists. Forgot/reset password and 2FA are UI only.
- Text uses the platform sans-serif: the design's SF Pro Rounded is Apple-only, and Inter isn't bundled.
- Debug builds add "Explore demo" on the sign-in screen to browse the screens without a session; release
  builds don't have it.

## Environments & secrets

Keep API URLs and keys out of source. Add per-environment values via Gradle
`buildConfigField`/product flavors (e.g. `dev`, `preprod`, `prod`), reading secrets
from `local.properties` or CI env vars. Signing keystores and `keystore.properties` are gitignored.
