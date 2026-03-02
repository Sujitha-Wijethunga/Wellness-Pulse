# WellnessPulse 🌿

A personal wellness tracking Android app built with Kotlin that helps users monitor their daily habits, hydration intake, and mood — all in one place.

## Features

- **Dashboard** — At-a-glance overview of daily habit completion, hydration progress, and mood trends via an interactive chart.
- **Habit Tracker** — Create, manage, and mark daily habits as complete. Track your streak and stay consistent.
- **Hydration Tracker** — Log water intake throughout the day and set a personal daily hydration goal. Receive scheduled reminders to stay hydrated.
- **Mood Journal** — Log your mood with emoji-based entries and visualize trends over time using MPAndroidChart.
- **Settings** — Manage user preferences, hydration goals, and notification settings.
- **Onboarding Flow** — Guided onboarding experience for first-time users using ViewPager2.
- **Authentication** — Simple local auth with user profile stored via SharedPreferences.
- **Hydration Reminders** — Background service with scheduled exact alarms and notifications to remind users to drink water.

## Tech Stack

| Layer | Technology |
|---|---|
| Language | Kotlin |
| Min SDK | 24 (Android 7.0) |
| Target SDK | 34 (Android 14) |
| UI | XML Layouts, View Binding, Material Design 3 |
| Navigation | Fragment transactions with back stack |
| Charts | [MPAndroidChart v3.1.0](https://github.com/PhilJay/MPAndroidChart) |
| Data Storage | SharedPreferences + Gson serialization |
| Background Work | Android `Service` + `AlarmManager` (exact alarms) |
| Notifications | NotificationCompat, custom `NotificationHelper` |
| Build System | Gradle (Kotlin DSL) |

## Project Structure

```
app/src/main/java/com/example/wellnesspulse/
├── activities/
│   ├── SplashActivity.kt          # Entry point / launch screen
│   ├── AuthActivity.kt            # Login & registration
│   ├── OnboardingActivity.kt      # First-time user onboarding
│   └── MainActivity.kt            # Host activity with bottom nav
├── fragments/
│   ├── DashboardFragment.kt       # Overview & quick actions
│   ├── HabitsFragment.kt          # Habit management
│   ├── HydrationFragment.kt       # Water intake tracking
│   ├── MoodJournalFragment.kt     # Mood logging & history
│   └── SettingsFragment.kt        # User preferences
├── adapters/
│   ├── HabitsAdapter.kt
│   ├── HydrationAdapter.kt
│   ├── MoodAdapter.kt
│   └── OnboardingAdapter.kt
├── models/
│   ├── Habit.kt
│   ├── HydrationEntry.kt
│   ├── MoodEntry.kt
│   └── OnboardingItem.kt
├── chart/
│   └── MoodChartHelper.kt         # MPAndroidChart setup
├── services/
│   ├── HydrationReminderService.kt
│   └── NotificationHelper.kt
└── utils/
    ├── SharedPreferencesHelper.kt  # Centralized data access
    ├── HydrationReminderScheduler.kt
    └── DateUtils.kt
```

## Getting Started

### Prerequisites

- Android Studio Hedgehog (2023.1.1) or later
- JDK 8+
- Android device or emulator running API 24+

### Installation

1. Clone the repository:
   ```bash
   git clone https://github.com/your-username/WellnessPulse.git
   ```

2. Open the project in Android Studio.

3. Let Gradle sync and download dependencies.

4. Run the app on a device or emulator (API 24+).

### Permissions

The app requests the following permissions at runtime where required:

| Permission | Purpose |
|---|---|
| `POST_NOTIFICATIONS` | Hydration reminder notifications (Android 13+) |
| `SCHEDULE_EXACT_ALARM` | Precise hydration reminder scheduling |
| `VIBRATE` | Notification vibration |
| `WAKE_LOCK` | Ensure reminders fire when device is asleep |

## Dependencies

```kotlin
implementation("androidx.core:core-ktx:1.12.0")
implementation("androidx.appcompat:appcompat:1.6.1")
implementation("com.google.android.material:material:1.10.0")
implementation("androidx.constraintlayout:constraintlayout:2.1.4")
implementation("androidx.fragment:fragment-ktx:1.6.1")
implementation("androidx.lifecycle:lifecycle-viewmodel-ktx:2.6.2")
implementation("com.github.PhilJay:MPAndroidChart:v3.1.0")
implementation("com.google.code.gson:gson:2.10.1")
implementation("androidx.viewpager2:viewpager2:1.0.0")
```

## Data Storage

All user data is stored locally on-device using **SharedPreferences** with **Gson** for JSON serialization. No network requests or external databases are used. Data persists across sessions but is tied to the device.

## Contributing

Pull requests are welcome! For major changes, please open an issue first to discuss what you'd like to change.

## License

This project is open source and available under the [MIT License](LICENSE).
