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
- **App version:** `versionName` in `androidApp/build.gradle.kts` is three plain numbers, with no "CV-". Change
  it only when the owner asks for a new version, never on your own, not even for a new release build (owner's rule,
  24 Dec 2026). When asked, add one to the last number only: 1.6.0, 1.6.1, 1.6.2 … 1.6.10, 1.6.11. Don't move to
  1.7.0 unless the owner asks for that. Add one to `versionCode` in the same change and never lower it, or Android
  refuses the update. Builds can share a version, so name the commit when you hand one over.
- The server is the garage web app's `/api/v1` in the `CarVolf/BMS-CarVolf` repository. Change the API there first,
  then the client here. Release builds always use `https://garage.carvolf.com`.
- The 89 screens under `composeApp/.../app/modules/` (26 modules, design ids 02.1–27.3) **show sample data**. Each
  moves to real data, with a view model, when its `/api/v1` endpoint exists: signed in (`ModuleNav.live`) it reads
  the API, and the demo keeps the sample. 02.1, 13.2, 15.1 and 15.2 do so now; Payments (15.x) left the bottom bar
  on 18 Dec 2026. The Vehicles tab (05.1, 05.2) is the exception: signed in it shows `app/vehicles/` from
  `/api/v1/vehicles` instead of the module screens, with Add Vehicle and Edit Vehicle. Signed-in staff never see sample screens. `ModuleRegistry.kt`
  lists them in order.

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

## Design system (GhostM): read `docs/design-system.md` before building a screen

The short version:

1. Screens use `Gm*` components only, never Material `Button`, `Card`, `TextField`, `AlertDialog` and so on.
2. No raw values in screens: colours from `GmTheme.colors`, text from `GmType`, sizes from `GmSpacing`, `GmRadius`,
   `GmControlSize`, `GmIconSize`. No hex or raw dp padding in a feature file. Margins and padding always come from
   GhostM's role tokens, which hold Android's Material 3 values: `GmSpacing.page` 16 (screen margin), `section` 16,
   `stack` 8 (between cards), `card` 16, `rowHorizontal` 16 / `rowVertical` 12, `field` 16 and `label` 4,
   `fieldInset` 16, `sheet` 16 / `sheetBottom` 24, `dialog` 24, `control` 8. Change a value in `Dimens.kt`, never
   per screen.
3. One `Primary` button per screen; everything else `Outline` or `Ghost`. Nothing fully rounded.
4. Status labels and tones come only from `composeApp/.../app/ui/Status.kt` (`Statuses.<group>`), which mirrors the
   web's `status.ts`. A group the web doesn't have yet is a `localStatusGroup` and should be added to the web.
5. Destructive actions (delete, deactivate, archive, cancel, revert, disconnect) open a `GmConfirmDialog` first.
6. `GmEmptyState` is a full-height lazy list: never put it inside `GmPageColumn`'s scroll.
7. Icons are always Lucide, from `GmIcons`; never Material `Icons.*` or drawables. A new component goes in
   `ghostm/components/`, the showcase (`GhostMScreen.kt`) and `docs/design-system.md` in the same change.
8. Creating anything (job card, estimate, counter sale, part, lead, vehicle…) opens a `GmFormSheet` over the current
   screen, never a screen or route of its own.

## Git

- Work on a branch, never on `main`. Open a pull request against `main` on `github.com/CarVolf/CarVolf-BMS-App`.
- Never force-push and never rewrite pushed history.
- Never commit `local.properties`, keystores, `google-services.json`, `.env` files or any secret. `local.properties`
  holds the SDK path and debug server settings and stays on each machine.
- Small commits with a plain message saying what changed and why.

## When several agents work at once

Give each agent its own branch, or its own git worktree, and its own set of files. Two agents editing the same file
at the same time overwrite each other. Shared files that cause conflicts: `ModuleRegistry.kt`, `Status.kt`,
`GmIcons`, `docs/design-system.md`.
