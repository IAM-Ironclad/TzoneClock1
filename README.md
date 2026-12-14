# World Clock Android App — Technical Documentation & Project Handbook

> **Current Project Name:** `Farhan's lab project` (placeholder name prior to final store branding)  
> **Gradle Root Project Name:** `FarhansLabProject`  
> **Application ID:** `com.aistudio.worldclock.kpxrmq`  
> **Kotlin Package / Namespace:** `com.example`  
> **Minimum / Target / Compile SDK:** `minSdk 24` (Android 7.0) · `targetSdk 36` · `compileSdk 36.1`  
> **Permissions Required:** **None** (100% offline, zero network calls, zero runtime permissions)

This document is a complete, self-contained handover and maintenance guide covering everything built so far, how every component works, how to build and test manually outside AI Studio, and the planned roadmap for multi-platform release (Phones, Tablets, Foldables, Android TV / Google TV, Samsung Galaxy Store, and Amazon Fire TV).

---

## 1. What Has Been Built So Far

### Core Capabilities
1. **Classic Multi-Region Analog World Clocks**
   - Renders crisp, high-precision watch dials with 60 perimeter tick marks (12 bold hour bars, 48 fine minute ticks), upright `1–12` numerals, hour/minute hands, optional sweeping/ticking second hand with counterweight, and a 3D radial metallic center cap.
   - Automatically switches each dial between **Day** (crisp white face) and **Night** (deep midnight blue/slate face) based on the region's local time.

