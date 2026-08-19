# 📊 Project Report: Aura Native Android Habit Tracker

**Assignment**: Assignment 02 — Premium Native Android Habit Tracker  
**Application Name**: Aura Habits (`com.aura.habittracker`)  
**Technology Stack**: Kotlin 1.9.22, Jetpack Compose, Material 3, Clean Architecture, MVVM, Room Database, Hilt, Coroutines & StateFlow  

---

## 1. Analysis Questions & Technical Answers

### Question 1: Why is Clean Architecture preferred?
**Answer**:  
Clean Architecture (originated by Robert C. Martin / Uncle Bob and adapted for Android by Google) enforces the **Dependency Inversion Principle** and strict separation of concerns across three distinct layers:
1. **Presentation Layer**: UI Composables, ViewModels, Theme, and UI state holders. It only knows about the Domain layer.
2. **Domain Layer**: The core of the application containing pure business logic (UseCases, Domain Models, Repository Interfaces). It is completely independent of Android framework dependencies, SQLite, or UI frameworks.
3. **Data Layer**: Concrete implementations of Repository interfaces, Room DAOs, Entities, Network APIs, and Local Storage.

**Key Benefits in Aura Habit Tracker**:
- **Testability**: Business rules (such as streak calculations, achievement unlocking conditions, and daily progress formulas) can be tested in pure JVM unit tests without mocking Android Context or SQLite instances.
- **Maintainability & Decoupling**: If the database changes from Room to SQLDelight or Firestore, or if the UI framework changes, the Domain layer remains 100% untouched.
- **Single Responsibility**: Each Use Case (e.g., `ToggleHabitCompletionUseCase`, `GetOverallStatsUseCase`) has one clear responsibility, making features easy to review, maintain, and extend.

---

### Question 2: What are the advantages of Jetpack Compose?
**Answer**:  
Jetpack Compose is Android's modern declarative UI toolkit that completely replaces the legacy imperative XML layout system with `View` and `ViewGroup`.

**Key Advantages Demonstrated in Aura**:
- **Declarative Paradigm**: UI state is modeled as immutable data classes (`DashboardUiState`, `StatsUiState`). When state changes via `StateFlow`, Compose automatically recomputes (recomposes) only the necessary UI nodes.
- **Less Boilerplate**: Eliminates XML layout files, `findViewById`, ViewBinding, `RecyclerView.Adapter`, `ViewHolder` classes, and custom layout inflaters.
- **Dynamic Theming & Animations**: Built-in support for Material 3 design tokens, dynamic color schemes (Monet engine on Android 12+), and fluid animations (`animateFloatAsState`, `AnimatedVisibility`, spring physics).
- **Custom Graphics & Canvas**: Advanced custom widgets like the gradient `ProgressRing` and `CalendarHeatmap` matrix are written in concise, readable Kotlin Canvas code without complex XML drawables.

---

### Question 3: Why use Room instead of raw SQLite?
**Answer**:  
While SQLite is the underlying relational engine on Android, using the raw `SQLiteOpenHelper` and raw SQL strings introduces severe drawbacks. Room acts as an abstraction layer over SQLite with substantial benefits:

1. **Compile-Time SQL Verification**: Room validates `@Query` statements at compile-time. If a table name or column is mistyped, the build fails immediately rather than crashing at runtime in production.
2. **Reactive Flow Integration**: Room natively supports Kotlin Coroutines and `Flow<List<T>>`. When data in the `completions` table changes, Room automatically emits the updated data to the repository and ViewModel without manual polling.
3. **Elimination of Cursor Boilerplate**: Automatically maps SQL result sets to Kotlin data classes, eliminating error-prone manual `Cursor` iteration and column index extraction.
4. **TypeConverters**: Seamlessly converts complex Kotlin objects (lists, enums, dates) into database-friendly formats (JSON/Strings/Integers) using `@TypeConverters`.
5. **Relational Integrity**: Direct annotations for Foreign Keys, Cascading Deletes, and Indices (`@ForeignKey`, `@Index`).

---

### Question 4: Explain the MVVM Architecture Pattern.
**Answer**:  
MVVM stands for **Model-View-ViewModel**, a structural pattern designed to separate the presentation logic from the user interface:

```mermaid
graph LR
    View[View: Composables] -- "User Actions (Clicks, Inputs)" --> ViewModel[ViewModel: StateFlow]
    ViewModel -- "Calls Business Logic" --> UseCase[Domain UseCases]
    UseCase -- "Queries Data" --> Repository[Data Repository]
    Repository -- "Emits Updates" --> ViewModel
    ViewModel -- "Emits UiState" --> View
```

1. **Model (Domain & Data)**: Represents the application data and business rules (`Habit`, `HabitCompletion`, `JournalEntry`, `UserSettings`).
2. **View (Composables)**: Displays data on screen and forwards user interactions to the ViewModel. It observes the ViewModel’s UI state using `collectAsState()`.
3. **ViewModel (`@HiltViewModel`)**: Acts as the intermediary. It survives configuration changes (such as screen rotations and foldable unfolds), manages application UI state in `StateFlow`, launches coroutines in `viewModelScope`, and triggers Domain UseCases.

---

