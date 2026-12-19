# 🔥 Streakly: Habit Tracker for Android

A habit tracker built with **Kotlin** and **Jetpack Compose**. Check off habits every day, build streaks, and see your progress on a GitHub-style heatmap.

## Features
- One-tap daily check-ins with haptic feedback and spring animations
- Current and best streaks, total check-ins, and a 30-day completion rate
- 7-day strip on each card and a 16-week heatmap where you can tap any day to fix a missed check-in
- Custom icon and color for each habit
- Material 3 with Material You dynamic color, dark mode and edge-to-edge layout
- Offline first: data persists with Jetpack DataStore. No account, no internet permission, no tracking

## Tech stack
| Layer | Choice |
|---|---|
| UI | Jetpack Compose, Material 3, Compose animations |
| State | MVVM: `AndroidViewModel` + `StateFlow`, `collectAsStateWithLifecycle` |
| Persistence | Jetpack DataStore (Preferences) with JSON serialization |
| Build | AGP 9.5 (built-in Kotlin), Kotlin 2.5 Compose compiler, R8 shrinking |
| Tests | JUnit unit tests for the streak and statistics logic |

```
app/src/main/java/com/isaactony/streakly/
├── MainActivity.kt          # edge-to-edge host, animated screen switching
├── data/Habit.kt            # model + streak / rate logic (unit-tested)
├── data/HabitRepository.kt  # DataStore persistence
├── ui/HabitViewModel.kt
├── ui/theme/Theme.kt        # Material You + brand fallback palette
├── ui/components/           # ProgressRing, CheckButton, HabitCard
└── ui/screens/              # HomeScreen (+ add sheet), HabitDetailScreen (+ heatmap)
```

## Run it
Open the folder in Android Studio and press Run, or:
```bash
./gradlew installDebug      # to a running emulator/device
./gradlew testDebugUnitTest # unit tests
```

## Publish to Google Play
1. The package name is `com.isaactony.streakly`. It can never change after the first upload.
2. **Create your upload key:** `./make-keystore.sh`. Back up `upload-keystore.jks` and the password. Both are git-ignored.
3. **Build the bundle:** `./gradlew bundleRelease`, which writes `app/build/outputs/bundle/release/app-release.aab`.
4. **Privacy policy** is hosted on GitHub Pages from `docs/`: https://isaactony.github.io/streakly/privacy.html
5. **In the Play Console** ($25 one-time developer fee), create the app, upload the `.aab` to **Testing → Closed testing** first, and fill in the listing, data safety and content rating forms using `store/listing.md`.
   - New personal developer accounts must run a closed test with at least 12 testers for 14 days before Production access unlocks.
6. For each update, bump `versionCode` (and `versionName`) in `app/build.gradle.kts`.

## License
MIT
