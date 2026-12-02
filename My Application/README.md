# PesoWise

**Every Peso. Every Purpose.**

A complete, offline-first native Android application for personal finance and budget
management, built with Kotlin, Jetpack Compose, Room, Hilt, Coroutines/Flow and
Navigation Compose. Branded as PesoWise; the application package remains
`com.seatech.mybudgettracker` so existing installations keep their data.

## Highlights

- **Offline & private:** all records live in a local Room/SQLite database. No account,
  no network calls, no cloud dependency, and app data is excluded from automatic backups.
- **Integer centavos:** every monetary value is stored as a `Long` number of centavos,
  never as a floating point number.
- **Biometric app lock:** Fingerprint / face / device credential via AndroidX
  BiometricPrompt, with graceful handling of cancellation, errors and unconfigured devices.
- **Six main modules:** Dashboard, Transactions, Budget, Savings, Reports, Funds, plus Settings
  and Backup/Restore.
- **Interactive charts:** native Jetpack Compose Canvas charts (grouped bars, donut and
  line/area) driven entirely by Room records.
- **Local notifications:** budget warnings, budget exceeded, savings goal progress and
  a daily summary, scheduled with WorkManager.
- **Local backup:** CSV transaction export, report CSV export, full JSON database backup
  and non-destructive restore through the Android Storage Access Framework.

## Tech stack

| Concern | Choice |
|---|---|
| Language | Kotlin 2.2 |
| UI | Jetpack Compose + Material 3 |
| Architecture | MVVM + clean architecture (data / domain / presentation) |
| Persistence | Room 2.8 (SQLite), versioned migrations |
| Async | Coroutines + Flow |
| DI | Hilt 2.57 |
| Navigation | Navigation Compose |
| Charts | Native Compose Canvas (no external chart dependency) |
| Security | AndroidX Biometric 1.2 |
| Background work | WorkManager 2.11 |
| Min / target SDK | 26 / 36 |

## Building

Requirements: Android Studio (2025.x or newer), JDK 17+ (Android Studio's JBR 21 works),
Android SDK Platform 36 and build-tools.

```powershell
# Debug APK
.\gradlew.bat assembleDebug
# APK: app\build\outputs\apk\debug\app-debug.apk

# Unit tests (calculation rules)
.\gradlew.bat testDebugUnitTest
```

Open the project folder in Android Studio and click **Run** to install on a device or
emulator. The app works with airplane mode enabled.

## Signed release APK

1. In Android Studio: **Build → Generate Signed Bundle / APK → APK**.
2. Create a new keystore (or use an existing one) and remember the store/key passwords.
3. Select the **release** build variant and finish. The APK is written to
   `app/build/outputs/apk/release/app-release.apk`.

Command line alternative (after creating `keystore.jks`):

```powershell
& "C:\Program Files\Android\Android Studio\jbr\bin\keytool.exe" -genkeypair -v `
  -keystore release.keystore -alias budget -keyalg RSA -keysize 2048 -validity 10000

# Put the passwords in app/keystore.properties (not committed):
#   storeFile=../release.keystore
#   storePassword=...
#   keyAlias=budget
#   keyPassword=...
.\gradlew.bat assembleRelease
```

The `release` build type in `app/build.gradle.kts` deliberately keeps minification off so
the signed APK is easy to inspect and debug.

## Financial rules

- Total Income = sum of income transactions in the selected period.
- Total Expenses = sum of expense transactions in the selected period.
- Net Savings = Total Income − Total Expenses.
- Total Balance = sum of all fund balances (each fund's opening balance + its income − its
  expenses). The legacy Opening Balance + all-time income − all-time expenses formula is
  only used as a fallback when no funds have been created.
- Remaining Budget = Monthly Budget − Monthly Expenses.
- Budget Usage = Monthly Expenses / Monthly Budget × 100.
- Savings Rate = Net Savings / Total Income × 100 (0 when income is zero).
- Accumulated Net Savings = previous accumulated + current income − current expenses.
- Savings-goal allocations are a separate ledger and are **never** recorded as expenses,
  so there is no double counting.
- Soft-deleted transactions are excluded from every calculation.
- Editing a historical transaction updates every report immediately because all reports
  are live Room Flows.

## Project structure

```
app/src/main/java/com/seatech/mybudgettracker/
  data/
    database/     Room database, DAOs, migrations, default seed data, Hilt module
    entities/     Room entities
    mappers/      Entity <-> domain model mappers
    repository/   Transaction, Budget, Category, Savings, Settings, Backup repositories
  domain/
    model/        Platform-independent domain models
    usecase/      Financial calculators
  presentation/
    auth/         Biometric lock screen
    dashboard/ transactions/ budget/ savings/ reports/ settings/ backup/
    components/   Reusable cards, dialogs, charts
    theme/        Material 3 theme (light/dark)
  navigation/     Bottom navigation and app graph
  notifications/  Channels and WorkManager workers
  security/       AndroidX Biometric wrapper
  utils/          Currency and date helpers
```

## Funds / accounts

Create multiple funds — Cash, E-wallet (GCash/Maya), Bank, Card, or custom types — each
with its own opening balance and color. Assign a fund to every transaction from the
transaction form; fund balance = opening balance + fund income − fund expenses. The
Funds screen shows every fund's balance, income, expenses and transaction count, plus an
**Unassigned** bucket for older or unassigned records. Transactions can be filtered by
fund, and funds are included in JSON backup/restore. Archiving a fund never deletes its
transactions — they simply become unassigned. Existing installs are upgraded
automatically by Room migration `2 → 3` with seeded default funds.

## Branding

- Brand mark: emerald `#087F5B` tile, white double-bar peso symbol, subtle gold `#D4AF37`
  savings arc. Vector source: `app/src/main/res/drawable/ic_pesowise_logo.xml`.
- Launcher icons: adaptive icons in `mipmap-anydpi-v26` plus legacy PNG icons in
  `mipmap-mdpi` through `mipmap-xxxhdpi` (square and round).
- Splash screen: emerald background with the PesoWise mark (`Theme.PesoWise.Splash`).
- Standalone logo files: `branding/pesowise-logo.png` (transparent) and
  `branding/pesowise-logo-on-white.png`. Regenerate all raster assets with
  `py -3 branding/generate_icons.py` (requires Pillow).

## Tests

`FinancialCalculatorTest` covers income/expense/net calculations, zero-income handling,
budget warning thresholds, month boundaries and opening balance, historical edits,
category breakdowns, savings growth accumulation, date filtering and centavo parsing.
`RoomPersistenceTest` (instrumented) verifies database persistence and soft-delete
exclusion.

Verified locally: `assembleDebug` and `testDebugUnitTest` both succeed (9/9 unit tests
passing). No emulator or device was attached in the build environment, so on-device
checks (biometrics, notifications, airplane mode) should be run from Android Studio on a
physical device or an AVD with a system image.
