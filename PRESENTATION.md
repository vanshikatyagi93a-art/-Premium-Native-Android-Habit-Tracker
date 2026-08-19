# 📽️ Aura Habit Tracker — Presentation Deck

## Slide 1: Title & Executive Summary
- **App Name**: Aura — Premium Native Android Habit Tracker
- **Tagline**: Mindful Habit Tracking, Growth & Reflection
- **Tech Stack**: Kotlin, Jetpack Compose, Material 3, Clean Architecture, MVVM, Room DB, Hilt, Coroutines, StateFlow
- **Developer**: Mobile Engineering

---

## Slide 2: Problem Statement & Motivation
- **The Problem**: Most habit tracking apps are cluttered, overwhelming, ad-ridden, or lack holistic reflection.
- **The Solution**: Aura offers a minimalist, calming, and high-performance experience inspired by Apple Health, Things 3, and Calm.
- **Core Pillars**: Intentionality, Clean Aesthetics, Local Data Privacy, Seamless Consistency Tracking.

---

## Slide 3: Architecture & Design Philosophy
- **Clean Architecture Principles**:
  - **Presentation Layer**: Declarative UI with Jetpack Compose & Material 3, ViewModel state holders.
  - **Domain Layer**: Independent business logic, UseCases, and Domain entities.
  - **Data Layer**: Room Database, DAOs, Entity mappers, and Backup engines.
- **Design Highlights**: Glassmorphic cards, fluid spring micro-animations, dynamic theme switching (Light/Dark/System + Material You dynamic color).

---

## Slide 4: Key Feature Highlights
1. **Interactive Today Dashboard**:
   - Circular animated progress ring with live completion percentages.
   - Dynamic streak flame badges and category filters.
   - Micro-animated check-in cards with sound/haptics.
2. **Habit Library & Builder**:
   - Customizable frequencies, target goals, reminder schedules, icons, and color palettes.
3. **Consistency Matrix & Heatmap**:
   - 30-day commit-style heatmap for habit consistency visualization.
4. **Mindful Journal & Mood Tracker**:
   - Daily reflections, radiant mood picker, energy level sliders, and gratitude logs.
5. **Analytics & Milestone Badges**:
   - KPI metrics, category performance bars, and achievement unlocks.
6. **Data Privacy & JSON Backup**:
   - Complete local database export/import with JSON serialization.

---

## Slide 5: Database Schema (7 Room Entities)
- `HabitEntity` (Habit configuration & scheduling)
- `CategoryEntity` (Taxonomy & color classification)
- `CompletionEntity` (Historical log with unique indexing)
- `JournalEntity` (Mood ratings & reflections)
- `UserSettingsEntity` (Theme, dynamic color, haptics)
- `AchievementEntity` (Milestones & badges)
- `StatisticsCacheEntity` (Streak computations cache)

---

## Slide 6: Deployment, Environment Variables & CI/CD
- **Environment Variables**: Full configuration via `KEYSTORE_PATH`, `KEYSTORE_PASSWORD`, `KEY_ALIAS`, `KEY_PASSWORD`, and `.env` / `keystore.properties`.
- **Release Signing**: Automated Gradle signing config for production release APKs with Proguard / R8 minification.
- **CI/CD Pipeline**: GitHub Actions workflow automatically testing, linting, and compiling signed APK artifacts.

---

## Slide 7: Challenges Overcome & Future Roadmap
- **Key Challenges**:
  - Real-time streak computation across varied frequencies and retroactive dates.
  - Exact background alarm scheduling respecting battery Doze modes on Android 12 to 14.
- **Future Roadmap**:
  - Wear OS wrist tile support.
  - AI-driven correlation between habit streaks and journal mood scores.
  - Interactive Home Screen Widgets using Jetpack Glance.

---

## Slide 8: Q&A & Demonstration
- Thank You!
- Questions & Feedback.