2. **Configurable Watch Dial Calendar Windows (Day / Date / Month)**
   - Every analog clock face (and home-screen widget) can display **Day** (`MON`), **Date** (`05`), and **Month** (`OCT`) inside classic watch aperture windows.
   - Users can independently toggle **Day**, **Date**, and **Month** on or off and assign each to any of the four cardinal watch slots (**12 o'clock / Top**, **3 o'clock / Right**, **6 o'clock / Bottom**, **9 o'clock / Left**).
   - If two or more fields share the same slot (e.g. `Day + Date` at 3 o'clock), the renderer automatically merges them into a divided horizontal bezel frame with hairline separators.
   - Includes quick presets (`9 / 3 / 6` and `Day-Date @ 3`) and a live interactive preview inside the **Dial Settings** dialog.

3. **Offline Astronomical Sunrise & Sunset Day/Night Calculation**
   - Includes a pure-Kotlin offline NOAA/USNO solar equation engine (`SolarCalculator`) and latitude/longitude coordinates for **69 curated global cities** (plus fallback to standard 06:00–18:00 for unmapped system zones).
   - Computes real seasonal sunrise and sunset times per city and date (including polar day/night handling) and displays `Sunrise / Sunset` times in the clock detail modal.
   - Toggleable via **Sunrise/Sunset Day & Night** in the settings menu.

4. **Content-Adaptive Full-Screen Mode & Parallel Grid**
   - **Normal Mode:** Responsive grid (`AUTO_MAX`, `COZY`, `COMPACT`) adapting column count to screen width and orientation.
   - **Full-Screen Mode:** Hides system bars (`WindowInsetsControllerCompat`), captures notch/cutout areas (`LAYOUT_IN_DISPLAY_CUTOUT_MODE_ALWAYS` on Android 11+ / `SHORT_EDGES` on Android 9+), and dynamically computes the optimal `columns × rows` grid (`calculateOptimalFullScreenGrid`) for the exact number of active clocks—so **1 clock fills the entire screen**, **3 clocks stack 1×3 (portrait) or 3×1 (landscape)**, etc.

5. **Meeting Time-Scrubber**
   - Slideable timeline (`-12h` to `+12h` in 15-minute increments, plus `-1h`, `+1h`, and `Live` reset) that simultaneously rotates all analog dials and updates Day/Night states, calendar dates, and Tomorrow/Yesterday labels across every city for quick meeting-overlap planning.

6. **Custom Clock Naming & Reordering**
   - Users can rename any clock card (e.g., `"Tokyo HQ"`, `"Client London"`) and reorder clocks left/right via the clock detail modal. Custom names persist across restarts and sync to home-screen widgets.

7. **Keep Screen On & OLED Desk Protection**
   - **Keep Screen On:** Uses `WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON` and `decorView.keepScreenOn` (zero `WAKE_LOCK` permission needed).
   - **OLED Desk Mode:** Dims watch dial contrast/brightness and applies a smooth **45-second periodic pixel shift** across the display to reduce burn-in on OLED/AMOLED screens used as desk or wall clocks.

8. **Resizable Day/Night Home-Screen Widget**
   - Home-screen `AppWidgetProvider` (`WorldClockWidgetProvider`) + region picker configuration screen (`WorldClockWidgetConfigActivity`).
   - Shares the exact same `DialCanvasRenderer` bitmap drawing logic as the main app, reflects the user's Dial Day/Date/Month configuration, custom clock names, and Sunrise/Sunset Day/Night preference, and updates every minute using non-exact `AlarmManager.set()` (avoiding restricted `SCHEDULE_EXACT_ALARM` permissions).

---

## 2. Tech Stack & Dependencies

Defined in `gradle/libs.versions.toml` and `app/build.gradle.kts`:

| Layer | Technology / Version |
| :--- | :--- |
| **Language** | Kotlin `2.4.21` (JVM target `11`) |
| **Android Gradle Plugin** | AGP `9.1.1` |
| **UI Framework** | Jetpack Compose (`composeBom = 2024.09.00`), Material 3, Material Icons Extended |
| **State & Concurrency** | `ViewModel`, Kotlin Coroutines & `StateFlow`, `collectAsStateWithLifecycle` |
| **Local Storage** | Jetpack `DataStore Preferences` (`1.1.7`) + `SharedPreferences` (widget zone IDs) |
| **Bundled Typography** | Local `.ttf` fonts in `app/src/main/res/font/`: `inter.ttf`, `jetbrains_mono.ttf`, `plus_jakarta_sans.ttf` |
| **Testing** | JUnit 4 (`4.13.2`), Compose UI Test, Coroutines Test, Robolectric (`4.16.1`) |

> **Important Build Note on Unused Dependencies:**  
> `app/build.gradle.kts` includes commented-out template dependencies (Firebase, Room, Retrofit, CameraX, etc.) and the `google-services` / `secrets` plugins from the starter template. **No Firebase or Google Play Services code is active**, and `googleServices` is configured with `MissingGoogleServicesStrategy.WARN` so the project builds cleanly offline without a `google-services.json`.

---

## 3. Architecture & Core Components

The project follows **MVVM + Unidirectional Data Flow**:

```text
ClockPreferencesRepository (DataStore)
          │  Flow<ClockPreferences>
          ▼
  WorldClockViewModel  ◄─── 1-second tickerFlow + transient UI state (scrubber, fullscreen, search)
          │  StateFlow<WorldClockUiState>
          ▼
   WorldClockScreen ──► ClockRegionCard ──► AnalogClockFace ──► DialCanvasRenderer.drawDial()
                    └── ClockDetailDialog / DialCustomizeDialog / RegionPickerSheet
```

Home-screen widgets share the same catalog, preferences, and dial renderer:

```text
WorldClockWidgetProvider ──► ClockPreferencesRepository + RegionCatalog ──► DialCanvasRenderer.drawDial() ──► RemoteViews Bitmap
```

### Complete Source File Map

#### Root Configuration
- `settings.gradle.kts` — Sets `rootProject.name = "FarhansLabProject"`. *(Important: keep spaces and apostrophes out of `rootProject.name` to avoid APK packaging/install issues.)*
- `build.gradle.kts` — Top-level Gradle plugin declarations.
- `app/build.gradle.kts` — SDK levels, `applicationId`, `signingConfigs` (`debugConfig` and `release`), and dependencies.
- `gradle/libs.versions.toml` — Centralized dependency and plugin version catalog.
- `metadata.json` — AI Studio platform display name/description (`name` synced with `app_name`).
- `.env.example` — Template placeholder file (no secrets used or required).

#### Entry Point & Android Manifest
- `app/src/main/AndroidManifest.xml` — Registers `MainActivity`, `WorldClockWidgetConfigActivity`, and `WorldClockWidgetProvider` (`APPWIDGET_UPDATE`, `TIME_SET`, `TIMEZONE_CHANGED`, `DATE_CHANGED`). Declares **zero permissions**.
- `app/src/main/java/com/example/MainActivity.kt` — Enables edge-to-edge UI, applies `FLAG_KEEP_SCREEN_ON`, manages immersive system bar visibility & display cutout capture during Full-Screen Mode, and hosts `WorldClockScreen`.

#### Domain Models (`app/src/main/java/com/example/model/`)
- `ClockModels.kt`
  - `WorldContinent`: Continent filter enum (`ALL`, `AMERICAS`, `EUROPE`, `ASIA`, `MIDDLE_EAST_AFRICA`, `OCEANIA`).
  - `DialSlot`: Cardinal dial window positions (`TOP` / 12 o'clock, `RIGHT` / 3 o'clock, `BOTTOM` / 6 o'clock, `LEFT` / 9 o'clock).
  - `DialCalendarConfig`: Enable/disable flags and `DialSlot` assignments for `Day`, `Date`, and `Month`.
  - `WorldRegion`: Zone ID, city, country/area, continent, search aliases, and optional `latitude`/`longitude`.
  - `ClockSnapshot`: Computed display model for a single clock at a point in time (`hour24`, `hour12`, `minute`, `second`, `dayOfWeekShort`, `dayOfMonth`, `monthShort`, `isDaytime`, digital strings, `dayRelation`, local/UTC offset text, `customName`, `sunriseText`, `sunsetText`).
  - `ClockGridDensity`: `AUTO_MAX`, `COMPACT`, `COZY`.
  - `ClockPreferences`: Full persisted user preferences state.

#### Data & Astronomical Engine (`app/src/main/java/com/example/data/`)
- `SolarCalculator.kt` — Pure-Kotlin NOAA/USNO sunrise/sunset calculator (`computeSolarTimes(latitude, longitude, nowMillis, timeZone)` -> `SolarTimes` with `isDaylightAt(hour24, minute)`, `isPolarDay`, `isPolarNight`).
- `RegionCatalog.kt` — Holds `curatedRegions` (69 major cities with coordinates), dynamically appends all remaining `TimeZone.getAvailableIDs()` system zones for search, and provides `computeClockSnapshot(...)`.
- `ClockPreferencesRepository.kt` — Jetpack DataStore Preferences persistence (`meridian_clock_prefs`) for zone order, custom names (JSON-encoded), grid density, seconds hand, digital readout, 24h toggle, keep-screen-on, OLED desk mode, solar day/night toggle, and dial Day/Date/Month slot configuration.

#### ViewModel & Layout Math (`app/src/main/java/com/example/ui/`)
- `WorldClockViewModel.kt` — Combines `ClockPreferencesRepository.preferencesFlow`, a 1-second aligned ticker, and transient UI state (`searchQuery`, `selectedContinent`, `isFullScreen`, `isTimeScrubberVisible`, `previewOffsetMinutes`). Automatically triggers `WorldClockWidgetProvider.refreshAllWidgets()` when widget-relevant preferences change.
- `WorldClockScreen.kt` — Main screen, TopAppBar, settings overflow menu, `TimeScrubberBar`, `OledStatusPill`, adaptive `LazyVerticalGrid`, full-screen adaptive `Column`/`Row` grid (`calculateParallelClockColumns` & `calculateOptimalFullScreenGrid`), and OLED 45-second pixel-shift animation.

#### UI Components & Dial Renderer (`app/src/main/java/com/example/ui/components/`)
- `DialCanvasRenderer.kt` — Shared `android.graphics.Canvas` renderer (`drawDial(...)`) used by both Jetpack Compose UI and the home-screen widget Bitmap generator.
- `AnalogClockFace.kt` — Compose wrapper around `DialCanvasRenderer.drawDial(...)`.
- `ClockRegionCard.kt` — Individual clock card with adaptive dial sizing, Day/Night pill badge, custom title, digital time, and offset/day-relation metadata.
- `ClockDetailDialog.kt` — Large inspected dial modal showing sunrise/sunset times, custom clock renaming, left/right reordering, and remove action.
- `DialCustomizeDialog.kt` — Modal with live interactive watch preview, quick presets, switches, and `12 / 3 / 6 / 9` slot selectors for Day, Date, and Month.
- `RegionPickerSheet.kt` — Searchable bottom sheet with continent chips and live day/night previews across all global time zones.

#### Theme & Typography (`app/src/main/java/com/example/ui/theme/`)
- `Color.kt` — Material 3 surface/brand colors plus `DayClockPalette` and `NightClockPalette` dial tokens.
- `Type.kt` — Font families (`PlusJakartaSansFamily`, `InterFamily`, `JetBrainsMonoFamily`) and M3 Typography scale.
- `Theme.kt` — `MeridianTheme` wrapping Material 3 `ColorScheme` and typography.

#### Home-Screen Widget (`app/src/main/java/com/example/widget/`)
- `WorldClockWidgetProvider.kt` — Renders each widget instance into a density-scaled ARGB_8888 Bitmap using `DialCanvasRenderer`, applies Day/Night card background (`widget_bg_day.xml` / `widget_bg_night.xml`), binds `TextClock` with the widget's zone ID, and schedules non-exact minute ticks via `AlarmManager.set()`.
- `WorldClockWidgetConfigActivity.kt` — Compose activity launched when adding a widget to select which city/time zone that widget displays.

#### Resources (`app/src/main/res/`)
- `values/strings.xml` — All user-facing strings (currently `app_name` = `"Farhan's lab project"`).
- `xml/world_clock_widget_info.xml` — Resizable widget metadata (`minWidth=140dp`, `minHeight=140dp`, `resizeMode="horizontal|vertical"`).
- `layout/widget_analog_clock.xml` — `RemoteViews` layout using `ImageView` + `TextView` + `TextClock`.
- `drawable/meridian_clock_icon_1797234902122.jpg` & `mipmap-*` — Custom adaptive launcher icon assets (`432×432`).

#### Unit Tests (`app/src/test/java/com/example/`)
- `ExampleUnitTest.kt` — Fast JVM tests covering:
  - Day/Night detection across opposite time zones
  - `SolarCalculator` seasonal daylight shifts (summer vs. winter)
  - `ClockSnapshot` Day/Date/Month & sunrise/sunset fields and `DialCalendarConfig` defaults
  - `calculateParallelClockColumns` responsive breakpoints
  - `calculateOptimalFullScreenGrid` 1/3/4-clock portrait & landscape maximization
  - Custom clock name override and blank fallback

---

## 4. Critical Engineering Constraints (Read Before Editing!)

1. **Do NOT use `java.time.*` (`LocalDateTime`, `ZoneId`, `ZonedDateTime`)**  
   `minSdk` is `24`, and `coreLibraryDesugaring` is intentionally not enabled. Keep all date/time math on `java.util.Calendar`, `java.util.TimeZone`, and `java.text.SimpleDateFormat`.
2. **Keep `namespace` as `com.example`**  
   You can change `applicationId` (before initial Play Store release only!), `app_name` in `strings.xml`, and `metadata.json`, but changing `namespace = "com.example"` would require refactoring every package and `R` import.
3. **Keep `rootProject.name` alphanumeric in `settings.gradle.kts`**  
   Never put apostrophes or spaces in `rootProject.name` (e.g., keep `"FarhansLabProject"` or `"ChronoWall"`), while putting the human-readable brand name in `app/src/main/res/values/strings.xml` (`app_name`).
4. **Preserve Zero Restricted Permissions**  
   Avoid switching widget ticks to `AlarmManager.setExact()` (`SCHEDULE_EXACT_ALARM`) or adding `WAKE_LOCK`, as Google Play restricts those without justification.
5. **Signing Keys**  
   Never commit `.jks` / `.keystore` release keys or passwords into Git. `app/build.gradle.kts` reads release signing details from environment variables:
   - `KEYSTORE_PATH` (defaults to `${rootDir}/my-upload-key.jks`)
   - `STORE_PASSWORD`
   - `KEY_PASSWORD`
   - Key alias: `upload`

---

## 5. How to Build, Test & Package Manually

### Prerequisites
- **Android Studio** (Meerkat / Narwhal or newer) or CLI with **JDK 17+** (Gradle toolchain compiles Java 11 bytecode; JDK 17 or 21 is recommended to run AGP 9.x) and **Android SDK Platform 36**.

### Useful Commands (Run from project root)

1. **Run Fast JVM Unit Tests:**
   ```bash
   ./gradlew :app:testDebugUnitTest --tests com.example.ExampleUnitTest
   ```
   *(Note: `ExampleRobolectricTest.kt` targets SDK 36 and requires network access to download Robolectric's Android 36 platform jar on first run in a fresh environment.)*

2. **Build Debug APK (for sideloading onto your phone):**
   ```bash
   ./gradlew :app:assembleDebug
   ```
   Output APK: `app/build/outputs/apk/debug/app-debug.apk`

3. **Build Signed Release App Bundle (`.aab` for Google Play):**
   Generate an upload keystore once (store it safely **outside** the Git repository):
   ```bash
   keytool -genkey -v -keystore ~/keys/my-upload-key.jks -keyalg RSA -keysize 2048 -validity 10000 -alias upload
   ```
   Export credentials and build the `.aab`:
   ```bash
   export KEYSTORE_PATH="$HOME/keys/my-upload-key.jks"
   export STORE_PASSWORD="your-store-password"
   export KEY_PASSWORD="your-key-password"
   ./gradlew :app:bundleRelease
   ```
   Output AAB: `app/build/outputs/bundle/release/app-release.aab`

---

## 6. Planned Roadmap (Next Phases)

### Phase 1 — Final Branding & Production Release Prep
- [ ] Replace `"Farhan's lab project"` in `app/src/main/res/values/strings.xml` (`app_name`, `world_clocks_title`) and `metadata.json` (`name`) with final commercial brand (recommended options under Play Store's 30-char rule: **`ChronoWall` / `ChronoWall: World Clock`**, **`DialWall`**, or **`Caliber`**).
- [ ] Decide final `applicationId` before the very first Play Store upload (cannot be changed after publishing).
- [ ] Enable R8 minification & resource shrinking in `app/build.gradle.kts` (`isMinifyEnabled = true`, `isShrinkResources = true`) and test thoroughly on physical devices.
- [ ] Remove unused commented template plugins (`google-services` / `secrets`) if remaining 100% offline, or keep `.env.example` clean.
- [ ] Prepare store listing graphics: Feature Graphic (`1024×500`), Phone/Tablet/TV screenshots, and a hosted Privacy Policy URL stating zero data collection.

### Phase 2 — Android TV, Google TV & Amazon Fire TV Support
- [ ] Add `LEANBACK_LAUNCHER` intent-filter to `AndroidManifest.xml` + `<uses-feature android:name="android.software.leanback" android:required="false" />` + `<uses-feature android:name="android.hardware.touchscreen" android:required="false" />`.
- [ ] Add a `320×180dp` landscape TV banner drawable and `android:banner` attribute on `<application>`.
- [ ] Add D-pad focusability, visible focus rings, and remote-friendly directional controls for clock cards, settings menu, `DialCustomizeDialog`, and `TimeScrubberBar` (Left/Right step support on remote).
- [ ] Add TV overscan safe margins (~5% padding) and hide mobile-only home-screen widget prompts when running on Leanback/TV devices.

### Phase 3 — Store & Company Publishing Setup
- [ ] **Company Setup (for Organization Account):** Register SMC-Pvt Ltd or Pvt Ltd with **SECP** → obtain free **D-U-N-S number** matching exact SECP name/address → set up domain & support email → register **Google Play Organization Account** ($25) to display company name instead of personal name/address and skip the 12-tester/14-day rule. *(Or launch free on Personal first and convert/transfer later.)*
- [ ] **Cross-Store Distribution:**
  - **Google Play Store** (Phones, Tablets, Foldables, Android TV / Google TV)
  - **Samsung Galaxy Store** (Android phones, tablets, foldables — *note: Samsung Smart TVs run Tizen OS, not Android*)
  - **Amazon Appstore** (Fire Tablets & Fire TV)
- [ ] **Monetization & Tier Architecture (`BillingManager` abstraction for Google Play / Samsung IAP / Amazon IAP):**
  - **Free Core Tier (Zero Permissions, Offline):** Multi-region analog clocks, Sunrise/Sunset Day & Night dials, custom clock names, configurable Day/Date/Month dial windows, Keep Screen On, OLED Desk Mode, basic Time-Scrubber, and 1 home-screen widget.
  - **Pro / Executive Tier (Paid Per Store Account — One-Time Unlock `$4.99–$9.99` or Annual Pass):** Outer-Bezel Calendar Rim Marks (with Sun/Moon badges), Team Working Hours & Workweek Status, Golden Overlap + One-Tap Copy Summary, Public Holiday Awareness, Saved Workspaces, Multiple Widgets, and Executive Full-Screen TV Wall Mode.
  - **Office / Enterprise Tier (Future B2B Expansion):** Commercial Office/Lobby TV Display License (`$19.99–$49.99`) and/or Cloud-Synced Shared Team Workspaces (`$2–$4/seat/mo` via Firebase/Firestore where admins push team clocks, office hours, and holidays across an entire company + Managed Google Play distribution).

### Phase 4 — Pro / Executive Features (Paid Tier)
- [ ] **Outer-Bezel Calendar Rim Marks (Design #1 — Approved Visual Direction):**
  - Render rounded colored event arcs **strictly outside** the watch dial border (all 60 minute tick marks remain 100% unobstructed).
  - Add tiny circular **Sun** (daytime/AM) and **Moon** (evening/night) badges on arcs so 12-hour dials show morning vs. evening events clearly with zero text clutter.
  - Add concentric inner/outer tracks for overlapping or multiple calendars, with `2°` micro-gaps between back-to-back 15m/30m meetings and minimum visible pill size for 15m slots.
  - **Phase 4A (Phones & Tablets):** Integrate Android's `CalendarContract` (`READ_CALENDAR` optional runtime toggle) to read synced **Google, Samsung, Outlook/Exchange, and DAVx⁵/CalDAV** calendars offline with per-calendar toggles and colors.
  - **Phase 4B (TVs, Apple iCloud & Locked Work Outlook):** Add read-only `.ics` feed URL import.
- [ ] **Team Overlap & Availability Window ("Who Can I Call Right Now?"):**
  - Let users set working hours per custom-named clock/office (e.g., `"9 AM – 6 PM"`, or custom workdays like Mon–Fri vs. Sun–Thu in Middle East offices).
  - Show a subtle status pill/arc (`In Office`, `Starting Soon`, `After Hours`, `Weekend / Holiday`) and highlight the **Golden Overlap Window** across all active clocks while dragging the **Meeting Time-Scrubber**.
- [ ] **One-Tap Meeting Invite Summary:**
  - Copy/share exact converted times from the Time-Scrubber (e.g., `"Sync Proposal: New York 9:00 AM · London 2:00 PM · Karachi 7:00 PM"`).
- [ ] **Local Public Holidays & Weekend Awareness:**
  - Offline holiday/weekend flag per region so managers don't accidentally book meetings on another country's weekend or national holiday.
- [ ] **Custom Team Profiles / "Workspaces":**
  - Switchable saved clock sets (e.g., `"Executive Board"`, `"Engineering Teams"`, `"Market Hours"`, `"Travel Mode"`).

### Phase 5 — Enterprise Sync, Visual Polish & Backlog
- [ ] **Personal Cross-Device Sync (Included in Pro / Account-Linked):** Optional Google Sign-In + Firestore sync (with in-app account deletion), or zero-login Export/Import config code.
- [ ] **Enterprise Shared Team Workspaces (B2B Per-Seat Tier):** Admin-managed workspace templates pushed across team members' phones, tablets, and office wall TVs.
- [ ] Optional **24-Hour Solar Horizon Dial** mode in Dial Settings (widening/shrinking daylight hemisphere driven by `SolarCalculator`).
- [ ] Optional curated dial aesthetics (e.g., Bauhaus, Railway/Swiss, Dark Brass, Minimalist).
- [ ] Optional Pomodoro / Focus countdown ring around the selected full-screen clock.
- [ ] Tablet / Desktop multi-pane layout polish for large external monitors.
