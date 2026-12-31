# CarVolf BMS (Android and iOS app)

Kotlin Multiplatform with Compose Multiplatform: one codebase for the Android app now and the iOS app later. It talks to the garage web app's `/api/v1`, which lives in the `CarVolf/BMS-CarVolf` repository (`apps/garage/src/app/api/v1`; design in `docs/architecture/mobile-api-v1.md` there). Change the API there first, then the client here.

| Module | What it holds |
|---|---|
| `shared` | API client (Ktor), models, session and sign-in logic. No UI. |
| `composeApp` | Screens and view models shared by Android and iOS (Compose Multiplatform, Koin). |
| `androidApp` | The Android app: `MainActivity`, Keystore-encrypted session storage, build types. |
| `iosApp` | Not created yet. It needs Xcode; `composeApp` already builds the `ComposeApp` framework for it. |

Package and application ID: `com.carvolf.carvolfbms` (debug builds `com.carvolf.carvolfbms.debug`, so both fit on one phone).

## Design system

AI agents (Codex, Gemini, Antigravity, Claude Code and others): read [AGENTS.md](AGENTS.md) first.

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
```

Staging is no longer deployed (since 8 Dec 2026): the garage web app deploys only from `main`, to production. Point debug builds at your local garage app, not at a hosted staging.

On a phone connected by USB, `10.0.2.2` doesn't exist: forward the port and use `localhost` instead (the forward lasts until the cable is unplugged):

```bash
~/Library/Android/sdk/platform-tools/adb reverse tcp:6002 tcp:6002
```

```properties
carvolf.apiBaseUrl=http://localhost:6002
```

Only debug builds allow plain HTTP (to `10.0.2.2` and `localhost`).

## Building a release

```bash
./gradlew :androidApp:assembleRelease   # APK, to install directly
./gradlew :androidApp:bundleRelease     # AAB, for Google Play
```

Releases are signed when `~/.gradle/gradle.properties` (outside the project, never committed) names the key; without it they build unsigned:

```properties
carvolf.release.storeFile=/Users/<you>/carvolf-bms-release.jks
carvolf.release.storePassword=<password>
carvolf.release.keyAlias=carvolf-bms
```

Keep the key and its password backed up: phones accept an update only when it is signed with the same key.

## What works today

- Sign-in and sign-out; a 401 from any call returns to sign-in. Accounts with two-step sign-in get a message to use the web.
- Bottom navigation with **Vehicles, Job Cards, Dashboard and Inventory**, each shown only when the person's role
  includes it, then **Staff** for Garage Admins or **Attendance** for everyone else. **Profile** opens from the avatar
  at the top (it is the last tab only when the garage has neither); **Gate Pass** opens from Profile's More card, by role.
- Staff (Garage Admins): the garage's staff with search, a status filter and a call button. Read-only.
- Attendance: the person's own month and totals, and checking in and out with the code on the garage's QR poster and,
  where the garage asks for it, the phone's location (read once, at check-in). The server checks both. Leave requests
  are on the website.
- Dashboard (Overview and Engineer Performance), Payments & Outstanding, and the Parts Catalogue show the chosen
  branch's real numbers from `GET /api/v1/overview`, `/payments`, `/payments/outstanding` and `/parts`, with pull to
  refresh, and reload when Profile switches garage or branch.
- Job Cards: My Jobs and All Open, pull to refresh, refreshed on return from a job card.
- Job card: vehicle, job, customer (with Call), complaint, requested service (tick or skip), services and parts with stock status, inspection points, and Start Work, Pause, Resume and Work Complete as the person's rights and the job card's status allow.
- Profile: garage, branch and role, garage and branch switching, fingerprint unlock, and Appearance (Light Mode, the
  default, Dark Mode or System Default).
- Settings → Services, as on the web: the garage's own services by category with search. Add, edit, turn on or off and
  delete a service, set the parts that go with it, and rename or delete a category. Shown with settings/view while
  CarVolf has Services on for the garage; read-only without the settings right.

Attendance, check-in and inspections, QC and delivery, and customers, vehicles and estimates follow, in that order.

## Module screens (sample data)

Signed in, the app shows only real data: Dashboard Overview (02.1), Payments (15.1, 15.2) and the Parts Catalogue
(13.2) read the API. Settings and every other module are sample data, so they appear only in debug builds' demo mode
(Explore Demo, Profile → All Screens); the rest stay in the code, hidden from staff.

The modules come from the **CarVolf BMS Design System** Figma file (page "CRM Reference",
sections "02 — Dashboard (Mobile)" to "27 — Vehicle Master (Mobile)"), 89 screens in 26 modules: dashboard, leads, customers, vehicles, appointments,
check-in, inspections, estimates, work orders, workshop, QC, inventory, billing, payments, feedback, membership,
CRM, staff, branches, reports, notifications, audit, settings, AI, super admin and vehicle master. They are built
from GhostM like every other screen, and **show sample data** until their `/api/v1` endpoint exists. A screen that has
one reads it when `ModuleNav.live` is true (signed in) and keeps its sample data for the demo.

| Where | What |
|---|---|
| `composeApp/.../app/modules/<module>/<Name>Module.kt` | One module: its screens, addressed by design id ("03.1") |
| `composeApp/.../app/modules/ModuleRegistry.kt` | Every module in design order |
| `composeApp/.../app/ui/Status.kt` | `Statuses.<group>` mirrors the web's `status.ts`; `localStatusGroup` marks the few groups the web doesn't have yet |
| `design/specs/` | The Figma frames decoded to one text outline per screen (layers, sizes, colours, text); `design/tools/` regenerates them |

### Browsing them without a server (debug builds)

The sign-in screen has **Explore Demo**, which opens the app without a session; Profile → **All Screens** lists every
module, hidden ones included. To open one screen directly:

```bash
adb shell am start -n com.carvolf.carvolfbms.debug/com.carvolf.carvolfbms.android.MainActivity --es screen 14.2
```

Release builds have neither.

