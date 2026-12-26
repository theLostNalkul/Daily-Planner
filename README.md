# Momentum

**100% offline-first native Android daily planner** built with **Kotlin + Jetpack Compose**.

Momentum combines an editorial *Architectural Daybook* aesthetic with practical daily planning across tasks, academics, health & habits, calendar, and weekly analytics — with **zero accounts, zero cloud sync, and zero `INTERNET` permission**. All data lives privately on your device inside Room + DataStore.

---

## Features

- **Dashboard:** Time-aware greeting, Daily Productivity % breakdown, task completion ring, weekly momentum trend line, 2×2 summary metrics, today's schedule, and a 45-day unified deadline feed.
- **Tasks:** List, Kanban, and Schedule views with category/status filters, search, sorting, swipe-to-complete / swipe-to-reschedule, and **isolated recurring task occurrences** (completing one day never alters future instances).
- **Academics:** Adaptive master/detail workspace (split pane on tablets) tracking **Syllabus**, **Assessments**, and **Assignments** deliberately separately — never blended into one ambiguous average.
- **Health & Habits:** 2×2 daily habit cards (Wake-up, Exercise, Night Brushing, Water), exact hydration logger with 14-day trend chart, 35-day consistency heatmap, study & workout logger, independent streaks, and **Streak Freezes**:
  - Start with 2 freezes.
  - Earn **+1 freeze** automatically after every completed full ISO week (Mon–Sun) with **≥80% habit consistency** (capped at 5).
  - Confirmation pop-up before spending a freeze manually.
  - Optional automatic freeze application on missed check-in days.
- **Calendar:** Month, Week, and Day views with subtle date indicator ticks and a 6-tile Selected Day Summary.
- **Weekly Reports:** Live partial-period KPI deltas, interactive 8-week trend line, grouped category comparison bars, task counts, separate academic snapshot state, deterministic factual observations, and an expandable **Calculation formulas & denominators** accordion.
- **Settings & Customization:**
  - Wake-up target, Bedtime target, Water target (ml), and local reminders (`AlarmManager` + `WorkManager` with `BOOT_COMPLETED` rescheduling).
  - **Themes:** `System`, `Daybook Light`, `Graphite Dark`, and **`Dark Night`** (OLED black).
  - **Secondary Accent Color Picker:** Interactive HSV color wheel, brightness slider, preset swatches, and direct `#RRGGBB` hex input.
  - **Custom App Icon Validator:** Launcher requirements and live image dimension preview.
  - **Help & FAQ** accordion + replayable **UI Walkthrough**.
  - **Offline Data Portability:** Export all tasks as RFC-4180 CSV, plus full local JSON backup & restore via Android Storage Access Framework.

---

## Tech Stack

- **UI:** Jetpack Compose, Material 3 (fully custom `DaybookTheme`), bundled offline typography (`Newsreader`, `Schibsted Grotesk`, `IBM Plex Mono` with `tnum`), custom Compose `Canvas` charts
- **Architecture:** Multi-module MVVM + UDF, Type-Safe Navigation Compose, Hilt
- **Persistence:** Room + KSP (`momentum_local.db`), DataStore Preferences
- **Background & Reminders:** `AlarmManager` + `WorkManager` + `BroadcastReceiver`
- **Serialization:** `kotlinx.serialization`

---

## Project Structure

```
├── app/                     # App shell, navigation, top/bottom bars, search, walkthrough
├── core/
│   ├── model/               # Pure Kotlin domain models & enums
│   ├── domain/              # RecurrenceEngine, AnalyticsCalculator, CsvCodec, unit tests
│   ├── data/                # Room database, DAOs, DataStore preferences, repository
│   ├── designsystem/        # DaybookTheme, colors, typography, hairline components & charts
│   └── notifications/       # Notification channels, AlarmManager, HydrationReminderWorker
└── feature/
    ├── dashboard/
    ├── tasks/
    ├── academics/
    ├── health/
    ├── calendar/
    ├── reports/
    └── settings/            # Preferences, Appearance, Color Wheel, Help & FAQ, Backups
```

---

## Download

Grab the latest APK from the [GitHub Releases](https://github.com/theLostNalkul/Daily-Planner/releases/latest) page (Android 8.0 / API 26+). Enable *Install unknown apps* when prompted.

---

## Build from Source

**Requirements:** JDK 21, Gradle 8.13+ (or Android Studio), Android SDK (`D:\Android\SDK` or set `ANDROID_HOME`).

```bash
# Run domain unit tests
gradle :core:domain:test

# Assemble debug APK
gradle :app:assembleDebug
```

The built APK will be at `app/build/outputs/apk/debug/app-debug.apk`.
