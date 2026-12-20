# Chess Clock

A simple two-player chess clock for Android.

![Main screen](docs/screenshots/main.png)

## Features

- Separate time and increment (Fischer) for each player, so handicap games are possible
- The clock reacts the moment a finger touches it, not on release
- Click sound on each move, alarm and vibration when a flag falls
- Pause and resume; leaving the app (a call, the Home button) pauses the game
- Reset with a confirmation dialog
- Full-screen landscape layout that keeps the screen on
- English, German, Russian, Ukrainian, French and Spanish

## How to use

1. Open **Settings** to set the time (1–600 minutes) and increment (0–60 seconds) for each side, and turn the sound on or off. The default is 5 minutes + 3 seconds.

   ![Settings screen](docs/screenshots/settings.png)

2. Tap either clock to start the other player's clock.
3. After each move, tap your own clock. Your increment is added and your opponent's clock starts.
4. **Pause** stops the game, and **Resume** continues it. While paused, tapping a clock also continues, starting the other player's clock.
5. When a flag falls, the clock turns red. Press **Reset** to start a new game.

## Requirements

Android 8.0 (API 26) or newer.

## Building

The app is written in plain Java 17 with the Android framework APIs only: no AndroidX or other libraries. JUnit 4 is used for tests.

```bash
./gradlew assembleDebug        # build the APK
./gradlew installDebug         # install on a connected device or emulator
./gradlew testDebugUnitTest    # run unit tests
./gradlew lintDebug            # run Android lint
```

The debug APK is written to `app/build/outputs/apk/debug/`.