### Question 5: Which feature was most challenging to implement?
**Answer**:  
The most technically challenging feature was the **Real-Time Streak & Consistency Matrix Engine** combined with **Reliable Background Alarm Scheduling across Android 8 to 14**:

1. **Streak & Matrix Computation**: Computing accurate current streaks, historical best streaks, and 30-day completion rates dynamically while handling missed days, frequency types (daily vs specific days), and retroactive completions required robust algorithmic logic in `GetHabitsForDateUseCase` and `GetOverallStatsUseCase`.
2. **Exact Alarm & Doze Mode Management**: Android 12 (API 31) and Android 13+ (API 33) introduced strict restrictions on exact alarms (`SCHEDULE_EXACT_ALARM`, `USE_EXACT_ALARM`) and runtime notification permissions (`POST_NOTIFICATIONS`). Ensuring reminders fire reliably while respecting battery optimization (Doze mode) required combining `AlarmManager.setExactAndAllowWhileIdle`, a dedicated `BroadcastReceiver` with interactive notification action buttons ("Done ✔"), and a `BootReceiver` to reschedule all active alarms whenever the device reboots.

---

### Question 6: How can this app be extended in the future?
**Answer**:  
Aura's Clean Architecture foundation makes it primed for powerful future enhancements:
1. **Cloud Synchronization & Multi-Device Sync**: Implementing Firebase Cloud Firestore or Supabase repository implementations behind the existing `HabitRepository` interface to provide real-time cloud backup and synchronization across Android, Web, and Wear OS.
2. **Wear OS & Watch Tiles Integration**: Adding a Wear OS companion module allowing users to mark habits as completed directly from their smartwatch wrist tile.
3. **AI-Powered Mindful Insights**: Integrating Gemini on-device / Cloud API to analyze correlation between mood ratings from the Journal and habit consistency to provide personalized recommendations (e.g., "Your mood is 40% higher on days you meditate before 8 AM").
4. **Home Screen Widgets & Glance**: Building Jetpack Glance app widgets for 1-tap habit check-ins directly from the Android home screen and lock screen.
5. **Social Accountability & Circles**: Enabling shared habit challenges with friends, streak leaderboards, and celebratory reactions.

---

## 2. Database Schema (7 Room Entities)

| Entity Name | Primary Key | Key Columns | Indices & Constraints |
| :--- | :--- | :--- | :--- |
| **`HabitEntity`** | `id` (Auto Long) | `title`, `description`, `categoryId`, `frequencyType`, `targetDays`, `targetValue`, `reminderHour`, `colorHex` | Index on `categoryId`, `isArchived`. FK to `CategoryEntity` |
| **`CategoryEntity`** | `id` (Auto Long) | `name`, `colorHex`, `iconName`, `sortOrder` | Primary index on `id` |
| **`CompletionEntity`**| `id` (Auto Long) | `habitId`, `date`, `timestamp`, `value`, `notes` | Unique Index on `(habitId, date)`. Cascading FK to `HabitEntity` |
| **`JournalEntity`** | `id` (Auto Long) | `date`, `mood`, `energyLevel`, `reflectionText`, `gratitudeText` | Unique Index on `date` |
| **`UserSettingsEntity`**| `id` = 1 (Fixed) | `themeMode`, `dynamicColor`, `notificationsEnabled`, `hapticFeedbackEnabled` | Single-row singleton config |
| **`AchievementEntity`**| `id` (Auto Long) | `code`, `title`, `description`, `iconName`, `targetProgress`, `unlockedAt` | Unique Index on `code` |
| **`StatisticsCacheEntity`**| `habitId` (Long) | `currentStreak`, `bestStreak`, `totalCompletions`, `completionRate`, `lastCalculated` | Index on `habitId` |

---

## 3. Performance & Recomposition Optimization

- **State Hoisting**: All state is hoisted to ViewModels; Composable functions remain stateless and pure where possible.
- **Lazy Layouts**: `LazyColumn` and `LazyVerticalGrid` are used with unique keys (`key = { it.id }`) to prevent redundant recomposition of list items.
- **Flow Operators**: Utilized `stateIn` with `SharingStarted.WhileSubscribed(5000)` to prevent resource leaks when composables go off-screen.
- **Asynchronous Disk I/O**: All database transactions and JSON export/import tasks run strictly on `Dispatchers.IO` using Kotlin Coroutines to guarantee zero frame drops on the Main UI thread.

---

## 4. Deployment Readiness & Build Configuration Audit

✔ **Keystore Signing**: Dynamic Gradle signing configured to support CI/CD environment variables (`KEYSTORE_PATH`, `KEYSTORE_PASSWORD`, `KEY_ALIAS`, `KEY_PASSWORD`) as well as local `keystore.properties` / `.env`.  
✔ **Proguard / R8 Optimization**: Configured `minifyEnabled = true` and `shrinkResources = true` with custom preservation rules for Room, Hilt, and Serialization in `app/proguard-rules.pro`.  
✔ **Automated CI/CD**: Complete GitHub Actions workflow (`.github/workflows/android-build-release.yml`) testing and building signed APKs automatically.  
✔ **Zero Placeholders / TODOs**: Full production code implemented across all layers.
