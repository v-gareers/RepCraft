# RepCraft

**RepCraft** is an offline-first Android strength training and workout tracking application built with Kotlin, Jetpack Compose, Material Design 3, and Room. It guides lifters from first-launch onboarding through daily workout planning, live set-and-rest logging, personal record tracking, and weekly body-weight check-ins—with all user data stored privately on-device.

---

## Features

- **First-Launch Onboarding:** Collects your name, starting weight, age, height, weekly workout target (`3–6` days/week), weight unit (`kg` or `lbs`), and rest-timer haptic preference, starting with a `0 Days Streak`.
- **Daily Plan & 7-Day Streak:** Shows live date/time, weekly streak tracker, dynamic workout header (e.g., `Push · Chest & Shoulders`, `Pull · Back & Biceps`, `Legs · Legs`, `Custom · ...`) derived from your selected exercises, and a preview of today's exercises above **START**.
- **6-Muscle-Group Exercise Selector:** Organizes exercises across **Chest**, **Back**, **Shoulders**, **Biceps**, **Triceps**, and **Legs**, plus a modal sheet to create custom exercises with configurable rest durations (`60s`, `90s`, `120s`).
- **Active Workout & Rest Timer:** Interactive set pills, weight/rep steppers, live workout progress bar, full-screen color-shifting rest countdown (`-15s`, `+15s`, Skip), and a high-contrast **TIME'S UP!** screen accompanied by a chime sound and optional haptic vibration when rest completes.
- **Workout Completed Summary:** Celebrates finished sessions, displays completed set totals, and updates your daily streak.
- **Personal Records (PRs):** Tracks all-time best lifts automatically as sets are logged, filterable across `All`, `Chest`, `Back`, `Shoulders`, `Biceps`, `Triceps`, and `Legs`.
- **Weekly Weight Check-In & Profile:** Logs weekly body-weight entries with a 4-week Canvas trend chart, editable athlete details, and instant `kg` / `lbs` unit conversion across the entire app.

---

## Tech Stack & Frameworks

| Layer | Technology / Library | Version |
| :--- | :--- | :--- |
| **Language** | Kotlin | `2.4.21` |
| **UI Toolkit** | Jetpack Compose (Compose BOM) | `2024.09.00` |
| **Design System** | Material Design 3 (`androidx.compose.material3`) & Material Icons (Core + Extended) | Via Compose BOM |
| **Navigation** | Jetpack Navigation Compose (`androidx.navigation:navigation-compose`) | `2.8.9` |
| **Architecture** | MVVM + Repository Pattern (`AndroidViewModel`, `StateFlow`, `SharedFlow`) | Lifecycle `2.8.7` |
| **Local Database** | Room (`room-runtime`, `room-ktx`, `room-compiler`) | `2.7.0` |
| **Annotation Processing** | KSP (Kotlin Symbol Processing) | `2.3.14` |
| **Async / Concurrency** | Kotlin Coroutines & Flow (`kotlinx-coroutines-android`, `kotlinx-coroutines-core`) | `1.10.2` |
| **Typography** | Bundled local Google Fonts (`Inter` & `JetBrains Mono` `.ttf`) | Local `res/font/` |
| **Audio & Haptics** | Android `ToneGenerator` (`AudioManager.STREAM_MUSIC`) & `VibratorManager` / `Vibrator` | Android Framework |
| **Build System** | Gradle Kotlin DSL (`.gradle.kts`) & Android Gradle Plugin (AGP) | AGP `9.1.1` |
| **Testing** | JUnit, Robolectric, Compose UI Test, AndroidX Test / Espresso | JUnit `4.13.2`, Robolectric `4.16.1` |

---

## Android SDK & App Configuration

- **Application ID:** `com.aistudio.repcraft.xkqpmz`
- **Namespace:** `com.example`
- **Min SDK:** `24` (Android 7.0)
- **Compile SDK:** `36`
- **Target SDK:** `36`
- **Java Target:** `11`
- **Permissions:** `android.permission.VIBRATE` (normal install-time permission for rest-end haptics)
- **External APIs / Backend:** None required — 100% offline local persistence via Room (`RepCraftDatabase`).

---

## Project Structure

```text
.
├── app/
│   ├── build.gradle.kts                # App module dependencies & build configuration
│   └── src/main/
│       ├── AndroidManifest.xml         # App entry & VIBRATE permission
│       ├── java/com/example/
│       │   ├── MainActivity.kt         # Edge-to-edge host, NavHost, rest sound & haptic handlers
│       │   ├── data/
│       │   │   ├── local/              # Room Entities, RepCraftDao, RepCraftDatabase
│       │   │   └── repository/         # RepCraftRepository & WeightUnitHelper
│       │   └── ui/
│       │       ├── RepCraftUiState.kt  # Immutable UI & workout session state models
│       │       ├── RepCraftViewModel.kt# StateFlow orchestration & countdown timer logic
│       │       ├── components/         # Reusable Material 3 cards, buttons, segmented controls, nav bars
│       │       ├── navigation/         # Navigation route constants
│       │       ├── screens/            # Onboarding, DailyPlan, SelectExercises, ActiveWorkout,
│       │       │                       # WorkoutCompleted, PersonalRecords, WeeklyWeightCheckIn, Profile
│       │       └── theme/              # Color tokens, Inter/JetBrains Mono typography, RepCraftTheme
│       └── res/                        # Bundled fonts, adaptive launcher icon, strings, themes
├── gradle/
│   └── libs.versions.toml              # Centralized Gradle Version Catalog
├── build.gradle.kts                    # Top-level Gradle build configuration
└── settings.gradle.kts                 # Project name (RepCraft) and module includes
```

---

## Getting Started

1. **Clone the repository**
   ```bash
   git clone <your-repo-url>
   cd RepCraft
   ```
2. **Open in Android Studio** (Ladybug / Meerkat or newer with JDK 17+ for Gradle) and let Gradle sync, or build from the terminal:
   ```bash
   ./gradlew assembleDebug
   ```
3. **Install on a connected Android device (via USB debugging):**
   ```bash
   ./gradlew installDebug
   ```

No API keys, `.env` configuration, or Firebase setup are needed to build or run the app.
