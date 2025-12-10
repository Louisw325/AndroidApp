# Expense Tracker App

# Expense Tracker - Android App

A native Android application for tracking expenses through receipt photos with timestamps and running totals.

## Marking Criteria Checklist

| Criteria | Status | Implementation |
|----------|--------|----------------|
| App is unclassified | Complete | Open source, no classification |
| App is responsive | Complete | Adaptive Android layouts for all screen sizes |
| App can take photos, timestamped and saved | Complete | Camera integration with automatic timestamps |
| User can input claim amount and attach to photo | Complete | Manual entry form for each receipt |
| User can see running total of claims | Complete | Real-time total display at top of screen |
| UX – reasonably easy to use | Complete | Clean UI with Nord Dark theme, intuitive flow |
| Code hosted on version control | Complete | Git repository initialized |

## Features

- **Native Android App** (Kotlin)
- **Camera Integration** - Take photos of receipts directly with device camera
- **Automatic Timestamps** - Each receipt is timestamped when captured
- **Manual Amount Entry** - Input claim amounts in British Pounds (£)
- **Running Total** - Real-time display of total claims
- **Local Storage** - Data persists using SharedPreferences
- **Nord Dark Theme** - Professional dark theme using Nord color palette
- **Responsive UI** - Material Design 3 components
## Requirements

- Android Studio Hedgehog (2023.1.1) or newer
- Android SDK 24+ (Android 7.0 Nougat or higher)
- Kotlin 1.9.20+
- Gradle 8.2+

## Building the App

### Method 1: Using Android Studio (Recommended)

1. **Open Android Studio**
2. **Open Project**: Navigate to the `android/` directory
3. **Sync Gradle**: Wait for Gradle sync to complete
4. **Create AVD**: Device Manager → Create Device → Select Pixel 6 → API 33/34
5. **Run**: Click the green Run button

### Method 2: Command Line

```bash
cd android

# Build debug APK
./gradlew assembleDebug

# APK location
app/build/outputs/apk/debug/app-debug.apk

# Install on connected device/emulator
./gradlew installDebug
```

## Project Structure

```
expenseApp/
├── README.md
├── .gitignore
└── android/                # Android app
    ├── app/src/main/
    │   ├── java/com/expensetracker/app/
    │   │   ├── MainActivity.kt
    │   │   ├── AddExpenseActivity.kt
    │   │   ├── Expense.kt
    │   │   ├── ExpenseManager.kt
    │   │   └── ExpenseAdapter.kt
    │   ├── res/
    │   │   ├── layout/
    │   │   ├── values/
    │   │   └── xml/
    │   └── AndroidManifest.xml
    ├── build.gradle.kts
    └── README.md
```

## App Permissions

- **Camera** - Required to take photos of receipts (requested at runtime)
- **Storage** - To save receipt images (Android 9 and below)

## Compatibility

- **Minimum SDK**: 24 (Android 7.0 Nougat)
- **Target SDK**: 34 (Android 14)
- **Recommended**: Android 8.0+

## Technology Stack

- **Language**: Kotlin
- **UI Framework**: Material Design 3
- **Camera**: CameraX API
- **Storage**: SharedPreferences + Internal Storage
- **Image Loading**: Coil
- **Build Tool**: Gradle 8.2
- **Min SDK**: 24 (Android 7.0)
- **Target SDK**: 34 (Android 14)

## Git Setup

```bash
# Repository already initialized! Add your remote:
git remote add origin <your-github-repo-url>
git branch -M main
git add .
git commit -m "Android expense tracker with camera and timestamps"
git push -u origin main
```

## License

This project is unclassified and free to use for educational purposes.

This project is unclassified and free to use.
