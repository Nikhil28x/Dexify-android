# Dexify — Android

A comprehensive personal wellness and productivity tracker for **Android**, built with Jetpack Compose. Dexify combines task management, fitness tracking, nutrition logging, and habit consistency tracking — all wrapped in a sleek dark-themed interface designed to help you build streaks and achieve your goals.

Meet **Dex**, your animated dinosaur companion who lives inside the app and cheers you on. Dex reacts to your progress, celebrates streaks, and nudges you to keep going when motivation runs low — because everyone needs a tiny T-Rex in their corner.

## Features

### Dinosaur Mascot — Dex
- An animated dinosaur that lives on your home screen and reacts to your activity
- Celebrates when you complete tasks, hit nutrition goals, or maintain a streak
- Sends motivational nudges when you haven't checked in for a while
- Evolves and grows as you stay consistent — keep your streak alive to keep Dex happy

### To-Do List
- Create and manage tasks across categories (Daily, Work, Personal)
- Track status as Completed, Ongoing, or Not Today
- Daily auto-reset for recurring tasks
- Circular progress ring showing completion percentage
- Weekly streak tracking

### Nutrition Tracker
- Set daily macro targets (carbs, protein, fat) and hydration goals
- Log intake with real-time progress bars and automatic calorie calculation
- Free-form meal notes
- Goal completion notifications when all daily targets are met

### Progress Log
- Historical view of all completed nutrition entries
- Expandable day entries showing macro breakdowns and meal notes
- Summary stats: total days logged, best streak, and weekly count

### Goals & Notifications
- Create custom goals with target day counts and daily reminders
- Track current and longest streaks with a 30-day consistency heatmap
- Daily check-in system with completion rate tracking
- Configurable reminders for tasks, water intake, nutrition logging, and consistency

#### Creating a Custom Notification / Goal

1. Navigate to **Goals & Notifications** from the home screen.
2. Tap the **+** button in the top-right corner to open the *New Goal* sheet.
3. Fill in the **Goal Details**:
   - **Goal title** — a short name (e.g. *Meditate daily*).
   - **Description** *(optional)* — extra context for the goal.
4. Select a **Category**: Health, Fitness, Nutrition, Mindfulness, Productivity, or Custom.
5. Set the **Target** — use the **−** / **+** stepper to choose how many days you want to maintain the goal (default: 30).
6. Toggle **Daily reminder** on if you want a push notification each day to keep you on track.
7. Tap **Add** to save the goal.

#### Built-in System Reminders

Switch to the **Notifications** tab inside Goals & Notifications to toggle any of the four system-level reminders:

| Reminder | Schedule | Purpose |
|----------|----------|---------|
| **Task Reminder** | Daily | Nudge to complete your to-do tasks |
| **Water Reminders** | Every 3 hrs from 9 am | Stay hydrated throughout the day |
| **Nutrition Log Reminder** | 1 pm daily | Log your meals before the day slips by |
| **Consistency Reminder** | Evening | Evening nudge to protect your streak |

Notification permissions are requested on first launch via `NotificationManager`. All reminders use `AlarmManager` and `NotificationCompat` with calendar-based triggers and can be toggled at any time without leaving the app.

## Requirements

- Android 8.0 (API 26)+
- Android Studio Hedgehog (2023.1.1) or newer
- Kotlin 1.9+
- Gradle 8.0+

## Getting Started

1. Clone the repository
   ```bash
   git clone https://github.com/your-username/Dexify_Android.git
   ```
2. Open the project in **Android Studio**
3. Let Gradle sync and resolve dependencies
4. Build and run on an emulator or physical Android device

## Architecture

- **UI Framework:** Jetpack Compose
- **State Management:** `ViewModel`, `StateFlow`, `remember`, `mutableStateOf`
- **Persistence:** `SharedPreferences` / `DataStore` with JSON serialization
- **Notifications:** `NotificationCompat` + `AlarmManager` with calendar-based triggers
- **Design System:** Custom token-based system with a dark color palette, spacing scale, radius scale, and reusable composables (`DexCard`, `DexPrimaryButton`, `DexTextField`, `DexNavBar`, etc.)

## Project Structure

```
app/src/main/java/com/dexify/
├── MainActivity.kt                  # App entry point
├── ui/
│   ├── AppEntryScreen.kt            # Root navigation & state management
│   ├── LaunchScreen.kt              # First-launch onboarding
│   ├── ModuleSelectionScreen.kt     # Main hub / module picker
│   ├── ChecklistScreen.kt           # To-Do list module
│   ├── GymTrackerScreen.kt          # Gym tracker entry
│   ├── GoalInputScreen.kt           # Set daily macro & hydration targets
│   ├── NutritionTrackerScreen.kt    # Log daily nutrition intake
│   ├── ProgressLogScreen.kt         # Historical nutrition log
│   ├── NotificationsScreen.kt       # Goals & notification settings
│   ├── DinosaurScreen.kt            # Dex — animated mascot & motivator
│   └── theme/
│       └── DesignSystem.kt          # Colors, spacing, radii, gradients & components
├── viewmodel/
│   └── DexifyViewModel.kt           # Shared app state
├── data/
│   └── PreferencesRepository.kt     # DataStore persistence layer
└── notifications/
    └── NotificationManager.kt       # Local notification scheduling
```

## License

This project is for personal use.
