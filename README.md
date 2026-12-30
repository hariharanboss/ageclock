# AgeClock

[![Website](https://img.shields.io/badge/Website-3D%20Showcase-00E5FF?logo=githubpages&logoColor=white)](https://hariharanboss.github.io/ageclock/)
[![Android CI](https://github.com/hariharanboss/ageclock/actions/workflows/android-ci.yml/badge.svg)](https://github.com/hariharanboss/ageclock/actions/workflows/android-ci.yml)
[![Latest Release](https://img.shields.io/github/v/release/hariharanboss/ageclock?label=Release)](https://github.com/hariharanboss/ageclock/releases/latest)
[![Platform](https://img.shields.io/badge/Android-8.0%2B%20(API%2026)-3DDC84?logo=android&logoColor=white)](https://developer.android.com)
[![Kotlin](https://img.shields.io/badge/Kotlin-2.2.10-7F52FF?logo=kotlin&logoColor=white)](https://kotlinlang.org)
[![Jetpack Compose](https://img.shields.io/badge/Jetpack%20Compose-Material%203-4285F4?logo=jetpackcompose&logoColor=white)](https://developer.android.com/compose)

**AgeClock** is an Android app and live home screen widget that tracks your exact age in continuous real-time motion — alongside biological vitality estimates, cosmic travel distances, a 90-year "Life in Weeks" matrix, chronological life milestones, and exportable social story cards.

---

## Download

Grab the signed APK (`AgeClock-v2.4.11.apk`) directly from [**GitHub Releases**](https://github.com/hariharanboss/ageclock/releases/latest).

- **Package ID:** `com.example.ageinmotionv2`
- **Minimum Android Version:** Android 8.0 Oreo (API 26)
- **Target SDK:** API 37
- **In-app OTA Updates:** Starting in `v2.4.6`, AgeClock checks GitHub Releases automatically (or via the footer button), verifies the APK's SHA-256 digest, and launches Android's in-place installer while preserving your birth data and home screen widgets.

---

## Screenshots

| Setup | Decimal Years | Age Breakdown | Big Seconds | Next Birthday |
| :---: | :---: | :---: | :---: | :---: |
| <img src="docs/screenshots/setup.png" width="180" alt="Setup screen" /> | <img src="docs/screenshots/clock_decimal.png" width="180" alt="Decimal Years clock face" /> | <img src="docs/screenshots/clock_breakdown.png" width="180" alt="Breakdown clock face" /> | <img src="docs/screenshots/clock_seconds.png" width="180" alt="Big Seconds clock face" /> | <img src="docs/screenshots/clock_birthday.png" width="180" alt="Next Birthday countdown" /> |

| Cosmic Vitality | Life Grid (Weeks) | Milestones | Share Card Export |
| :---: | :---: | :---: | :---: |
| <img src="docs/screenshots/cosmic.png" width="200" alt="Cosmic and biological stats" /> | <img src="docs/screenshots/life_grid.png" width="200" alt="Life in Weeks matrix" /> | <img src="docs/screenshots/milestones.png" width="200" alt="Life milestones" /> | <img src="docs/screenshots/share_card.png" width="200" alt="Share card dialog" /> |

---

## Features

### 1. Live Clock & Home Screen Widget
- **4 Clock Faces** ticking live at 20 FPS (`50ms` refresh):
  - **Decimal Years** — Exact chronological age to 9 decimal places.
  - **Breakdown** — Calendar-aware Years, Months, Days, Hours, Minutes, Seconds, and milliseconds.
  - **Big Seconds** — Total elapsed seconds since birth with millisecond precision.
  - **Next Birthday** — Live countdown to your upcoming birthday and turning age.
- **4 Widget Themes** (`OLED Black`, `Frosted Dark`, `Frosted Light`, `Transparent`) with one-tap **Add to Home Screen** pinning (`AppWidgetManager.requestPinAppWidget`).
- **Live Foreground Widget Service** (`AgeUpdateService`) pauses updates automatically when the screen turns off (`ACTION_SCREEN_OFF`) and resumes on `ACTION_SCREEN_ON` and `BOOT_COMPLETED`.

### 2. Cosmic & Biological Vitality
- Real-time counters (100ms refresh) estimating heartbeats (`80 bpm`), breaths (`16 bpm`), eye blinks (`17.5/min`), and cumulative sleep duration.
- **Cosmic Odyssey** odometers tracking distance traveled in Earth's solar orbit (`29.78 km/s`) and around the Milky Way (`230.0 km/s`).
- **Birth Moon Phase** calculator (synodic lunar cycle illumination & phase) and **Interplanetary Age** across all 8 planets.

### 3. Life in Weeks Matrix
- Interactive `Canvas`-rendered grid of **52 weeks per year**, configurable for **80y**, **90y**, or **100y** target lifespans.
- Color-coded across 6 life eras (`Childhood & Wonder` through `Legacy & Reflection`), with decade filters and a pulsing current-week indicator.
- Tap any week dot to inspect its calendar date range, life era, and global week number.

### 4. Life Milestones
- Chronological milestones across **Time Giants** (days/hours/seconds), **Biological**, **Cosmic & Lunar** (full moons & cosmic distances), and **Anniversaries** (including Silver Birthday and Golden Decades).
- Filter by `All`, `Unlocked`, `Upcoming`, or category, inspect milestone details with confetti celebration on unlocked items, and share via Android share sheet.

### 5. Shareable Story Cards
- Renders high-resolution PNG cards on `Canvas` in **9:16 Story (`1080×1920`)** and **1:1 Square (`1080×1080`)** formats across 4 themes (`OLED Dark`, `Cosmic Purple`, `Champagne Gold`, `Clean Light`).
- Save directly to `Pictures/AgeClock` via `MediaStore` or share via `FileProvider`.

---

## Tech Stack & Project Structure

- **Language & Build:** Kotlin `2.2.10`, Android Gradle Plugin `9.3.1`, Gradle Kotlin DSL + Version Catalog (`gradle/libs.versions.toml`)
- **UI:** Jetpack Compose (BOM `2026.02.01`), Material 3, Custom Compose `Canvas`
- **Persistence:** Jetpack DataStore Preferences (`1.2.1`) for app preferences + `SharedPreferences` for per-widget configuration
- **Background & Widgets:** Android `AppWidgetProvider` + `RemoteViews` + `specialUse` Foreground `Service` + `WorkManager` (`2.10.0`)

```text
app/src/main/java/com/example/ageinmotionv2/
├── AgeInMotionApplication.kt       # Application & WorkManager configuration
├── MainActivity.kt                 # Single-activity Compose host & widget pinning
├── core/
│   ├── AgeCalculator.kt            # Fractional years, breakdown, elapsed & countdown math
│   ├── CosmicCalculator.kt         # Biological rates, space odometers, moon phase & planets
│   ├── LifeGridCalculator.kt       # 52-week life matrix & era definitions
│   └── MilestonesCalculator.kt     # Chronological milestone engine & rarity tiers
├── data/
│   └── AgePreferences.kt           # DataStore flows & per-widget SharedPreferences
├── ui/
│   ├── ClockFace.kt                # Clock face definitions
│   ├── WidgetTheme.kt              # Widget appearance themes
│   ├── clockfaces/ClockFaces.kt    # Composable clock face renderers
│   ├── navigation/AppNavigation.kt # Bottom navigation tabs
│   ├── screens/                    # SetupScreen, CosmicScreen, LifeGridScreen, MilestonesScreen
│   ├── share/                      # ShareCardDialog, ShareCardModels, ShareImageExporter
│   └── theme/                      # Monochrome light/dark Material 3 theme
└── widget/
    ├── AgeUpdateService.kt         # 20 FPS screen-aware widget updater service
    ├── AgeWidgetReceiver.kt        # AppWidgetProvider & pin callback handler
    └── BootReceiver.kt             # Restarts widget service after device reboot
```

---

## Building Locally

### Prerequisites
- Android Studio / JDK 11+ (tested with Android Studio JBR)
- Android SDK with API 37 installed

### Debug Build & Tests
```bash
# Run unit tests
./gradlew testDebugUnitTest

# Build debug APK
./gradlew assembleDebug
```

### Signed Release Build (Optional)
1. Copy `keystore.properties.example` to `keystore.properties` (gitignored):
   ```properties
   AGECLK_STORE_FILE=ageclock-release-key.jks
   AGECLK_STORE_PASSWORD=your-store-password
   AGECLK_KEY_ALIAS=your-key-alias
   AGECLK_KEY_PASSWORD=your-key-password
   ```
2. Place your `.jks` keystore in the project root (also gitignored) and run:
   ```bash
   ./gradlew assembleRelease
   ```
   If `keystore.properties` is not present, release builds skip signing gracefully.

---

## Contributing

Bug reports, feature ideas, and pull requests are welcome! Please use the templates in [`.github/ISSUE_TEMPLATE/`](.github/ISSUE_TEMPLATE) when opening an issue.
