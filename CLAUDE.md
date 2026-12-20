# CLAUDE.md

This file provides guidance to Claude Code (claude.ai/code) when working with code in this repository.

Two-player chess clock for Android: plain Java 17, single `:app` module, framework APIs only (`android.app.Activity`, `android.Theme.Material`, XML layouts). There is no AndroidX, Material library or Kotlin source; the only dependency is JUnit 4 for tests.

## Commands

```bash
./gradlew assembleDebug        # build the APK
./gradlew installDebug         # install on a connected device/emulator
./gradlew testDebugUnitTest    # JVM unit tests
./gradlew testDebugUnitTest --tests 'com.example.chessclock.ChessClockTest.flagFallsAtZero'   # single test
./gradlew lintDebug            # Android lint; report in app/build/reports/
```

The Gradle daemon heap is deliberately capped in `gradle.properties` (8 GB laptop that also runs the emulator); don't raise it casually.

## Architecture

`ChessClock` holds all game logic and must stay free of Android dependencies, which is what lets it be tested on the JVM. `MainActivity` is the UI around it: touch, sound, vibration and rendering. There are no instrumented tests.

**Time model.** Remaining time is never decremented per tick. `ChessClock` stores when the active turn started and computes remaining time from a `now` passed by the caller (`SystemClock.elapsedRealtime()` in the app, plain numbers in tests). The 50 ms `ticker` in `MainActivity` only detects the flag fall and redraws, so its timing does not affect accuracy.

**State machine.** `READY → RUNNING ⇄ PAUSED`, and `RUNNING → FINISHED`. In `READY` and `PAUSED`, tapping either clock starts the *other* one, with no increment (so a tap while paused can change whose turn it is; the Resume button keeps it). While `RUNNING`, only a tap on the active clock counts.

**Flag fall can be detected in three places:** the ticker's `update()`, and inside `tap()` and `pause()`, which call `update()` first. `update()` returns true only once, so after `tap()`/`pause()` `MainActivity` compares the state before and after (`checkTimeOut`) to trigger the alarm. The exception is the `onPause` lifecycle method, which does not check, so a flag fall detected there finishes the game silently. New `ChessClock` calls that can end the game need the same handling.

**Lifecycle.** `onPause` pauses a running game. The clock survives activity recreation through `save()`/`restore()`, a positional `long[]`: keep the two methods in sync when adding fields. `restore()` turns `RUNNING` into `PAUSED`, because the turn start time is not saved.

**Settings.** `Settings` (SharedPreferences) stores times and increments in seconds; `SettingsActivity` shows times in minutes and converts on load and save; `ChessClock` works in milliseconds, and `Settings.newClock()` converts. There is no result passing between activities: `MainActivity.onResume` reloads settings and rebuilds the clock only if it is `READY`. The Settings button is enabled only in `READY`, and the Reset button in `PAUSED` and `FINISHED`. Reset asks for confirmation in a dialog, then creates a new clock from the settings, so after a finished or paused game the order is Reset, then Settings.

**Strings.** All UI text is in `res/values/strings.xml` (English), with translations in `values-de`, `values-ru`, `values-uk`, `values-fr` and `values-es`. A new string must be added to every one of them; `lintDebug` reports missing translations.
