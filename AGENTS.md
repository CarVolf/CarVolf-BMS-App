# Instructions for AI coding agents

This file is the one set of rules for every agent working in this repository: Codex, Gemini in Android Studio,
Antigravity, Claude Code, Cursor and others. `CLAUDE.md` and `GEMINI.md` only point here. Change the rules here.

## The project

CarVolf BMS, the staff app for CarVolf garages. Kotlin Multiplatform with Compose Multiplatform: Android now, iOS later.

| Module | What it holds |
|---|---|
| `shared` | API client (Ktor), models, session and sign-in logic. No UI. |
| `composeApp` | Screens and view models for Android and iOS (Compose Multiplatform, Koin, type-safe navigation). |
| `androidApp` | `MainActivity` (the only activity; it shows the splash), encrypted session storage, build types. |

- **Package and application ID: `com.carvolf.carvolfbms`** everywhere (debug: `com.carvolf.carvolfbms.debug`). Never
  rename it, never reintroduce `carvolfgarage`.
- **App name: CarVolf BMS.**
- The server is the garage web app's `/api/v1` in the `CarVolf/BMS-CarVolf` repository. Change the API there first,
  then the client here. Release builds always use `https://garage.carvolf.com`.
- The 89 screens under `composeApp/.../app/modules/` (26 modules, design ids 02.1–27.3) **show sample data**. Each
  moves to real data, with a view model, when its `/api/v1` endpoint exists: signed in (`ModuleNav.live`) it reads
  the API, and the demo keeps the sample. 02.1, 13.2, 15.1 and 15.2 do so now. Signed-in staff never see sample
  screens. `ModuleRegistry.kt` lists them in order.

## Build and test

Use Android Studio's bundled JDK and the Android SDK:

```bash
export JAVA_HOME="/Applications/Android Studio.app/Contents/jbr/Contents/Home"
export ANDROID_HOME="$HOME/Library/Android/sdk"
./gradlew :shared:testAndroidHostTest :androidApp:assembleDebug :composeApp:compileKotlinIosSimulatorArm64
```

All three must pass before a change is done. Add or update tests in `shared/src/commonTest` for logic changes.

To see a screen on a phone or emulator without signing in (debug builds only):

```bash
adb shell am start -n com.carvolf.carvolfbms.debug/com.carvolf.carvolfbms.android.MainActivity --es screen 14.2
```

Look at what you changed on a device before calling UI work done; a passing build doesn't show layout bugs.

## Design system (Material 3): read `docs/design-system.md` before building a screen

The app uses **official Material 3** (Jetpack Compose `androidx.compose.material3`, multiplatform build
`org.jetbrains.compose.material3`) with CarVolf's colours. The custom GhostM kit (`Gm*`) is gone; don't bring it back.
The short version:

1. Screens use Material 3 components directly: `Button`, `OutlinedButton`, `TextButton`, `IconButton`, `Card`,
   `ListItem`, `OutlinedTextField`, `FilterChip`, `TopAppBar`, `AlertDialog`, `ModalBottomSheet` and
   so on. App composables in `composeApp/.../app/design/components/` exist only where Material 3 has no component
   (number plate, status badge, charts, record cards, the bump `AppNavigationBar`) or for a repeated app rule (`ConfirmDialog`, `SelectField`).
2. Shapes, type scale, component sizes and paddings are Material 3's defaults; don't restyle components. Colours come
   from `MaterialTheme.colorScheme` or `MaterialTheme.carVolf` (status, plates, charts), text from
   `MaterialTheme.typography`, space between components from `Spacing`. No hex values in a feature file.
3. One filled `Button` per screen for the main action; the rest outlined, tonal or text buttons. Create actions are a
   floating action button.
4. Status labels and tones come only from `composeApp/.../app/ui/Status.kt` (`Statuses.<group>`), which mirrors the
   web's `status.ts`. A group the web doesn't have yet is a `localStatusGroup` and should be added to the web.
5. Destructive actions (delete, deactivate, archive, cancel, revert, disconnect) open a `ConfirmDialog` first.
6. `EmptyState` is a full-height block: never put it inside `ScreenColumn`'s scroll.
7. Icons are Material icons (`Icons.Outlined.*`). A new app composable goes in `design/components/` and
   `docs/design-system.md` in the same change.

## Git

- Work on a branch, never on `main`. Open a pull request against `main` on `github.com/XCarVolf/CarVolf_BMS-App`.
- Never force-push and never rewrite pushed history.
- Never commit `local.properties`, keystores, `google-services.json`, `.env` files or any secret. `local.properties`
  holds the SDK path and debug server settings and stays on each machine.
- Small commits with a plain message saying what changed and why.

## When several agents work at once

Give each agent its own branch, or its own git worktree, and its own set of files. Two agents editing the same file
at the same time overwrite each other. Shared files that cause conflicts: `ModuleRegistry.kt`, `Status.kt`,
`design/`, `docs/design-system.md`.
