# ZenState

A minimalist Android app designed to help you build healthy digital habits through scheduled focus sessions and streak tracking.

## Overview

ZenState helps you stay focused by creating "Zen Sessions" - scheduled periods where your phone automatically silences itself. The app tracks how long you stay away from your phone during these sessions and visualizes your progress through a calendar-based streak system.

## Features

- **Scheduled Zen Sessions** - Set specific days and times for distraction-free focus periods
- **Automatic Do Not Disturb** - Phone silences automatically when sessions start
- **Away Time Tracking** - Monitors how long you stay away from your phone during sessions
- **Streak Calendar** - Visual calendar showing your daily productivity streaks
- **Task Management** - Add and track tasks for specific dates
- **Cloud Sync** - Data syncs across devices via Firebase

## Screenshots

*Coming soon*

## Tech Stack

- **Language**: Java
- **Min SDK**: 26 (Android 8.0)
- **Target SDK**: 35
- **Backend**: Firebase Authentication & Cloud Firestore
- **UI**: Material Design 3, Lottie animations
- **Architecture**: Single Activity with Fragments

## Project Structure

```
app/src/main/java/com/example/zenstate/
├── activities/
│   ├── MainActivity.java        # Entry point, handles auth routing
│   ├── AppActivity.java         # Main container with bottom navigation
│   ├── LogInActivity.java       # User login
│   ├── SignupActivity.java      # User registration
│   └── OnboardingActivity.java  # First-time user tutorial
├── fragments/
│   ├── HomeFragment.java        # Dashboard with streaks and tasks
│   ├── AddTaskFragment.java     # Task creation interface
│   └── OptionsFragment.java     # Zen session configuration
├── models/
│   ├── User.java                # User profile and streak data
│   └── Streak.java              # Daily streak with tasks and metrics
├── services/
│   ├── ZenService.java          # Background service for scheduling
│   └── ZenBroadcastReceiver.java # Handles session start/end events
├── helpers/
│   ├── AuthHelper.java          # Firebase authentication
│   ├── DatabaseHelper.java      # Firestore operations
│   ├── NavigationHelper.java    # Fragment/activity navigation
│   └── ZenTimerManager.java     # Tracks away-from-phone time
└── utils/
    └── Utils.java               # Utility functions
```

## How It Works

1. **Setup** - User signs up and configures zen sessions by selecting days and times
2. **Scheduling** - `ZenService` sets up alarms via Android's AlarmManager
3. **Session Start** - `ZenBroadcastReceiver` silences the device and starts tracking
4. **Tracking** - `ZenTimerManager` monitors screen on/off events to calculate away time
5. **Session End** - Device returns to normal, streak data is saved to Firestore
6. **Visualization** - Home screen displays streak calendar and productivity metrics

## Permissions

| Permission | Purpose |
|------------|---------|
| `POST_NOTIFICATIONS` | Send session start/end notifications |
| `MODIFY_AUDIO_SETTINGS` | Change ringer mode during sessions |
| `SCHEDULE_EXACT_ALARM` | Set precise session alarms |
| `ACCESS_NOTIFICATION_POLICY` | Control Do Not Disturb settings |

## Setup

### Prerequisites

- Android Studio Hedgehog or later
- JDK 11+
- Firebase project with Authentication and Firestore enabled

### Installation

1. Clone the repository
   ```bash
   git clone https://github.com/yourusername/ZenState.git
   ```

2. Open the project in Android Studio

3. Create a Firebase project at [Firebase Console](https://console.firebase.google.com/)

4. Enable Email/Password authentication in Firebase Auth

5. Create a Firestore database

6. Download `google-services.json` and place it in the `app/` directory

7. Build and run the project

## Building

```bash
# Debug build
./gradlew assembleDebug

# Release build
./gradlew assembleRelease
```

## Contributing

Contributions are welcome! Please feel free to submit a Pull Request.

## License

This project is licensed under the MIT License - see the [LICENSE](LICENSE) file for details.
