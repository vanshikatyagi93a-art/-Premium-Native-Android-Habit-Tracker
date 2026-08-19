# ✨ Aura — Premium Native Android Habit Tracker

[![Android CI/CD Release](https://github.com/aura-habits/aura-android/actions/workflows/android-build-release.yml/badge.svg)](https://github.com/aura-habits/aura-android/actions/workflows/android-build-release.yml)
[![Kotlin](https://img.shields.io/badge/Kotlin-1.9.22-purple.svg)](https://kotlinlang.org)
[![Jetpack Compose](https://img.shields.io/badge/Jetpack%20Compose-Material%203-4285F4.svg)](https://developer.android.com/jetpack/compose)
[![Architecture](https://img.shields.io/badge/Architecture-Clean%20%2B%20MVVM-success.svg)](https://developer.android.com/topic/architecture)
[![Room Database](https://img.shields.io/badge/Room%20DB-2.6.1%20(7%20Entities)-orange.svg)](https://developer.android.com/training/data-storage/room)

**Aura** is a state-of-the-art, mindful native Android habit tracking application built with **Kotlin**, **Jetpack Compose**, **Material 3**, **Clean Architecture**, and **Room Database**.

Inspired by the design elegance of **Apple Health**, **Things 3**, **Linear**, **Notion Calendar**, and **Calm**, Aura prioritizes intentional interactions, whitespace, rich typography, micro-animations, and data privacy.

---

## 📱 Key Features

- **🌅 Today Dashboard**: Dynamic daily progress ring, current & best streak indicators, category filters, and quick check-in cards with bouncy micro-animations.
- **📚 Habit Library & Management**: Flexible frequency options (daily, weekly, specific days), custom target values, reminder times, category assignments, and color palettes.
- **🗓️ Calendar & Consistency Heatmap**: GitHub-style matrix heatmap visualizing habit consistency over 30 days, date selection, and historical check-in audit.
- **📊 Analytics & Insights**: KPI cards (Best Streak, Total Completions, Weekly Rate, Active Habits), category performance distribution bars, and milestone achievement badges.
- **📖 Mindful Reflection Journal**: Daily journaling with radiant mood picker (😄, 😊, 😐, 😔, 😫), energy level sliders, gratitude notes, and historical reflection timeline.
- **⚙️ Settings & Dynamic Theming**: Light, Dark, and System theme modes with Android 12+ wallpaper dynamic color extraction and haptic feedback toggles.
- **💾 JSON Backup & Restore**: One-click JSON data export to clipboard and instant restore/import with schema validation.
- **⏰ Precise Reminders**: Background alarms powered by `AlarmManager`, `NotificationManagerCompat`, and `BootReceiver` for notification actions ("Done ✔").

---

## 🏛️ Clean Architecture & MVVM Overview

```
app/src/main/java/com/aura/habittracker/
├── AuraApp.kt                      # Application class, Hilt & Notification channels
├── di/                             # Dagger Hilt dependency injection modules
│   ├── AppModule.kt                # UseCases and AlarmScheduler provider
│   ├── DatabaseModule.kt           # Room Database and DAO providers
│   └── RepositoryModule.kt         # Interface to implementation bindings
├── domain/                         # Domain Layer (Pure Business Logic)
│   ├── model/                      # Habit, Category, Completion, Journal, UserSettings, etc.
│   ├── repository/                 # Repository contracts / interfaces
│   └── usecase/                    # Single-responsibility UseCases (GetHabits, ToggleCompletion, etc.)
├── data/                           # Data Layer (Data Sources & Persistence)
│   ├── local/
│   │   ├── AuraDatabase.kt         # Room DB with 7 entities & pre-population
│   │   ├── dao/                    # HabitDao, CategoryDao, CompletionDao, JournalDao, etc.
│   │   ├── entity/                 # Room Database Entities
│   │   └── converter/              # Room TypeConverters (JSON, Enums, Lists)
│   ├── repository/                 # Repository implementations
│   └── mapper/                     # Domain <-> Entity transformation mappers
├── notification/                   # Android System Services
│   ├── AlarmScheduler.kt           # Exact alarm scheduling with AlarmManager
│   ├── HabitNotificationReceiver.kt# Broadcast receiver handling alerts & inline check-ins
│   └── BootReceiver.kt             # Reschedules alarms on device reboot
└── presentation/                   # Presentation Layer (UI & ViewModels)
    ├── theme/                      # Material 3 Color, Type, Shape, and Theme
    ├── navigation/                 # Navigation Compose graph & Bottom Navigation Bar
    ├── components/                 # Reusable Compose widgets (ProgressRing, HabitCard, Heatmap, etc.)
    └── screens/                    # ViewModels and Composable screens
        ├── dashboard/
        ├── habits/
        ├── calendar/
        ├── stats/
        ├── journal/
        └── settings/
```

---

## 🗄️ Room Database Entities (7 Entities)

1. **`HabitEntity`**: Stores core habit properties (id, title, description, categoryId, frequencyType, targetDays, targetValue, reminderHour, colorHex, etc.).
2. **`CategoryEntity`**: Classification taxonomy (Mindfulness, Fitness, Learning, Productivity, Nutrition, Sleep).
3. **`CompletionEntity`**: Historical check-in records indexed by `habitId` and `date` (YYYY-MM-DD).
4. **`JournalEntity`**: Daily reflection logs with mood rating, energy score, reflection text, and gratitude items.
5. **`UserSettingsEntity`**: User preferences including ThemeMode, Dynamic Color, sound, haptics, and notifications.
6. **`AchievementEntity`**: Milestone badges with target criteria (First Step, 3/7/30-day streaks, Habit Creator).
7. **`StatisticsCacheEntity`**: Cached analytics and streak computations for optimal performance.

---

## 🚀 Environment Variables & Deployment Configuration

The build configuration is fully automated and supports **environment variables**, **keystore property files**, and **GitHub Actions CI/CD**.

### 1. Environment Variables Setup

Copy `.env.example` to `.env` or set these in your deployment CI/CD environment:

| Variable Name | Description | Default Value |
| :--- | :--- | :--- |
| `KEYSTORE_PATH` | Relative path to the `.keystore` / `.jks` file | `release.keystore` |
| `KEYSTORE_PASSWORD` | Password for the release keystore | `AuraSecretKey2026!` |
| `KEY_ALIAS` | Alias name for the signing key | `aura_release_key` |
| `KEY_PASSWORD` | Password for the signing key | `AuraSecretKey2026!` |
| `APP_VERSION_NAME` | Human-readable version string | `1.0.0` |
| `APP_VERSION_CODE` | Numeric version code for app stores | `1` |

### 2. Generating Release Keystore

Run the automated generation script from the root directory:

**On Windows (PowerShell):**
```powershell
.\scripts\generate_keystore.ps1
```

**On Windows (Command Prompt):**
```cmd
scripts\generate_keystore.bat
```

This will create `release.keystore` and configure `keystore.properties` automatically.

### 3. Building Release Signed APK

Execute the build script:
```powershell
.\scripts\build_release.ps1 -BuildType release
```
Or run Gradle directly:
```bash
./gradlew assembleRelease
```
The output APK is generated at:
```
app/build/outputs/apk/release/app-release.apk
```

---

## 🤖 GitHub Actions CI/CD Pipeline

The repository contains a complete automated CI/CD pipeline in `.github/workflows/android-build-release.yml`:
1. Checks out code on Ubuntu runners.
2. Sets up JDK 17 with Gradle caching.
3. Automatically generates/decodes the release signing keystore.
4. Executes unit tests and lint checks.
5. Builds signed Release and Debug APKs.
6. Uploads artifacts for immediate download from the GitHub Actions dashboard.

---

## 🛠️ Testing & Verification

Run local unit tests:
```bash
./gradlew test
```
Or on Windows:
```cmd
gradlew.bat test
```
