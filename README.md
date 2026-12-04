# CarVolf Garage (Android and iOS app)

Kotlin Multiplatform with Compose Multiplatform: one codebase for the Android app now and the iOS app later. It talks to the garage web app's `/api/v1`, which lives in the `CarVolf/BMS-CarVolf` repository (`apps/garage/src/app/api/v1`; design in `docs/architecture/mobile-api-v1.md` there). Change the API there first, then the client here.

| Module | What it holds |
|---|---|
| `shared` | API client (Ktor), models, session and sign-in logic. No UI. |
| `composeApp` | Screens and view models shared by Android and iOS (Compose Multiplatform, Koin). |
| `androidApp` | The Android app: `MainActivity`, Keystore-encrypted session storage, build types. |
| `iosApp` | Not created yet. It needs Xcode; `composeApp` already builds the `ComposeApp` framework for it. |

## Design system

Every screen is built from **GhostM**, the shared `Gm*` components and tokens, which follow the web's Ghost UI design system. Read [docs/design-system.md](docs/design-system.md) before building a screen; debug builds show every component under Account → Developer → GhostM.

## Open in Android Studio

1. File → Open → this folder. Let Gradle sync finish.
2. Pick the `androidApp` run configuration and an emulator, then Run.

Android Studio uses its bundled JDK 21. On the command line, set `JAVA_HOME` to it, then:

```bash
./gradlew :shared:testAndroidHostTest :androidApp:assembleDebug
```

## Which server the app uses

Release builds always use `https://garage.carvolf.com`. Debug builds read `local.properties` (gitignored, never committed):

```properties
sdk.dir=/Users/<you>/Library/Android/sdk
# Default: the local garage app (BMS-CarVolf, apps/garage) as the emulator sees it; run it on :6002 with MOBILE_API_ENABLED=true.
carvolf.apiBaseUrl=http://10.0.2.2:6002
# Staging instead: the garage Preview plus its Protection Bypass for Automation secret.
# carvolf.apiBaseUrl=https://cvbms-garage.vercel.app
# carvolf.vercelBypass=<secret from Vercel>
```

On a phone connected by USB, `10.0.2.2` doesn't exist: forward the port and use `localhost` instead (the forward lasts until the cable is unplugged):

```bash
~/Library/Android/sdk/platform-tools/adb reverse tcp:6002 tcp:6002
```

```properties
carvolf.apiBaseUrl=http://localhost:6002
```

Only debug builds include the bypass secret, and only debug builds allow plain HTTP (to `10.0.2.2` and `localhost`).

## What works today

- Sign-in and sign-out; a 401 from any call returns to sign-in. Accounts with two-step sign-in get a message to use the web.
- Jobs tab: My Jobs and All Open, pull to refresh, refreshed on return from a job card.
- Job card: vehicle, job, customer (with Call), complaint, requested service (tick or skip), services and parts with stock status, inspection points, and Start Work, Pause, Resume and Work Complete as the person's rights and the job card's status allow.
- Account tab: garage, branch and role, garage and branch switching.

Attendance, check-in and inspections, QC and delivery, and customers, vehicles and estimates follow, in that order.
