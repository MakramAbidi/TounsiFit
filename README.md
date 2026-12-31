<p align="center">
  <img src="app/src/main/res/drawable/ic_tounsifit_launcher.png" alt="TounsiFit logo" width="112" />
</p>

<h1 align="center">TounsiFit</h1>

<p align="center">
  Tunisian meal, calorie, hydration, step, AI food scan, and community fitness tracker for Android.
</p>

<p align="center">
  <a href="https://tounsifit.me/"><strong>🌐 Official Website — tounsifit.me</strong></a>
  &nbsp;·&nbsp;
  <a href="mailto:Contact@tounsifit.me"><strong>✉️ Contact@tounsifit.me</strong></a>
  &nbsp;·&nbsp;
  <a href="https://github.com/MakramAbidi/TounsiFit/releases/latest"><strong>📦 Latest APK</strong></a>
  &nbsp;·&nbsp;
  <a href="https://github.com/MakramAbidi/TounsiFit/actions/workflows/build-apk.yml"><strong>⚙️ CI Builds</strong></a>
</p>

<p align="center">
  <img alt="Android API 24+" src="https://img.shields.io/badge/Android-API%2024%2B-3DDC84?logo=android&logoColor=white" />
  <img alt="Kotlin 2.2.10" src="https://img.shields.io/badge/Kotlin-2.2.10-7F52FF?logo=kotlin&logoColor=white" />
  <img alt="Jetpack Compose" src="https://img.shields.io/badge/Jetpack%20Compose-Material%203-4285F4?logo=jetpackcompose&logoColor=white" />
  <img alt="Firebase" src="https://img.shields.io/badge/Firebase-BOM%2034.17.0-FFCA28?logo=firebase&logoColor=black" />
  <img alt="Languages EN FR AR" src="https://img.shields.io/badge/Languages-EN%20%7C%20FR%20%7C%20AR%20(RTL)-E70013" />
</p>

---

## About

**TounsiFit** is a native Android app built around real Tunisian food and daily fitness habits, pairing a bold neo-brutalist Material 3 design system with Firebase-backed syncing and AI-assisted meal logging.

