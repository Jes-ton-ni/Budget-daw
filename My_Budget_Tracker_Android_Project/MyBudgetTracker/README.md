# My Budget Tracker — Android starter project

An offline-first personal budget tracker built with Kotlin, Jetpack Compose, Room (SQLite), and AndroidX BiometricPrompt.

## Included in this starter

- Local-only transaction and budget storage (no account, server, or internet permission)
- Biometric authentication, with Android device PIN/pattern/password as a fallback when configured
- Philippine Peso formatting
- Record income and expenses with description, amount, category, payment method, and notes
- Monthly spending limit and remaining-budget indicator
- Daily spending total
- Monthly income, expenses, net savings, category breakdown, and daily expense bars
- Delete transactions

## Requirements

- Android Studio (recent stable version)
- JDK 17
- Android SDK Platform 35
- Gradle 8.9 (for Android Gradle Plugin 8.7.3)

## Open and build

1. Extract the ZIP.
2. Open the `MyBudgetTracker` folder in Android Studio.
3. If Android Studio asks for a Gradle JDK, select JDK 17.
4. If this project does not contain a Gradle wrapper, install Gradle 8.9 and run `gradle wrapper --gradle-version 8.9` from the project root, or use Android Studio's Gradle wrapper generation.
5. Click **Sync Project with Gradle Files** and allow Android Studio to download dependencies.
6. Connect an Android phone with USB debugging enabled, or create an emulator.
7. Choose **Build > Build Bundle(s) / APK(s) > Build APK(s)**.
8. The debug APK will be at:
   `app/build/outputs/apk/debug/app-debug.apk`
9. Copy that APK to your Android phone and install it. If Android asks, allow installation from that file manager/source.

Command-line build after the Gradle wrapper has been generated:

```bash
./gradlew assembleDebug
```

On Windows:

```bat
gradlew.bat assembleDebug
```

## First launch and biometric setup

Enroll a fingerprint or face unlock in Android Settings and ensure a secure screen lock (PIN, pattern, or password) is configured. The app requests strong biometrics and allows Android device credential as a fallback. If no supported authenticator is enrolled, the app explains what to configure.

## Data and privacy

- Data is stored in the app's private Room/SQLite database on the phone.
- The manifest does not request internet access.
- Android backup is disabled in the manifest. Uninstalling the app or clearing its storage deletes the locally stored records.
- This starter does not yet include CSV export/import, scheduled recurring transactions, custom transaction dates, category budgets, or a savings-goal planner. Add these before relying on it as the only copy of important financial records.

## Important implementation notes

- Amounts are stored as integer centavos to avoid floating-point storage errors.
- Monthly budgets are keyed by `yyyy-MM`.
- Current version records each new transaction using the device's current date and time.
- This is a starter project, not a Play Store release. Before publishing, test on the target Android versions/devices, add automated tests, review accessibility, and create a signed release build.
