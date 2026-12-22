# QuizPulse for Android

A native Android version of QuizPulse, built with Kotlin and Jetpack Compose. It reads questions from the same Google Sheet as the web app.

**[Download the APK](QuizPulse.apk)** (Android 8.0 or later). Android will ask you to allow installs from your browser or file manager. If an older QuizPulse is installed and the update is refused, uninstall it first, because builds made on different machines are signed with different keys.

<p>
  <img src="docs/1-home.png" width="200" alt="Topic board">
  <img src="docs/2-round.png" width="200" alt="Round options">
  <img src="docs/3-quiz.png" width="200" alt="Quiz screen">
  <img src="docs/4-results.png" width="200" alt="Results screen">
</p>

## Features (same as the web app)

- Live questions from the Google Sheet (gviz JSON endpoint)
- A topic board as the home screen, with one tap to start a mixed round
- Each category has its own colour and illustration, used throughout its rounds
- Topic, difficulty and length options with live question counts, so every round offered can be played
- Results list what you missed, with a replay button. Missed questions are kept until you get them right
- Best score per category, light and dark themes, and layouts for landscape and large text
- Sound effects synthesized on the device with a mute toggle, vibration, confetti at 80% or higher, and sharing
- Pressing back during a round asks before leaving

## Build

Requirements: JDK 17+ and the Android SDK (platform 35).

```bash
cd android
./gradlew assembleDebug          # app/build/outputs/apk/debug/app-debug.apk
./gradlew installDebug           # install on a connected device or emulator
./gradlew testDebugUnitTest      # unit tests
```

You can also open the `android/` folder in Android Studio and click Run.

To build a release, run `./gradlew assembleRelease`. It produces an unsigned, R8-minified APK. `QuizPulse.apk` is that build signed with a throwaway key, which is fine for sideloading. Use your own key with `apksigner` before you publish to a store.

### Screenshot previews

`ScreenshotTest` renders each screen on the JVM with Robolectric:

```bash
./gradlew testDebugUnitTest -Dscreenshots.dir=/path/to/out
```

## Layout

```
app/src/main/java/com/quizpulse/app/
├── MainActivity.kt        # edge-to-edge host, screen switching, back handling
├── QuizViewModel.kt       # all game state & logic
├── data/                  # Sheet fetch/parse, round options, SharedPreferences
├── fx/                    # SoundEngine (AudioTrack synth), Haptics
└── ui/                    # Compose screens, category looks, components, confetti, theme
```

The spreadsheet ID is set in `data/Models.kt` (`Config.SPREADSHEET_ID`).

Sheet columns: Category, Subcategory, Difficulty, Question, Correct Answer, Incorrect 1 to 3, and an optional Explanation shown after the question is answered.

Category colours and illustrations are in `ui/Looks.kt` and mirror the `T` table in the web app's `index.html`. A category added to the sheet without an entry there gets a neutral fallback.

The typeface is [Gabarito](https://github.com/naipefoundry/gabarito), under the SIL Open Font License (`app/src/main/assets/Gabarito-OFL.txt`).