Visit the official website at **[https://tounsifit.me/](https://tounsifit.me/)** or reach out at **[Contact@tounsifit.me](mailto:Contact@tounsifit.me)** (both also linked inside the app).

## Features

- **Home Dashboard** — Daily calorie ring, macro progress (protein, carbs, fats), water summary, step counter, XP/streak progress, and recent meals.
- **Tunisian Meals & Catalog** — Browse and log **22 Tunisian foods** (with **25 local dish/product photos**), create custom products, edit serving sizes, and browse history by date.
- **What Can I Cook?** — Filter **8 Tunisian recipes** by goal (`CUT`, `MAINTAIN`, `BULK`) using **12 fridge ingredients** you have on hand.
- **AI Food Scan & Barcode Lookup** — Capture a dish with CameraX (or pick from the gallery) for nutrition estimates via Firebase AI Logic (`Firebase.ai`), or look up Tunisian packaged products by barcode (e.g. `6194000100123`, `6194000100451`).
- **Hydration Tracking** — Quick-add pours (`250`, `500`, `750` ml), custom amounts (`10–5000` ml), editable daily goal (`500–8000` ml), wave progress sphere, and 7-day bar chart.
- **Step Counter** — Hardware `TYPE_STEP_COUNTER` sensor integration with runtime `ACTIVITY_RECOGNITION` permission handling plus manual `+1000` step logging.
- **Community & Challenges** — Join **4 fitness challenges**, track progress, and compete on the XP/level/streak leaderboard.
- **Multilingual & RTL** — Full **English**, **French**, and **Arabic** localization with automatic right-to-left (RTL) layout mirroring and auto-mirrored icons.
- **Dark & Light Themes** — Custom neo-brutalist Material 3 color palette and typography (`Archivo Black`, `DM Sans`, `Plus Jakarta Sans`, `Space Mono`).
- **Auth & Security** — Google Sign-In via Android Credential Manager, Cloud Firestore persistence with security rules (`firestore.rules`), and Firebase App Check (Debug provider in debug builds, reCAPTCHA in release builds).

## Download

Grab the latest test APK from **[GitHub Releases](https://github.com/MakramAbidi/TounsiFit/releases/latest)**.

> **Note:** Published APKs (e.g. `v1.0.1`) are currently **debug-signed** so the registered Google Sign-In SHA-1 keeps working during testing. A dedicated release upload keystore (`.aab`) will be added for Play Store distribution.

## Tech Stack

| Layer | Technology |
| --- | --- |
| Language & Runtime | Kotlin `2.2.10`, JDK `21` (Java `11` bytecode target) |
| Build | AGP `9.1.1`, Gradle `9.3.1`, KSP `2.3.5` |
| UI | Jetpack Compose (BOM `2024.09.00`), Material 3, Navigation Compose `2.8.9`, Coil `2.7.0` |
| Camera | CameraX `1.5.0` (`core`, `camera2`, `lifecycle`, `view`) |
| Persistence | Cloud Firestore, DataStore Preferences `1.1.7` |
| Auth & Security | Firebase Auth, Credential Manager `1.5.0`, Google ID `1.1.1`, Firebase App Check |
| AI | Firebase AI Logic (`firebase-ai`, BOM `34.17.0`) |
| Testing | JUnit `4.13.2`, Robolectric `4.16.1`, `kotlinx-coroutines-test` `1.10.2` |
| Android SDK | `minSdk 24`, `targetSdk 36`, `compileSdk 36.1` |

## Project Structure

```text
TounsiFit/
├── .github/workflows/build-apk.yml   # CI build, unit tests, and GitHub Release publishing
├── app/
│   ├── build.gradle.kts              # App module config (applicationId: com.aistudio.tounsifit.tndqvx)
│   └── src/
│       ├── main/
│       │   ├── java/com/example/
│       │   │   ├── MainActivity.kt               # App Check init, edge-to-edge, root host
│       │   │   ├── data/
│       │   │   │   ├── firebase/                 # AppCheckInit, FirestoreErrorHandler
│       │   │   │   ├── model/                    # TounsiFitModels, TounsiFitCatalog
│       │   │   │   └── repository/               # TounsiFitRepository, AiScanRepository, PreferencesRepository
│       │   │   ├── ui/
│       │   │   │   ├── TounsiFitApp.kt           # Auth gate, theme/RTL shell, step sensor, navigation
│       │   │   │   ├── auth/                     # AuthScreen, GoogleAuthHelper
│       │   │   │   ├── components/               # Reusable neo-brutalist Compose components
│       │   │   │   ├── i18n/                     # EN / FR / AR strings (TounsiFitStrings)
│       │   │   │   ├── screens/                  # Home, Meals, WhatCanICook, Scan, Water, Community, Profile/Settings
│       │   │   │   ├── theme/                    # Color, Theme, Type
│       │   │   │   └── viewmodel/                # TounsiFitViewModel
│       │   │   └── util/DateUtil.kt              # Date keys and locale-aware headers
│       │   └── res/
│       │       ├── drawable/                     # Launcher icon and 25 Tunisian food photos
│       │       ├── font/                         # Archivo Black, DM Sans, Plus Jakarta Sans, Space Mono
│       │       └── values/                       # Strings, themes, firebase_applet_config.xml
│       └── test/java/com/example/
│           ├── ExampleUnitTest.kt                # Host JVM test
│           ├── ExampleRobolectricTest.kt         # Robolectric context test
│           ├── TounsiFitUnitTest.kt              # Locale, BMI/level, catalog integrity, DateUtil tests
│           └── data/repository/
│               └── TounsiFitRepositoryRuleTest.kt # Requires Firebase emulators
├── firebase-blueprint.json
├── firebase.json
├── firestore.rules
└── firestore.test.js
```

## Local Setup

### Prerequisites
- **JDK 21**
- **Android SDK** with `platform-tools`, `platforms;android-36.1`, and `build-tools;36.0.0`
- **Gradle 9.3.1** (via `./gradlew`)

### Firebase Configuration
`app/google-services.json` and `debug.keystore` are intentionally **not committed** to git.

- **To run with full Firebase features** (Google Sign-In, Firestore, AI Food Scan), place your Firebase project's `google-services.json` in `app/google-services.json` and provide your registered `debug.keystore` at the repository root (so your debug SHA-1 matches Firebase Console).
- **Without `app/google-services.json`**, the project still compiles (`missingGoogleServicesStrategy = WARN`), and launching the app gracefully displays a setup notice instead of crashing.
- **Note:** `default_web_client_id` is resolved at runtime via `resources.getIdentifier(...)` — avoid compile-time `R.string.default_web_client_id` references so builds without `google-services.json` continue to compile.

## Build & Test

```bash
# Build the debug APK
./gradlew assembleDebug

# Run non-emulator unit tests (same suite executed in CI)
./gradlew testDebugUnitTest \
  --tests "com.example.ExampleUnitTest" \
  --tests "com.example.ExampleRobolectricTest" \
  --tests "com.example.TounsiFitUnitTest"
```

> `TounsiFitRepositoryRuleTest` requires local Firebase emulators and is excluded from the default CI unit test command.

## CI/CD & Releases

[`.github/workflows/build-apk.yml`](.github/workflows/build-apk.yml) runs on pushes to `main`/`master`, tags matching `v*`, pull requests to `main`/`master`, and manual `workflow_dispatch`:

1. Sets up JDK 21, Android SDK `36.1`, and Gradle `9.3.1`.
2. Restores optional secrets from GitHub Actions Secrets:
   - `GOOGLE_SERVICES_JSON` → `app/google-services.json`
   - `DEBUG_KEYSTORE_BASE64` → `debug.keystore`
3. Runs `assembleDebug` and the non-emulator unit test suite (`ExampleUnitTest`, `ExampleRobolectricTest`, `TounsiFitUnitTest`).
4. Uploads the `TounsiFit-debug-apk` workflow artifact.
5. On `v*` tag pushes (or `workflow_dispatch` with the `release_tag` input), publishes or updates the matching GitHub Release with `TounsiFit-<tag>.apk`.

## Security Notes

- Never commit `app/google-services.json`, keystores (`*.jks`, `*.keystore`, `*.base64`), or `.env` files.
- Keep `signingConfigs` in `app/build.gradle.kts` intact for automated build compatibility.

## Links

- **Official Website:** [https://tounsifit.me/](https://tounsifit.me/)
- **Contact:** [Contact@tounsifit.me](mailto:Contact@tounsifit.me)
- **Releases:** [https://github.com/MakramAbidi/TounsiFit/releases](https://github.com/MakramAbidi/TounsiFit/releases)
- **Repository:** [https://github.com/MakramAbidi/TounsiFit](https://github.com/MakramAbidi/TounsiFit)
